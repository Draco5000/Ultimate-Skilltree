package com.dracs_stuff.ultimate_skilltree.experience;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.resources.ResourceLocation;

public record CustomEventSource(ResourceLocation event) implements ExperienceSource {

    public static final MapCodec<CustomEventSource> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        ResourceLocation.CODEC.fieldOf("event").forGetter(CustomEventSource::event)
    ).apply(instance, CustomEventSource::new));

    @Override
    public MapCodec<? extends ExperienceSource> codec() {return CODEC;}
}
