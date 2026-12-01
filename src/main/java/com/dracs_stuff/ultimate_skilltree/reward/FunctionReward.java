package com.dracs_stuff.ultimate_skilltree.reward;

import java.util.Optional;

import com.dracs_stuff.ultimate_skilltree.progress.SkillContext;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.functions.CommandFunction;
import net.minecraft.resources.ResourceLocation;

public record FunctionReward(ResourceLocation function, int permissionLevel) implements Reward {

    public static final MapCodec<FunctionReward> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        ResourceLocation.CODEC.fieldOf("function").forGetter(FunctionReward::function),
        Codec.INT.optionalFieldOf("permissionLevel", 2).forGetter(FunctionReward::permissionLevel)
    ).apply(instance, FunctionReward::new));

    @Override 
    public boolean canApply(SkillContext context) {
        return context.server().getFunctions().get(function).isPresent();
    }

    @Override 
    public Optional<RewardUndo> apply(SkillContext context) {
        Optional<CommandFunction<CommandSourceStack>> found = context.server().getFunctions().get(function);
        if (found.isEmpty()) {
            return Optional.empty();
        }

        CommandSourceStack base = context.actor() != null
            ? context.actor().createCommandSourceStack()
            : context.server().createCommandSourceStack();
        
        context.server().getFunctions().execute(found.get(), base.withPermission(permissionLevel));
        return Optional.of(RewardUndo.NOTHING);
    }

    @Override 
    public MapCodec<? extends Reward> codec() {
        return CODEC;
    }
}
