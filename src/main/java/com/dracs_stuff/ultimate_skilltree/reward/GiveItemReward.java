package com.dracs_stuff.ultimate_skilltree.reward;

import com.dracs_stuff.ultimate_skilltree.progress.SkillContext;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public record GiveItemReward(ItemStack item) implements Reward {

    public static final MapCodec<GiveItemReward> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        ItemStack.CODEC.fieldOf("item").forGetter(GiveItemReward::item)
    ).apply(instance, GiveItemReward::new));

    @Override 
    public boolean canApply(SkillContext context) {
        ServerPlayer actor = context.actor();
        if (actor == null) {
            return false;
        }
        Inventory inventory = actor.getInventory();
        return inventory.getFreeSlot() != -1 || inventory.getSlotWithRemainingSpace(item) != -1;
    }

    @Override 
    public boolean apply(SkillContext context) {
        ServerPlayer actor = context.actor();
        if (actor == null) {
            return false;
        }
        ItemStack copy = item.copy();
        if (!actor.getInventory().add(copy)) {
            actor.drop(copy, false);
        }
        return true;
    }

    @Override 
    public MapCodec<? extends Reward> codec() {
        return CODEC;
    }
}
