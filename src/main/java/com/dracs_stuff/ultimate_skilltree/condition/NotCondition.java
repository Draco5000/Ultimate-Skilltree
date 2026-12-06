package com.dracs_stuff.ultimate_skilltree.condition;

import java.util.Optional;

import com.dracs_stuff.ultimate_skilltree.progress.SkillContext;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.network.chat.Component;

public record NotCondition(ConditionEntry condition) implements Condition {

    public static final MapCodec<NotCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        ConditionEntry.CODEC.fieldOf("condition").forGetter(NotCondition::condition)
    ).apply(instance, NotCondition::new));

    @Override 
    public boolean test(SkillContext context) {return !condition.test(context);}
    
    @Override 
    public Component describe(boolean unlocked) {
        Optional<Component> shown = condition.view(unlocked);
        return Component.literal("not ").append(shown.isPresent() ? shown.get() : Component.literal("..."));
    }

    @Override 
    public MapCodec<? extends Condition> codec() {return CODEC;}
}
