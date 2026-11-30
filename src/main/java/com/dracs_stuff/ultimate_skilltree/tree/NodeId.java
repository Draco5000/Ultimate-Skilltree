package com.dracs_stuff.ultimate_skilltree.tree;

import com.dracs_stuff.ultimate_skilltree.UltimateSkilltree;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.resources.ResourceLocation;

public record NodeId(ResourceLocation tree, String node) {

    public static final Codec<NodeId> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        ResourceLocation.CODEC.fieldOf("tree").forGetter(NodeId::tree),
        Codec.STRING.fieldOf("node").forGetter(NodeId::node)
    ).apply(instance, NodeId::new));

    public static NodeId of(String tree, String node) {
        return new NodeId(ResourceLocation.fromNamespaceAndPath(UltimateSkilltree.MODID, tree), node);
    }

    public static NodeId of(ResourceLocation tree, String node) {
        return new NodeId(tree, node);
    }
}
