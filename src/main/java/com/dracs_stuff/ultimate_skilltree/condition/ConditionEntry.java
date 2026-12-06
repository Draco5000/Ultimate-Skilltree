package com.dracs_stuff.ultimate_skilltree.condition;

import java.util.List;
import java.util.Optional;

import com.dracs_stuff.ultimate_skilltree.progress.SkillContext;
import com.dracs_stuff.ultimate_skilltree.tree.Visibility;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public record ConditionEntry(Condition condition, Visibility visibility) {

    public static final Codec<ConditionEntry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Condition.MAP_CODEC.forGetter(ConditionEntry::condition),
        Visibility.CODEC.optionalFieldOf("visibility", Visibility.VISIBLE).forGetter(ConditionEntry::visibility)
    ).apply(instance, ConditionEntry::new));

    public boolean test(SkillContext context) {return condition.test(context);}

    public Optional<Component> view(boolean unlocked) {return visibility.resolve(condition.describe(unlocked), unlocked);}

    public static Component describeGroup(String label, List<ConditionEntry> entries, boolean unlocked) {
        MutableComponent result = Component.literal(label + " (");
        boolean first = true;
        for (ConditionEntry entry : entries) {
            Optional<Component> shown = entry.view(unlocked);
            if (shown.isPresent()) {
                if (!first) {result.append(", ");}
                result.append(shown.get());
                first = false;
            }
        }
        return result.append(")");
    }
}
