package com.dracs_stuff.ultimate_skilltree.tree;

import com.mojang.serialization.Codec;

import net.minecraft.util.StringRepresentable;

public enum VisibilityMode implements StringRepresentable {
    VISIBLE("visible"),
    HIDDEN("hidden"),
    REPLACED("replaced");

    public static final Codec<VisibilityMode> CODEC = StringRepresentable.fromEnum(VisibilityMode::values);

    private final String name;

    VisibilityMode(String name) {this.name = name;}

    @Override 
    public String getSerializedName() {return name;}
}
