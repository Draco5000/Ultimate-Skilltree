package com.dracs_stuff.ultimate_skilltree.condition;

import com.dracs_stuff.ultimate_skilltree.log.LogCategory;
import com.dracs_stuff.ultimate_skilltree.log.UstLog;
import com.dracs_stuff.ultimate_skilltree.progress.SkillContext;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public record AdvancementCondition(ResourceLocation advancement) implements Condition {

    public static final MapCodec<AdvancementCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        ResourceLocation.CODEC.fieldOf("advancement").forGetter(AdvancementCondition::advancement)
    ).apply(instance, AdvancementCondition::new));

    @Override 
    public boolean test(SkillContext context) {
        ServerPlayer actor = context.actor();
        if (actor == null) {return false;}

        AdvancementHolder holder = context.server().getAdvancements().get(advancement);
        if (holder == null) {
            UstLog.debug(LogCategory.CONDITION, "Advancement '{}' does not exist.", advancement);
            return false;
        }
        return actor.getAdvancements().getOrStartProgress(holder).isDone();
    }

    @Override 
    public MapCodec<? extends Condition> codec() {return CODEC;}
}
