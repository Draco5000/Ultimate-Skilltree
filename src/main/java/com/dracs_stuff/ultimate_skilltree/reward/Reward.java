package com.dracs_stuff.ultimate_skilltree.reward;

import java.util.Optional;
import java.util.function.Function;

import com.dracs_stuff.ultimate_skilltree.progress.SkillContext;
import com.mojang.serialization.MapCodec;

public interface Reward {

    MapCodec<Reward> MAP_CODEC = RewardTypes.REGISTRY.byNameCodec()
        .dispatchMap(Reward::codec, Function.identity());

    boolean canApply(SkillContext context);

    Optional<RewardUndo> apply(SkillContext context);

    MapCodec<? extends Reward> codec();
}
