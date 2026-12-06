package com.dracs_stuff.ultimate_skilltree.tree;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.dracs_stuff.ultimate_skilltree.condition.ConditionEntry;
import com.dracs_stuff.ultimate_skilltree.reward.RewardEntry;

import net.minecraft.network.chat.Component;

public record NodeView(Optional<Component> name, Optional<Component> description, List<Component> conditions, int hiddenConditions, List<Component> rewards, int hiddenRewards) {

    public static NodeView of(SkillNode node, boolean unlocked) {
        NodeDisplay display = node.display();
        Optional<Component> name = display.name().flatMap(text -> display.nameVisibility().resolve(text, unlocked));
        Optional<Component> description = display.description().flatMap(text -> display.descriptionVisibility().resolve(text, unlocked));

        List<Component> conditions = new ArrayList<>();
        int hiddenConditions = 0;
        for (ConditionEntry entry : node.conditions()) {
            Optional<Component> shown = entry.view(unlocked);
            if (shown.isPresent()) {conditions.add(shown.get());
            } else {hiddenConditions++;}
        }

        List<Component> rewards = new ArrayList<>();
        int hiddenRewards = 0;
        for (RewardEntry entry : node.rewards()) {
            Optional<Component> shown = entry.view(unlocked);
            if (shown.isPresent()) {rewards.add(shown.get());
            } else {hiddenRewards++;}
        }

        return new NodeView(name, description, conditions, hiddenConditions, rewards, hiddenRewards);
    }
}
