package com.dracs_stuff.ultimate_skilltree.experience;

import java.util.List;
import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record PointTypeDefinition(Optional<Integer> max, List<ExperienceEntry> sources) {

    public static final Codec<PointTypeDefinition> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("max").forGetter(PointTypeDefinition::max),
        ExperienceEntry.CODEC.listOf().optionalFieldOf("sources", List.of()).forGetter(PointTypeDefinition::sources)
    ).apply(instance, PointTypeDefinition::new));

    public PointTypeDefinition {sources = List.copyOf(sources);}
}
