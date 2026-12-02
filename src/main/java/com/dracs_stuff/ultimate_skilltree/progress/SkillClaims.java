package com.dracs_stuff.ultimate_skilltree.progress;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

import com.dracs_stuff.ultimate_skilltree.log.LogCategory;
import com.dracs_stuff.ultimate_skilltree.log.UstLog;
import com.dracs_stuff.ultimate_skilltree.reward.RewardRunner;
import com.dracs_stuff.ultimate_skilltree.tree.NodeId;
import com.dracs_stuff.ultimate_skilltree.tree.SkillNode;
import com.dracs_stuff.ultimate_skilltree.tree.SkillTree;
import com.dracs_stuff.ultimate_skilltree.tree.SkillTreeManager;

import net.minecraft.resources.ResourceLocation;

public class SkillClaims {

    public static final int COOLDOWN_TICKS = 10;

    public static final int AUTO_OPTION = 0;

    private record Attempt(OwnerId owner, NodeId node) {}

    private static final Map<Attempt, Long> cooldowns = new HashMap<>();

    private SkillClaims() {}

    public static void claim(SkillContext context, ResourceLocation treeId, String nodeId, int option, Consumer<ClaimResult> onDone) {
        context.server().execute(() -> {
            ClaimResult result = process(context, treeId, nodeId, option);
            logResult(context, treeId, nodeId, result);
            onDone.accept(result);
        });
    }

    public static void clearCooldowns() {cooldowns.clear();}

    private static ClaimResult process(SkillContext context, ResourceLocation treeId, String nodeId, int option) {
        Optional<SkillTree> skillTree = SkillTreeManager.get(treeId);
        if (skillTree.isEmpty()) {return ClaimResult.UNKNOWN_NODE;}

        Optional<SkillNode> found = skillTree.get().findNode(nodeId);
        if (found.isEmpty()) {return ClaimResult.UNKNOWN_NODE;}

        SkillNode node = found.get();
        NodeId id = NodeId.of(treeId, nodeId);
        OwnerId owner = context.owner();

        long now = context.server().overworld().getGameTime();
        cooldowns.values().removeIf(until -> until <= now);
        Attempt attempt = new Attempt(owner, id);
        if (cooldowns.containsKey(attempt)) {return ClaimResult.COOLDOWN;}
        cooldowns.put(attempt, now + COOLDOWN_TICKS);

        SkillSavedData data = SkillSavedData.get(context.server());
        if (data.isUnlocked(owner, id)) {return ClaimResult.ALREADY_UNLOCKED;}
        if (!skillTree.get().parentSatisfied(treeId, nodeId, unlockedId -> data.isUnlocked(owner, unlockedId))) {return ClaimResult.PARENTS_NOT_STATISFIED;}
        if (!node.conditionsMet(context)) {return ClaimResult.CONDITIONS_NOT_MET;}

        if (option != AUTO_OPTION && (option < 1 || option > node.costs().size())) {return ClaimResult.UNKNOWN_OPTION;}

        Optional<Map<PointWallet, Integer>> chosen = choosePrice(skillTree.get(), treeId, node, data, owner, option);
        if (chosen.isEmpty()) {return ClaimResult.NOT_ENOUGH_POINTS;}
        Map<PointWallet, Integer> price = chosen.get();

        for (Map.Entry<PointWallet, Integer> entry : price.entrySet()) {
            data.addPoints(owner, entry.getKey(), -entry.getValue());
        }
        if (!RewardRunner.run(node.rewards(), context)) {
            for (Map.Entry<PointWallet, Integer> entry : price.entrySet()) {
                data.addPoints(owner, entry.getKey(), entry.getValue());
            }
            return ClaimResult.REWARDS_CANCELLED;
        }

        data.unlock(owner, id);
        return ClaimResult.SUCCESS;
    }

    private static Optional<Map<PointWallet, Integer>> choosePrice(SkillTree skillTree, ResourceLocation treeId, SkillNode node, SkillSavedData data, OwnerId owner, int option) {
        List<Map<ResourceLocation, Integer>> options = node.costs();
        if (options.isEmpty()) {return Optional.of(Map.of());}

        if (option != AUTO_OPTION) {
            Map<PointWallet, Integer> price = priceOf(skillTree, treeId, node, options.get(option - 1));
            if (canPay(data, owner, price)) {return Optional.of(price);}
            return Optional.empty();
        }

        for (Map<ResourceLocation, Integer> candidate : options) {
            Map<PointWallet, Integer> price = priceOf(skillTree, treeId, node, candidate);
            if (canPay(data, owner, price)) {return Optional.of(price);}
        }
        return Optional.empty();
    }

    private static Map<PointWallet, Integer> priceOf(SkillTree skillTree, ResourceLocation treeId, SkillNode node, Map<ResourceLocation, Integer> option) {
        Map<PointWallet, Integer> price = new LinkedHashMap<>();
        for (Map.Entry<ResourceLocation, Integer> cost : option.entrySet()) {
            ResourceLocation type = cost.getKey();
            price.put(new PointWallet(skillTree.sourceOf(treeId, node, type), type), cost.getValue());
        }
        return price;
    }

    private static boolean canPay(SkillSavedData data, OwnerId owner, Map<PointWallet, Integer> price) {
        for (Map.Entry<PointWallet, Integer> entry : price.entrySet()) {
            if (data.getPoints(owner, entry.getKey()) < entry.getValue()) {return false;}
        }
        return true;
    }

    private static void logResult(SkillContext context, ResourceLocation treeId, String nodeId, ClaimResult result) {
        if (result == ClaimResult.SUCCESS) {UstLog.info(LogCategory.CLAIM, "Node {}/{} unlocked for {}.", treeId, nodeId, context.owner());}
        else if (result == ClaimResult.REWARDS_CANCELLED) {UstLog.warn(LogCategory.CLAIM, "Rewards of node {}/{} were cancelled for {}.", treeId, nodeId, context.owner());}
        else {UstLog.debug(LogCategory.CLAIM, "Claim of node {}/{} refused for {} : {}.", treeId, nodeId, context.owner(), result.message());}
    }
}
