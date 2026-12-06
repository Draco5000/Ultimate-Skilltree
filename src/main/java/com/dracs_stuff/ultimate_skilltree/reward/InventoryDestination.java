package com.dracs_stuff.ultimate_skilltree.reward;

import java.util.Optional;

import com.dracs_stuff.ultimate_skilltree.progress.SkillContext;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public class InventoryDestination implements ItemDestination {

    private static final int MAIN_SLOTS = 36;
    private static final int OFFHAND_SLOT = 40;

    @Override 
    public int room(ServerPlayer actor, ItemStack stack) {
        Inventory inventory = actor.getInventory();
        int limit = Math.min(stack.getMaxStackSize(), inventory.getMaxStackSize());
        int room = 0;

        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            if (slot < MAIN_SLOTS || slot == OFFHAND_SLOT) {
                ItemStack existing = inventory.getItem(slot);
                if (existing.isEmpty()) {room += limit;}
                else if (ItemStack.isSameItemSameComponents(existing, stack)) {room += Math.max(0, limit - existing.getCount());}
            }
        }
        return room;
    }

    @Override 
    public Placement give(ServerPlayer actor, ItemStack stack) {
        Inventory inventory = actor.getInventory();
        ItemStack template = stack.copy();
        int[] before = snapshot(inventory, stack);
        inventory.add(stack.copy());
        int[] after = snapshot(inventory, stack);
        int[] given = new int [after.length];
        int total = 0;

        for (int slot = 0; slot < given.length; slot++) {
            given[slot] = Math.max(0, after[slot] - before[slot]);
            total += given[slot];
        }

        int leftover = stack.getCount() - total;
        if (leftover > 0 && inventory.getItem(OFFHAND_SLOT).isEmpty()) {
            int limit = Math.min(template.getMaxStackSize(), inventory.getMaxStackSize());
            int amount = Math.min(leftover, limit);

            ItemStack inOffhand = template.copy();
            inOffhand.setCount(amount);
            inventory.setItem(OFFHAND_SLOT, inOffhand);

            given[OFFHAND_SLOT] += amount;
            total += amount;
        }

        return new Placement(total, context -> undo(actor, template, given));
    }

    private int[] snapshot(Inventory inventory, ItemStack template) {
        int[] counts = new int[inventory.getContainerSize()];
        for (int slot = 0; slot < counts.length; slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (ItemStack.isSameItemSameComponents(stack, template)) {
                counts[slot] += stack.getCount();
            }
        }
        return counts;
    }

    private void undo(ServerPlayer actor, ItemStack template, int[] given) {
        Inventory inventory = actor.getInventory();
        for (int slot = 0; slot < given.length && slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (given[slot] > 0 && ItemStack.isSameItemSameComponents(stack, template)) {
                stack.shrink(Math.min(given[slot], stack.getCount()));
            }
        }
    }
}
