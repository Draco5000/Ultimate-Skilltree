package com.dracs_stuff.ultimate_skilltree;

import java.util.function.Function;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

public interface Condition {

    Codec<Condition> CODEC = ConditionTypes.REGISTRY.byNameCodec()
        .dispatch(Condition::codec, Function.identity());
    
    boolean test(SkillContext context);

    MapCodec<? extends Condition> codec();
}
