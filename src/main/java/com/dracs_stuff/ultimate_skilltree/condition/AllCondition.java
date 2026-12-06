package com.dracs_stuff.ultimate_skilltree.condition;

import java.util.List;

import com.dracs_stuff.ultimate_skilltree.progress.SkillContext;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.network.chat.Component;

public record AllCondition(List<ConditionEntry> conditions) implements Condition {

    public static final MapCodec<AllCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        ConditionEntry.CODEC.listOf().fieldOf("conditions").forGetter(AllCondition::conditions)
    ).apply(instance, AllCondition::new));

    public AllCondition {conditions = List.copyOf(conditions);}

    @Override 
    public boolean test(SkillContext context) {
        for (ConditionEntry entry : conditions) {if (!entry.test(context)) {return false;}}
        return true;
    }

    @Override 
    public Component describe(boolean unlocked) {return ConditionEntry.describeGroup("all of", conditions, unlocked);}

    @Override 
    public MapCodec<? extends Condition> codec() {return CODEC;}
}
