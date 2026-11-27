package com.dracs_stuff.ultimate_skilltree;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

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
                                .executes(SkillCommands::reward)))))
        );
    }

    private static int unlock(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        ResourceLocation tree = ResourceLocationArgument.getId(context, "tree");
        String nodeName = StringArgumentType.getString(context, "node");

        Optional<SkillTree> skillTree = SkillTreeManager.get(tree);
        if (skillTree.isEmpty()) {
            context.getSource().sendFailure(Component.literal("Unkown Skilltree : " + tree));
            return 0;
        }
        if (skillTree.get().findNode(nodeName).isEmpty()) {
            context.getSource().sendFailure(Component.literal("Unkown Node : '" + nodeName + "' in tree " + tree));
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
            context.getSource().sendFailure(Component.literal("Unkown skilltree : " + tree));
            return 0;
        }
        Optional<SkillNode> node = skillTree.get().findNode(nodeName);
        if (node.isEmpty()) {
            context.getSource().sendFailure(Component.literal("Unkown node '" + nodeName + "' in tree " + tree));
            return 0;
        }

        SkillContext skillContext = new SkillContext(player, OwnerId.player(player.getUUID()), context.getSource().getServer());
        boolean met = node.get().conditionsMet(skillContext);

        context.getSource().sendSuccess(
            () -> Component.literal("Conditions " + (met ? "met" : "NOT met")), false);
        return met ? 1 : 0;
    }

    private static int reward(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        ResourceLocation tree = ResourceLocationArgument.getId(context, "tree");
        String nodeName = StringArgumentType.getString(context, "node");

        Optional<SkillTree> skillTree = SkillTreeManager.get(tree);
        if (skillTree.isEmpty()) {
            context.getSource().sendFailure(Component.literal("Unkown skilltree : " + tree));
            return 0;
        }
        Optional<SkillNode> node = skillTree.get().findNode(nodeName);
        if (node.isEmpty()) {
            context.getSource().sendFailure(Component.literal("Unkown node '" + nodeName + "' in tree " + tree));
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

    private static CompletableFuture<Suggestions> suggestNodes(
            CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) throws CommandSyntaxException {
        ResourceLocation tree = ResourceLocationArgument.getId(context, "tree");
        List<String> ids = SkillTreeManager.get(tree).map(SkillTree::nodeIds).orElse(List.of());
        return SharedSuggestionProvider.suggest(ids, builder);
    }

    private static CompletableFuture<Suggestions> suggestTrees(
            CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) {
        return SharedSuggestionProvider.suggestResource(SkillTreeManager.ids(), builder);
        }
}
