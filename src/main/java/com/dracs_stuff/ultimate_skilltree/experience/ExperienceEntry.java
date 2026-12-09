package com.dracs_stuff.ultimate_skilltree.experience;

import java.util.List;

import com.dracs_stuff.ultimate_skilltree.condition.ConditionEntry;
import com.dracs_stuff.ultimate_skilltree.progress.SkillContext;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record ExperienceEntry(ExperienceSource source, int amount, List<ConditionEntry> conditions) {

    public static final Codec<ExperienceEntry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        ExperienceSource.MAP_CODEC.forGetter(ExperienceEntry::source),
        Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("amount", 1).forGetter(ExperienceEntry::amount),
        ConditionEntry.CODEC.listOf().optionalFieldOf("when", List.of()).forGetter(ExperienceEntry::conditions)
    ).apply(instance, ExperienceEntry::new));

    public ExperienceEntry {conditions = List.copyOf(conditions);}

    public boolean conditionsMet(SkillContext context) {
        for (ConditionEntry entry : conditions) {if (!entry.test(context)) {return false;}}
        return true;
    }
}
