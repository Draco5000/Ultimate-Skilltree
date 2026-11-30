package com.dracs_stuff.ultimate_skilltree.tree;

import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.resources.ResourceLocation;

public record NodeRef(Optional<ResourceLocation> tree, String node) {

    public static final Codec<NodeRef> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        ResourceLocation.CODEC.optionalFieldOf("tree").forGetter(NodeRef::tree),
        Codec.STRING.fieldOf("node").forGetter(NodeRef::node)
    ).apply(instance, NodeRef::new));

    public NodeId resolve(ResourceLocation currentTree) {
        return NodeId.of(tree.orElse(currentTree), node);
    }
}
