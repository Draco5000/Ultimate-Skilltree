package com.dracs_stuff.ultimate_skilltree.tree;

import com.mojang.serialization.Codec;

import net.minecraft.util.StringRepresentable;

public enum BalanceScope implements StringRepresentable {
    LOCAL("local"),
    GLOBAL("global");

    public static final Codec<BalanceScope> CODEC = StringRepresentable.fromEnum(BalanceScope::values);

    private final String name;

    BalanceScope(String name) {this.name = name;}

    @Override 
    public String getSerializedName() {return name;}
}
