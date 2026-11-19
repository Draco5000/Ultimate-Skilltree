package com.dracs_stuff.ultimate_skilltree;

import java.util.Set;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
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
                .then(Commands.literal("skill")
                    .then(Commands.literal("unlock")
                        .then(Commands.argument("tree", ResourceLocationArgument.id())
                            .then(Commands.argument("node", StringArgumentType.word())
                                .executes(SkillCommands::unlock))))
                    .then(Commands.literal("list")
                        .executes(SkillCommands::list)))
        );
    }

    private static int unlock(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        ResourceLocation tree = ResourceLocationArgument.getId(context, "tree");
        String nodeName = StringArgumentType.getString(context, "node");

        SkillSavedData data = SkillSavedData.get(context.getSource().getServer());
        OwnerId owner = OwnerId.player(player.getUUID());
        NodeId node = NodeId.of(tree, nodeName);

        if (data.isUnlocked(owner, node)) {
            context.getSource().sendFailure(Component.literal("Node déjà débloquée : " + tree + "/" +nodeName));
            return 0;
        }

        data.unlock(owner, node);
        context.getSource().sendSuccess(
            () -> Component.literal("Node débloquée : " + tree + "/" + nodeName), false
        );
        return 1;
    }

    private static int list(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        SkillSavedData data = SkillSavedData.get(context.getSource().getServer());
        Set<NodeId> nodes = data.getUnlocked(OwnerId.player(player.getUUID()));
        
        if (nodes.isEmpty()) {
            context.getSource().sendSuccess(() -> Component.literal("Aucune node débloquée."), false);
            return 0;
        }

        context.getSource().sendSuccess(
            () -> Component.literal("Nodes débloquées (" + nodes.size() + ") :"), false);
            for (NodeId node : nodes) {
                context.getSource().sendSuccess(
                    () -> Component.literal("- " + node.tree() + "/" + node.node()), false);
            }
            return nodes.size();
    }
}
