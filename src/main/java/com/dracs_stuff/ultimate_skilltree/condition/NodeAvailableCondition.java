package com.dracs_stuff.ultimate_skilltree.condition;

import java.util.Optional;

import com.dracs_stuff.ultimate_skilltree.progress.OwnerId;
import com.dracs_stuff.ultimate_skilltree.progress.SkillContext;
import com.dracs_stuff.ultimate_skilltree.progress.SkillSavedData;
import com.dracs_stuff.ultimate_skilltree.tree.NodeId;
import com.dracs_stuff.ultimate_skilltree.tree.SkillTree;
import com.dracs_stuff.ultimate_skilltree.tree.SkillTreeManager;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.resources.ResourceLocation;

public record NodeAvailableCondition(ResourceLocation tree, String node) implements Condition {

    public static final MapCodec<NodeAvailableCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        ResourceLocation.CODEC.fieldOf("tree").forGetter(NodeAvailableCondition::tree),
        Codec.STRING.fieldOf("node").forGetter(NodeAvailableCondition::node)
    ).apply(instance, NodeAvailableCondition::new));

    @Override 
    public boolean test(SkillContext context) {
        Optional<SkillTree> skillTree = SkillTreeManager.get(tree);
        if (skillTree.isEmpty() || skillTree.get().findNode(node).isEmpty()) {return false;}

        SkillSavedData data = SkillSavedData.get(context.server());
        OwnerId owner = context.owner();
        return !data.isUnlocked(owner, NodeId.of(tree, node)) && skillTree.get().parentSatisfied(tree, node, unlockedId -> data.isUnlocked(owner, unlockedId));
    }

    @Override 
    public MapCodec<? extends Condition> codec() {return CODEC;}
}
