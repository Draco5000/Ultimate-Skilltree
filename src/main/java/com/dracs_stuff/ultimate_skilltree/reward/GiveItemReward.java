package com.dracs_stuff.ultimate_skilltree.reward;

import java.util.Optional;

import com.dracs_stuff.ultimate_skilltree.progress.SkillContext;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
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
    public Optional<RewardUndo> apply(SkillContext context) {
        ServerPlayer actor = context.actor();
        if (actor == null) {
            return Optional.empty();
        }

        Inventory inventory = actor.getInventory();
        int[] before = snapshot(inventory);

        ItemStack copy = item.copy();
        inventory.add(copy);
        int[] after = snapshot(inventory);
        int[] given = new int[after.length];
        for (int slot = 0; slot < given.length; slot++) {
            given[slot] = Math.max(0, after[slot] - before[slot]);
        }

        ItemEntity dropped = copy.isEmpty() ? null : actor.drop(copy, false);

        return Optional.of(undoContext -> undo(actor, given, dropped));
    }

    private int[] snapshot(Inventory inventory) {
        int[] counts = new int[inventory.getContainerSize()];
        for (int slot = 0; slot < counts.length; slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (ItemStack.isSameItemSameComponents(stack, item)) {
                counts[slot] += stack.getCount();
            }
        }
        return counts;
    }

    private void undo(ServerPlayer actor, int[] given, ItemEntity dropped) {
        if (dropped != null && !dropped.isRemoved()) {
            dropped.discard();
        }

        Inventory inventory = actor.getInventory();
        for (int slot = 0; slot < given.length && slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (given[slot] > 0 && ItemStack.isSameItemSameComponents(stack, item)) {
                stack.shrink(Math.min(given[slot], stack.getCount()));
            }
        }
    }

    @Override 
    public MapCodec<? extends Reward> codec() {
        return CODEC;
    }
}
