package com.dracs_stuff.ultimate_skilltree.tree;

import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record NodeGroup(List<NodeId> nodes, int priority, List<PointDeclaration> pointTypes) {

    public static final Codec<NodeGroup> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        NodeId.CODEC.listOf().fieldOf("nodes").forGetter(NodeGroup::nodes),
        Codec.INT.optionalFieldOf("priority", 0).forGetter(NodeGroup::priority),
        PointDeclaration.CODEC.listOf().optionalFieldOf("point_types", List.of()).forGetter(NodeGroup::pointTypes)
    ).apply(instance, NodeGroup::new));

    public NodeGroup {
        nodes = List.copyOf(nodes);
        pointTypes = List.copyOf(pointTypes);
    }

    public boolean setsPointTypes() {
        return !pointTypes.isEmpty();
    }
}
