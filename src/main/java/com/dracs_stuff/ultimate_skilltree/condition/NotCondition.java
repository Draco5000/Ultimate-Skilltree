package com.dracs_stuff.ultimate_skilltree.condition;

import com.dracs_stuff.ultimate_skilltree.progress.SkillContext;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record NotCondition(Condition condition) implements Condition {

    public static final MapCodec<NotCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Condition.CODEC.fieldOf("condition").forGetter(NotCondition::condition)
    ).apply(instance, NotCondition::new));

    @Override 
    public boolean test(SkillContext context) {
        return !condition.test(context);
    }

    @Override 
    public MapCodec<? extends Condition> codec() {
        return CODEC;
    }
}
