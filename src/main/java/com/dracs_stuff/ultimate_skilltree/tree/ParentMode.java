package com.dracs_stuff.ultimate_skilltree.tree;

import com.mojang.serialization.Codec;

import net.minecraft.util.StringRepresentable;

public enum ParentMode implements StringRepresentable {
    ALL("all"),
    ANY("any"),
    NONE("none");

    public static final Codec<ParentMode> CODEC = StringRepresentable.fromEnum(ParentMode::values);

    private final String name;

    ParentMode(String name) {
        this.name = name;
    }

    @Override 
    public String getSerializedName() {
        return name;
    }
}
