package com.dracs_stuff.ultimate_skilltree;

import java.util.List;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record AnyCondition(List<Condition> conditions) implements Condition {

    public static final MapCodec<AnyCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Condition.CODEC.listOf().fieldOf("conditions").forGetter(AnyCondition::conditions)
    ).apply(instance, AnyCondition::new));

    public AnyCondition {
        conditions = List.copyOf(conditions);
    }

    @Override 
    public boolean test(SkillContext context) {
        for (Condition condition : conditions) {
            if (condition.test(context)) {
                return true;
            }
        }
        return false;
    }

    @Override 
    public MapCodec<? extends Condition> codec() {
        return CODEC;
    }
}
