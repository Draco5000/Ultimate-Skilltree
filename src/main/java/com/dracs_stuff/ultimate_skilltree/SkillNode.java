package com.dracs_stuff.ultimate_skilltree;

import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record SkillNode(String id, int x, int y, int cost, List<String> parents, List<Condition> conditions, List<RewardEntry> rewards) {

    public static final Codec<SkillNode> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.STRING.fieldOf("id").forGetter(SkillNode::id),
        Codec.INT.fieldOf("x").forGetter(SkillNode::x),
        Codec.INT.fieldOf("y").forGetter(SkillNode::y),
        Codec.INT.optionalFieldOf("cost", 1).forGetter(SkillNode::cost),
        Codec.STRING.listOf().optionalFieldOf("parents", List.of()).forGetter(SkillNode::parents),
        Condition.CODEC.listOf().optionalFieldOf("conditions", List.of()).forGetter(SkillNode::conditions),
        RewardEntry.CODEC.listOf().optionalFieldOf("rewards", List.of()).forGetter(SkillNode::rewards)
    ).apply(instance, SkillNode::new));

    public SkillNode {
        parents = List.copyOf(parents);
        conditions = List.copyOf(conditions);
        rewards = List.copyOf(rewards);
    }

    public boolean conditionsMet(SkillContext context) {
        for (Condition condition : conditions) {
            if (!condition.test(context)) {
                return false;
            }
        }
        return true;
    }
}
