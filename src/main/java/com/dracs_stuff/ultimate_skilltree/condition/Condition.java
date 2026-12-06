package com.dracs_stuff.ultimate_skilltree.condition;

import java.util.function.Function;

import com.dracs_stuff.ultimate_skilltree.progress.SkillContext;
import com.mojang.serialization.MapCodec;

import net.minecraft.network.chat.Component;

public interface Condition {

    MapCodec<Condition> MAP_CODEC = ConditionTypes.REGISTRY.byNameCodec().dispatchMap(Condition::codec, Function.identity());
    
    boolean test(SkillContext context);

    MapCodec<? extends Condition> codec();

    default Component describe(boolean unlocked) {return Component.literal(String.valueOf(ConditionTypes.REGISTRY.getKey(codec())));}
}
