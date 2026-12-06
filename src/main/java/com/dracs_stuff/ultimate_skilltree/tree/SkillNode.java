package com.dracs_stuff.ultimate_skilltree.tree;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.dracs_stuff.ultimate_skilltree.progress.SkillContext;
import com.dracs_stuff.ultimate_skilltree.condition.ConditionEntry;
import com.dracs_stuff.ultimate_skilltree.reward.RewardEntry;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.resources.ResourceLocation;

public record SkillNode(String id, int x, int y, List<String> parents, List<ConditionEntry> conditions, List<RewardEntry> rewards, ParentMode parentMode, List<NodeRef> unlockVia, List<PointDeclaration> pointTypes, Map<ResourceLocation, ResourceLocation> pointSources, List<Map<ResourceLocation, Integer>> costs, NodeDisplay display) {

    private static final Codec<Map<ResourceLocation, Integer>> COST_OPTION_CODEC = Codec.unboundedMap(ResourceLocation.CODEC, Codec.intRange(1, Integer.MAX_VALUE));

    private static final Codec<List<Map<ResourceLocation, Integer>>> COSTS_CODEC = Codec.either(COST_OPTION_CODEC, COST_OPTION_CODEC.listOf()).xmap(
        either -> either.map(single -> List.of(single), list -> list),
        list -> Either.<Map<ResourceLocation, Integer>, List<Map<ResourceLocation, Integer>>>right(list)
    );

    public static final Codec<SkillNode> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.STRING.fieldOf("id").forGetter(SkillNode::id),
        Codec.INT.fieldOf("x").forGetter(SkillNode::x),
        Codec.INT.fieldOf("y").forGetter(SkillNode::y),
        Codec.STRING.listOf().optionalFieldOf("parents", List.of()).forGetter(SkillNode::parents),
        ConditionEntry.CODEC.listOf().optionalFieldOf("conditions", List.of()).forGetter(SkillNode::conditions),
        RewardEntry.CODEC.listOf().optionalFieldOf("rewards", List.of()).forGetter(SkillNode::rewards),
        ParentMode.CODEC.optionalFieldOf("parent_mode", ParentMode.ALL).forGetter(SkillNode::parentMode),
        NodeRef.CODEC.listOf().optionalFieldOf("unlock_via", List.of()).forGetter(SkillNode::unlockVia),
        PointDeclaration.CODEC.listOf().optionalFieldOf("point_types", List.of()).forGetter(SkillNode::pointTypes),
        Codec.unboundedMap(ResourceLocation.CODEC, ResourceLocation.CODEC).optionalFieldOf("point_sources", Map.of()).forGetter(SkillNode::pointSources),
        COSTS_CODEC.optionalFieldOf("costs", List.of()).forGetter(SkillNode::costs),
        NodeDisplay.CODEC.forGetter(SkillNode::display)
    ).apply(instance, SkillNode::new));

    public SkillNode {
        parents = List.copyOf(parents);
        conditions = List.copyOf(conditions);
        rewards = List.copyOf(rewards);
        unlockVia = List.copyOf(unlockVia);
        pointTypes = List.copyOf(pointTypes);
        pointSources = Map.copyOf(pointSources);
        List<Map<ResourceLocation, Integer>> costOptions = new ArrayList<>();
        for (Map<ResourceLocation, Integer> option : costs) {
            costOptions.add(Collections.unmodifiableMap(new LinkedHashMap<>(option)));
        }
        costs = List.copyOf(costOptions);
    }

    public boolean conditionsMet(SkillContext context) {
        for (ConditionEntry entry : conditions) {if (!entry.test(context)) {return false;}}
        return true;
    }
}
