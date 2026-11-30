package com.dracs_stuff.ultimate_skilltree.condition;

import com.dracs_stuff.ultimate_skilltree.progress.SkillContext;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record XpLevelCondition(int level) implements Condition {

    public static final MapCodec<XpLevelCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Codec.INT.fieldOf("level").forGetter(XpLevelCondition::level)
    ).apply(instance, XpLevelCondition::new));

    @Override 
    public boolean test(SkillContext context) {
        return context.actor() != null && context.actor().experienceLevel >= level;
    }

    @Override 
    public MapCodec<? extends Condition> codec() {
        return CODEC;
    }
}
