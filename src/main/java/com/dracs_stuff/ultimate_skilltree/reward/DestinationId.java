package com.dracs_stuff.ultimate_skilltree.reward;

import com.mojang.serialization.Codec;

import net.minecraft.util.StringRepresentable;

public enum DestinationId implements StringRepresentable {
    INVENTORY("inventory"),
    BACKPACK("backpack"),
    CURIOS("curios");

    public static final Codec<DestinationId> CODEC = StringRepresentable.fromEnum(DestinationId::values);

    private final String name;

    DestinationId(String name) {this.name = name;}

    @Override 
    public String getSerializedName() {return name;}
}
