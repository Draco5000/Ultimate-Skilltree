package com.dracs_stuff.ultimate_skilltree.tree;

import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;

public record Visibility(VisibilityMode mode, Optional<Boolean> revealOnUnlock, Optional<Component> replacement) {

    public static final Visibility VISIBLE = new Visibility(VisibilityMode.VISIBLE, Optional.empty(), Optional.empty());

    private static final Codec<Visibility> RAW_CODEC = RecordCodecBuilder.create(instance -> instance.group(
        VisibilityMode.CODEC.optionalFieldOf("mode", VisibilityMode.VISIBLE).forGetter(Visibility::mode),
        Codec.BOOL.optionalFieldOf("reveal_on_unlock").forGetter(Visibility::revealOnUnlock),
        ComponentSerialization.CODEC.optionalFieldOf("replacement").forGetter(Visibility::replacement)
    ).apply(instance, Visibility::new));

    public static final Codec<Visibility> CODEC = RAW_CODEC.validate(visibility -> {
        if (visibility.mode() == VisibilityMode.REPLACED && visibility.replacement().isEmpty()) {return DataResult.error(() -> "A replaced visibility needs a replacement.");}
        return DataResult.success(visibility);
    });

    public boolean revealsOnUnlock() {return revealOnUnlock.orElse(mode != VisibilityMode.HIDDEN);}

    public Optional<Component> resolve(Component actual, boolean unlocked) {
        if (mode == VisibilityMode.VISIBLE || (unlocked && revealsOnUnlock())) {return Optional.of(actual);}

        if (mode == VisibilityMode.REPLACED) {return replacement;}

        return Optional.empty();
    }
}
