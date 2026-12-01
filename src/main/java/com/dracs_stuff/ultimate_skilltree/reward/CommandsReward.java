package com.dracs_stuff.ultimate_skilltree.reward;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;

import com.dracs_stuff.ultimate_skilltree.progress.SkillContext;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.util.StringRepresentable;

public record CommandsReward(List<String> commands, int permissionLevel, RunAs runAs, boolean stopOnFailure) implements Reward {

    private static final Logger LOGGER = LogUtils.getLogger();

    public enum RunAs implements StringRepresentable {
        ACTOR("actor"),
        SERVER("server");

        public static final Codec<RunAs> CODEC = StringRepresentable.fromEnum(RunAs::values);

        private final String name;
        
        RunAs(String name) {
            this.name = name;
        }

        @Override 
        public String getSerializedName() {
            return name;
        }
    }

    public static final MapCodec<CommandsReward> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Codec.STRING.listOf().fieldOf("commands").forGetter(CommandsReward::commands),
        Codec.intRange(0, 4).optionalFieldOf("permission_level", 2).forGetter(CommandsReward::permissionLevel),
        RunAs.CODEC.optionalFieldOf("run_as", RunAs.ACTOR).forGetter(CommandsReward::runAs),
        Codec.BOOL.optionalFieldOf("stop_on_failure", true).forGetter(CommandsReward::stopOnFailure)
    ).apply(instance, CommandsReward::new));

    public CommandsReward {
        commands = List.copyOf(commands);
    }

    @Override 
    public boolean canApply(SkillContext context) {
        if (runAs == RunAs.ACTOR && context.actor() == null) {
            return false;
        }
        CommandDispatcher<CommandSourceStack> dispatcher = context.server().getCommands().getDispatcher();
        CommandSourceStack source = source(context);
        for (String command : commands) {
            ParseResults<CommandSourceStack> parsed = dispatcher.parse(expand(command,context), source);
            if (parsed.getReader().canRead() || parsed.getContext().getCommand() == null) {
                LOGGER.warn("Command reward: cannot parse '{}'", command);
                return false;
            }
        }
        return true;
    }

    @Override 
    public Optional<RewardUndo> apply(SkillContext context) {
        Commands commandManager = context.server().getCommands();
        boolean[] failed = {false};

        CommandSourceStack source = source(context).withCallback((success, result) -> {
            if (!success) {
                failed[0] = true;
            }
        });

        for (String command : commands) {
            failed[0] = false;
            commandManager.performPrefixedCommand(source, expand(command, context));
            if (failed[0]) {
                LOGGER.error("Command reward : '{}' failed", command);
                if (stopOnFailure) {
                return Optional.empty();
                }
            }
        }
        return Optional.of(RewardUndo.NOTHING);
    }

    @Override 
    public MapCodec<?extends Reward> codec() {
        return CODEC;
    }

    private CommandSourceStack source(SkillContext context) {
        CommandSourceStack base = (runAs == RunAs.ACTOR && context.actor() != null)
            ? context.actor().createCommandSourceStack()
            : context.server().createCommandSourceStack();
        return base.withPermission(permissionLevel);
    }

    private String expand(String command, SkillContext context) {
        String actorName = context.actor() != null ? context.actor().getGameProfile().getName() : "";
        String result = command
            .replace("${actor}", actorName)
            .replace("${owner}", context.owner().id());
        return result.startsWith("/") ? result.substring(1) : result;
    }
}
