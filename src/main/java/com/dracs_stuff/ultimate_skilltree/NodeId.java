package com.dracs_stuff.ultimate_skilltree;

import net.minecraft.resources.ResourceLocation;

public record NodeId(ResourceLocation tree, String node) {

    public static NodeId of(String tree, String node) {
        return new NodeId(ResourceLocation.fromNamespaceAndPath(UltimateSkilltree.MODID, tree), node);
    }

    public static NodeId of(ResourceLocation tree, String node) {
        return new NodeId(tree, node);
    }
}
