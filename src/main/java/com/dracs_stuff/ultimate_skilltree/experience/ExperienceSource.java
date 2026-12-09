package com.dracs_stuff.ultimate_skilltree.experience;

import java.util.function.Function;

import com.mojang.serialization.MapCodec;

public interface ExperienceSource {

    MapCodec<ExperienceSource> MAP_CODEC = ExperienceSourceTypes.REGISTRY.byNameCodec().dispatchMap(ExperienceSource::codec, Function.identity());

    MapCodec<? extends ExperienceSource> codec();
}
