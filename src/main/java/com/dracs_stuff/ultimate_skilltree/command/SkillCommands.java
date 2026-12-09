package com.dracs_stuff.ultimate_skilltree.command;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import com.dracs_stuff.ultimate_skilltree.UltimateSkilltree;
import com.dracs_stuff.ultimate_skilltree.experience.Experience;
import com.dracs_stuff.ultimate_skilltree.experience.PointTypeManager;
import com.dracs_stuff.ultimate_skilltree.log.LogLevel;
import com.dracs_stuff.ultimate_skilltree.log.UstLog;
import com.dracs_stuff.ultimate_skilltree.progress.OwnerId;
import com.dracs_stuff.ultimate_skilltree.progress.PointWallet;
import com.dracs_stuff.ultimate_skilltree.progress.SkillClaims;
import com.dracs_stuff.ultimate_skilltree.progress.SkillContext;
import com.dracs_stuff.ultimate_skilltree.progress.SkillSavedData;
import com.dracs_stuff.ultimate_skilltree.reward.RewardEntry;
import com.dracs_stuff.ultimate_skilltree.reward.RewardRunner;
import com.dracs_stuff.ultimate_skilltree.tree.NodeId;
import com.dracs_stuff.ultimate_skilltree.tree.NodeView;
import com.dracs_stuff.ultimate_skilltree.tree.PointSource;
import com.dracs_stuff.ultimate_skilltree.tree.SkillNode;
import com.dracs_stuff.ultimate_skilltree.tree.SkillTree;
import com.dracs_stuff.ultimate_skilltree.tree.SkillTreeManager;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber(modid = UltimateSkilltree.MODID)
public class SkillCommands {

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
            Commands.literal("ust")
            .requires(source -> source.hasPermission(2))
                .then(Commands.literal("test")
                    .then(Commands.literal("unlock")
                        .then(Commands.argument("tree", ResourceLocationArgument.id())
                            .suggests(SkillCommands::suggestTrees)
                            .then(Commands.argument("node", StringArgumentType.word())
                                .suggests(SkillCommands::suggestNodes)
                                .executes(SkillCommands::unlock))))
                    .then(Commands.literal("list")
                        .executes(SkillCommands::list))
                    .then(Commands.literal("check")
                        .then(Commands.argument("tree", ResourceLocationArgument.id())
                            .suggests(SkillCommands::suggestTrees)
                            .then(Commands.argument("node", StringArgumentType.word())
                                .suggests(SkillCommands::suggestNodes)
                                .executes(SkillCommands::check))))
                    .then(Commands.literal("reward")
                        .then(Commands.argument("tree", ResourceLocationArgument.id())
                            .suggests(SkillCommands::suggestTrees)
                            .then(Commands.argument("node", StringArgumentType.word())
                                .suggests(SkillCommands::suggestNodes)
                                .executes(SkillCommands::reward))))
                    .then(Commands.literal("claim")
                        .then(Commands.argument("tree", ResourceLocationArgument.id())
                            .suggests(SkillCommands::suggestTrees)
                            .then(Commands.argument("node", StringArgumentType.word())
                                .suggests(SkillCommands::suggestNodes)
                                .executes(context -> claim(context, false))
                                .then(Commands.argument("option", IntegerArgumentType.integer(1))
                                    .executes(context -> claim(context, true))))))
                    .then(Commands.literal("lock")
                        .then(Commands.argument("tree", ResourceLocationArgument.id())
                            .suggests(SkillCommands::suggestTrees)
                            .then(Commands.argument("node", StringArgumentType.word())
                                .suggests(SkillCommands::suggestNodes)
                                .executes(SkillCommands::lock))))
                    .then(Commands.literal("describe")
                        .then(Commands.argument("tree", ResourceLocationArgument.id())
                            .suggests(SkillCommands::suggestTrees)
                            .then(Commands.argument("node", StringArgumentType.word())
                                .suggests(SkillCommands::suggestNodes)
                                .executes(SkillCommands::describe)))) 
                    .then(Commands.literal("points")
                        .then(Commands.literal("get")
                            .executes(SkillCommands::pointsGetAll)
                            .then(Commands.argument("type", ResourceLocationArgument.id())
                                .suggests(SkillCommands::suggestPointTypes)
                                .executes(context -> pointsGet(context, false))
                                .then(Commands.argument("tree", ResourceLocationArgument.id())
                                    .suggests(SkillCommands::suggestTrees)
                                    .then(Commands.argument("node", StringArgumentType.word())
                                        .suggests(SkillCommands::suggestNodes)
                                        .executes(context -> pointsGet(context, true))))))
                        .then(Commands.literal("add")
                            .then(Commands.argument("type", ResourceLocationArgument.id())
                                .suggests(SkillCommands::suggestPointTypes)
                                    .then(Commands.argument("amount", IntegerArgumentType.integer())
                                        .executes(context -> pointsChange(context, false, false))
                                        .then(Commands.argument("tree", ResourceLocationArgument.id())
                                            .suggests(SkillCommands::suggestTrees)
                                            .then(Commands.argument("node", StringArgumentType.word())
                                                .suggests(SkillCommands::suggestNodes)
                                                .executes(context -> pointsChange(context, false, true)))))))
                        .then(Commands.literal("set")
                            .then(Commands.argument("type", ResourceLocationArgument.id())
                                .suggests(SkillCommands::suggestPointTypes)
                                .then(Commands.argument("amount", IntegerArgumentType.integer(0))
                                    .executes(context -> pointsChange(context, true, false))
                                    .then(Commands.argument("tree", ResourceLocationArgument.id())
                                        .suggests(SkillCommands::suggestTrees)
                                        .then(Commands.argument("node", StringArgumentType.word())
                                            .suggests(SkillCommands::suggestNodes)
                                            .executes(context -> pointsChange(context, true, true)))))))))
                .then(Commands.literal("log")
                    .then(Commands.literal("show")
                        .executes(context -> logShow(context, 10))
                        .then(Commands.argument("lines", IntegerArgumentType.integer(1, 50))
                            .executes(context -> logShow(context, IntegerArgumentType.getInteger(context, "lines")))))
                    .then(Commands.literal("level")
                        .then(Commands.argument("level", StringArgumentType.word())
                            .suggests(SkillCommands::suggestLogLevels)
                            .executes(SkillCommands::logLevel))))
                .then(Commands.literal("event")
                    .then(Commands.argument("event", ResourceLocationArgument.id())
                        .suggests(SkillCommands::suggestEvents)
                        .executes(context -> fireEvent(context, 1))
                        .then(Commands.argument("times", IntegerArgumentType.integer(1))
                            .executes(context -> fireEvent(context, IntegerArgumentType.getInteger(context, "times"))))))
        );
    }

    private static int unlock(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        ResourceLocation tree = ResourceLocationArgument.getId(context, "tree");
        String nodeName = StringArgumentType.getString(context, "node");

        Optional<SkillTree> skillTree = SkillTreeManager.get(tree);
        if (skillTree.isEmpty()) {
            context.getSource().sendFailure(Component.literal("Unknown Skilltree : " + tree));
            return 0;
        }
        if (skillTree.get().findNode(nodeName).isEmpty()) {
            context.getSource().sendFailure(Component.literal("Unknown Node : '" + nodeName + "' in tree " + tree));
            return 0;
        }

        SkillSavedData data = SkillSavedData.get(context.getSource().getServer());
        OwnerId owner = OwnerId.player(player.getUUID());
        NodeId node = NodeId.of(tree, nodeName);

        if (data.isUnlocked(owner, node)) {
            context.getSource().sendFailure(Component.literal("Node already unlocked : " + tree + "/" + nodeName));
            return 0;
        }

        data.unlock(owner, node);
        context.getSource().sendSuccess(
            () -> Component.literal("Node unlocked : " + tree + "/" + nodeName), false
        );
        return 1;
    }

    private static int list(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        SkillSavedData data = SkillSavedData.get(context.getSource().getServer());
        Set<NodeId> nodes = data.getUnlocked(OwnerId.player(player.getUUID()));
        
        if (nodes.isEmpty()) {
            context.getSource().sendSuccess(() -> Component.literal("No node unlocked."), false);
            return 0;
        }

        context.getSource().sendSuccess(
            () -> Component.literal("Nodes unlocked (" + nodes.size() + ") :"), false);
            for (NodeId node : nodes) {
                context.getSource().sendSuccess(
                    () -> Component.literal("- " + node.tree() + "/" + node.node()), false);
            }
            return nodes.size();
    }

    private static int check(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        ResourceLocation tree = ResourceLocationArgument.getId(context, "tree");
        String nodeName = StringArgumentType.getString(context, "node");

        Optional<SkillTree> skillTree = SkillTreeManager.get(tree);
        if (skillTree.isEmpty()) {
            context.getSource().sendFailure(Component.literal("Unknown skilltree : " + tree));
            return 0;
        }
        Optional<SkillNode> node = skillTree.get().findNode(nodeName);
        if (node.isEmpty()) {
            context.getSource().sendFailure(Component.literal("Unknown node '" + nodeName + "' in tree " + tree));
            return 0;
        }

        SkillContext skillContext = new SkillContext(player, OwnerId.player(player.getUUID()), context.getSource().getServer());
        boolean met = node.get().conditionsMet(skillContext);

        SkillSavedData data = SkillSavedData.get(context.getSource().getServer());
        boolean parentsOk = skillTree.get().parentSatisfied(tree, nodeName, id -> data.isUnlocked(skillContext.owner(), id));

        context.getSource().sendSuccess(() -> Component.literal("Parents " + (parentsOk ? "OK" : "NOT OK") + ", conditions " + (met ? "met" : "NOT met") + "."), false);
        String costText = formatCostWithSources(skillTree.get(), tree, node.get());
        context.getSource().sendSuccess(() -> Component.literal("Cost : " + costText + "."), false);
        return (parentsOk && met) ? 1 : 0;
    }

    private static int reward(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        ResourceLocation tree = ResourceLocationArgument.getId(context, "tree");
        String nodeName = StringArgumentType.getString(context, "node");

        Optional<SkillTree> skillTree = SkillTreeManager.get(tree);
        if (skillTree.isEmpty()) {
            context.getSource().sendFailure(Component.literal("Unknown skilltree : " + tree));
            return 0;
        }
        Optional<SkillNode> node = skillTree.get().findNode(nodeName);
        if (node.isEmpty()) {
            context.getSource().sendFailure(Component.literal("Unknown node '" + nodeName + "' in tree " + tree));
            return 0;
        }

        MinecraftServer server = context.getSource().getServer();
        SkillContext skillContext = new SkillContext(player, OwnerId.player(player.getUUID()), server);
        List<RewardEntry> entries = node.get().rewards();

        server.execute(() -> {
            boolean ok = RewardRunner.run(entries, skillContext);
            player.sendSystemMessage(Component.literal(ok ? "Rewards applied." : "Rewards cancelled."));
        });
        return 1;
    }

    private static int claim(CommandContext<CommandSourceStack> context, boolean withOption) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        ResourceLocation tree = ResourceLocationArgument.getId(context, "tree");
        String nodeName = StringArgumentType.getString(context, "node");
        int option = withOption ? IntegerArgumentType.getInteger(context, "option") : SkillClaims.AUTO_OPTION;

        SkillContext skillContext = new SkillContext(player, OwnerId.player(player.getUUID()), context.getSource().getServer());
        SkillClaims.claim(skillContext, tree, nodeName, option, result -> player.sendSystemMessage(Component.literal(tree + "/" + nodeName + ":" + result.message())));
        return 1;
    }

    private static int lock(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        ResourceLocation tree = ResourceLocationArgument.getId(context, "tree");
        String nodeName = StringArgumentType.getString(context, "node");

        SkillSavedData data = SkillSavedData.get(context.getSource().getServer());
        data.lock(OwnerId.player(player.getUUID()), NodeId.of(tree, nodeName));

        context.getSource().sendSuccess(() -> Component.literal("Node locked : " + tree + "/" + nodeName + "."), false);
        return 1;
    }

    private static int pointsGetAll(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        SkillSavedData data = SkillSavedData.get(context.getSource().getServer());
        Map<PointWallet, Integer> balances = data.getAllPoints(OwnerId.player(player.getUUID()));

        if (balances.isEmpty()) {
            context.getSource().sendSuccess(() -> Component.literal("No skill points."), false);
            return 0;
        }

        context.getSource().sendSuccess(() -> Component.literal("Skill points :"), false);
        for (Map.Entry<PointWallet, Integer> entry : balances.entrySet()) {
            context.getSource().sendSuccess(() -> Component.literal("- " + entry.getKey().type() + " (" + entry.getKey().source() + ") : " + entry.getValue() + "."), false);
        }
        return balances.size();
    }

    private static int pointsGet(CommandContext<CommandSourceStack> context, boolean forNode) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        ResourceLocation type = ResourceLocationArgument.getId(context, "type");
        Optional<PointWallet> wallet = findWallet(context, type, forNode);
        if (wallet.isEmpty()) {return 0;}
        SkillSavedData data = SkillSavedData.get(context.getSource().getServer());
        int amount = data.getPoints(OwnerId.player(player.getUUID()), wallet.get());

        context.getSource().sendSuccess(() -> Component.literal(type + " (" + wallet.get().source() + ") : " + amount + "."), false);
        return amount;
    }

    private static int pointsChange(CommandContext<CommandSourceStack> context, boolean set, boolean forNode) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        ResourceLocation type = ResourceLocationArgument.getId(context, "type");
        int value = IntegerArgumentType.getInteger(context, "amount");
        Optional<PointWallet> wallet = findWallet(context, type, forNode);
        if (wallet.isEmpty()) {return 0;}
        SkillSavedData data = SkillSavedData.get(context.getSource().getServer());
        OwnerId owner = OwnerId.player(player.getUUID());

        if (set) {
            data.setPoints(owner, wallet.get(), value);
        } else {
            data.addPoints(owner, wallet.get(), value);
        }

        int total = data.getPoints(owner, wallet.get());
        context.getSource().sendSuccess(() -> Component.literal(type + " (" + wallet.get().source() + ") : " + total + "."), false);
        return total;
    }

    private static Optional<PointWallet> findWallet(CommandContext<CommandSourceStack> context, ResourceLocation type, boolean forNode) throws CommandSyntaxException {
        if (!forNode) {return Optional.of(new PointWallet(PointSource.global(), type));}

        ResourceLocation tree = ResourceLocationArgument.getId(context, "tree");
        String nodeName = StringArgumentType.getString(context, "node");

        Optional<SkillTree> skillTree = SkillTreeManager.get(tree);
        if (skillTree.isEmpty()) {
            context.getSource().sendFailure(Component.literal("Unknown Skilltree : " + tree + "."));
            return Optional.empty();
        }
        Optional<SkillNode> node = skillTree.get().findNode(nodeName);
        if (node.isEmpty()) {
            context.getSource().sendFailure(Component.literal("Unknown node : " + nodeName + "' in tree '" + tree + "."));
            return Optional.empty();
        }

        return Optional.of(new PointWallet(skillTree.get().sourceOf(tree, node.get(), type), type));
    }

    private static String formatCostWithSources(SkillTree skillTree, ResourceLocation treeId, SkillNode node) {
        if (node.costs().isEmpty()) {return "free";}
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < node.costs().size(); i++) {
            if (i > 0) {result.append(" OR ");}
            result.append(formatOption(skillTree, treeId, node, node.costs().get(i)));
        }
        return result.toString();
    }

    private static String formatOption(SkillTree skillTree, ResourceLocation treeId, SkillNode node, Map<ResourceLocation, Integer> option) {
        if (option.isEmpty()) {return "free";}
        StringBuilder result = new StringBuilder();
        for (Map.Entry<ResourceLocation, Integer> entry : option.entrySet()) {
            if (result.length() > 0) {result.append(", ");}
            result.append(entry.getValue()).append(" ").append(entry.getKey()).append(" (").append(skillTree.sourceOf(treeId, node, entry.getKey())).append(")");
        }
        return result.toString();
    }

    private static CompletableFuture<Suggestions> suggestNodes(CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) throws CommandSyntaxException {
        ResourceLocation tree = ResourceLocationArgument.getId(context, "tree");
        List<String> ids = SkillTreeManager.get(tree).map(SkillTree::nodeIds).orElse(List.of());
        return SharedSuggestionProvider.suggest(ids, builder);
    }

    private static CompletableFuture<Suggestions> suggestTrees(CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) {
        return SharedSuggestionProvider.suggestResource(SkillTreeManager.ids(), builder);
    }

    private static CompletableFuture<Suggestions> suggestPointTypes(CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) {
        return SharedSuggestionProvider.suggestResource(SkillTreeManager.pointTypes(), builder);
    }

    private static int logShow(CommandContext<CommandSourceStack> context, int lines) {
        List<String> tail = UstLog.tail(lines);
        if (tail.isEmpty()) {
            context.getSource().sendSuccess(() -> Component.literal("The log is empty."), false);
            return 0;
        }
        for (String line : tail) {context.getSource().sendSuccess(() -> Component.literal(line), false);}
        return tail.size();
    }

    private static int logLevel(CommandContext<CommandSourceStack> context) {
        String name = StringArgumentType.getString(context, "level");
        Optional<LogLevel> level = LogLevel.byName(name);
        if (level.isEmpty()) {
            context.getSource().sendFailure(Component.literal("Unknown log level : " + name + "."));
            return 0;
        }

        UstLog.setMinimumLevel(level.get());
        context.getSource().sendSuccess(() -> Component.literal("Log level : " + level.get() + "."), false);
        return 1;
    }

    private static CompletableFuture<Suggestions> suggestLogLevels(CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) {
        return SharedSuggestionProvider.suggest(List.of("debug", "info", "warn", "error"), builder);
    }

    private static CompletableFuture<Suggestions> suggestEvents(CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) {
        List<String> names = new ArrayList<>();
        for (ResourceLocation event : PointTypeManager.customEvents()) {names.add(event.toString());}
        return SharedSuggestionProvider.suggest(names, builder);
    }

    private static int describe(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        ResourceLocation tree = ResourceLocationArgument.getId(context, "tree");
        String nodeName = StringArgumentType.getString(context, "node");

        Optional<SkillTree> skillTree = SkillTreeManager.get(tree);
        if (skillTree.isEmpty()) {
            context.getSource().sendFailure(Component.literal("Unknown Skilltree : " + tree + "."));
            return 0;
        }

        Optional<SkillNode> node = skillTree.get().findNode(nodeName);
        if (node.isEmpty()) {
            context.getSource().sendFailure(Component.literal("Unknown Node : '" + nodeName + "' in tree '" + tree + "."));
            return 0;
        }

        SkillSavedData data = SkillSavedData.get(context.getSource().getServer());
        boolean unlocked = data.isUnlocked(OwnerId.player(player.getUUID()), NodeId.of(tree, nodeName));
        NodeView view = NodeView.of(node.get(), unlocked);

        send(context, Component.literal("Node " + tree + "/" + nodeName + " (unlocked : " + unlocked + ")."));
        send(context, Component.literal("Name : ").append(view.name().orElse(Component.literal("-"))));
        send(context, Component.literal("Description : ").append(view.description().orElse(Component.literal("-"))));
        send(context, Component.literal("Conditions (" + view.hiddenConditions() + " hidden) : "));
        for (Component line : view.conditions()) {send(context, Component.literal("- ").append(line));}
        
        send(context, Component.literal("Rewards (" + view.hiddenRewards() + " hidden) : "));
        for (Component line : view.rewards()) {send(context, Component.literal("- ").append(line));}

        return 1;
    }

    private static int fireEvent(CommandContext<CommandSourceStack> context, int times) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        ResourceLocation event = ResourceLocationArgument.getId(context, "event");

        int matched = Experience.fireCustomEvent(player, event, times);
        context.getSource().sendSuccess(() -> Component.literal("Event " + event + " fired " + times + " time(s), " + matched + " source(s) matched."), false);
        return matched;
    }

    private static void send(CommandContext<CommandSourceStack> context, Component message) throws CommandSyntaxException {context.getSource().sendSuccess(() -> message, false);}
}
