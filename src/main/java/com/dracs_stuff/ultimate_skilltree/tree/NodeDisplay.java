package com.dracs_stuff.ultimate_skilltree.tree;

import java.util.Optional;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;

public record NodeDisplay(Optional<Component> name, Visibility nameVisibility, Optional<Component> description, Visibility descriptionVisibility) {

    public static final MapCodec<NodeDisplay> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        ComponentSerialization.CODEC.optionalFieldOf("name").forGetter(NodeDisplay::name),
        Visibility.CODEC.optionalFieldOf("name_visibility", Visibility.VISIBLE).forGetter(NodeDisplay::nameVisibility),
        ComponentSerialization.CODEC.optionalFieldOf("description").forGetter(NodeDisplay::description),
        Visibility.CODEC.optionalFieldOf("description_visibility", Visibility.VISIBLE).forGetter(NodeDisplay::descriptionVisibility)
    ).apply(instance, NodeDisplay::new));
}
