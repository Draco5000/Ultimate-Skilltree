package com.dracs_stuff.ultimate_skilltree.reward;

import com.mojang.serialization.Codec;

import net.minecraft.util.StringRepresentable;

public enum FailureMode implements StringRepresentable {
    IGNORE("ignore"),
    CANCEL("cancel");

    public static final Codec<FailureMode> CODEC = StringRepresentable.fromEnum(FailureMode::values);

    private final String name;

    FailureMode(String name) {
        this.name = name;
    }

    @Override 
    public String getSerializedName() {
        return name;
    }
}
