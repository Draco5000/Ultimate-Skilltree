package com.dracs_stuff.ultimate_skilltree;

import java.util.List;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record AllCondition(List<Condition> conditions) implements Condition {

    public static final MapCodec<AllCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Condition.CODEC.listOf().fieldOf("conditions").forGetter(AllCondition::conditions)
    ).apply(instance, AllCondition::new));

    public AllCondition {
        conditions = List.copyOf(conditions);
    }

    @Override 
    public boolean test(SkillContext context) {
        for (Condition condition : conditions) {
            if (!condition.test(context)) {
                return false;
            }
        }
        return true;
    }

    @Override 
    public MapCodec<? extends Condition> codec() {
        return CODEC;
    }
}
