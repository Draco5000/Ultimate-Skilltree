package com.dracs_stuff.ultimate_skilltree.condition;

import com.dracs_stuff.ultimate_skilltree.progress.SkillContext;
import com.dracs_stuff.ultimate_skilltree.progress.SkillSavedData;
import com.dracs_stuff.ultimate_skilltree.tree.NodeId;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.resources.ResourceLocation;

public record NodeUnlockedCondition(ResourceLocation tree, String node) implements Condition {

    public static final MapCodec<NodeUnlockedCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        ResourceLocation.CODEC.fieldOf("tree").forGetter(NodeUnlockedCondition::tree),
        Codec.STRING.fieldOf("node").forGetter(NodeUnlockedCondition::node)
    ).apply(instance, NodeUnlockedCondition::new));

    @Override 
    public boolean test(SkillContext context) {
        SkillSavedData data = SkillSavedData.get(context.server());
        return data.isUnlocked(context.owner(), NodeId.of(tree, node));
    }

    @Override 
    public MapCodec<? extends Condition> codec() {
        return CODEC;
    }
}
