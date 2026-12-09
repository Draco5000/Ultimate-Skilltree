package com.dracs_stuff.ultimate_skilltree.condition;

import com.dracs_stuff.ultimate_skilltree.progress.PointWallet;
import com.dracs_stuff.ultimate_skilltree.progress.SkillContext;
import com.dracs_stuff.ultimate_skilltree.progress.SkillSavedData;
import com.dracs_stuff.ultimate_skilltree.tree.PointSource;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.resources.ResourceLocation;

public record PointsCondition(ResourceLocation pointType, int min) implements Condition {

    public static final MapCodec<PointsCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        ResourceLocation.CODEC.fieldOf("point_type").forGetter(PointsCondition::pointType),
        Codec.intRange(1, Integer.MAX_VALUE).fieldOf("min").forGetter(PointsCondition::min)
    ).apply(instance, PointsCondition::new));

    @Override
    public boolean test(SkillContext context) {
        SkillSavedData data = SkillSavedData.get(context.server());
        PointWallet wallet = new PointWallet(PointSource.global(), pointType);
        return data.getPoints(context.owner(), wallet) >= min;
    }

    @Override
    public MapCodec<? extends Condition> codec() {return CODEC;}
}
