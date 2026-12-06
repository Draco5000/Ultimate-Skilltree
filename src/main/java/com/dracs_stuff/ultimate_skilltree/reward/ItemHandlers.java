package com.dracs_stuff.ultimate_skilltree.reward;

import java.util.List;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

public final class ItemHandlers {
    
    private ItemHandlers() {}

    public static int insert(IItemHandler handler, ItemStack template, int count, boolean simulate) {
        ItemStack left = template.copy();
        left.setCount(count);

        for (int slot = 0; slot < handler.getSlots() && !left.isEmpty(); slot++) {
            if (ItemStack.isSameItemSameComponents(handler.getStackInSlot(slot), left)) {left = handler.insertItem(slot, left, simulate);}
        }

        for (int slot = 0; slot < handler.getSlots() && !left.isEmpty(); slot ++) {
            if (handler.getStackInSlot(slot).isEmpty()) {left = handler.insertItem(slot, left, simulate);}
        }

        return count - left.getCount();
    }

    public static Placement give(IItemHandler handler, ItemStack stack) {
        ItemStack template = stack.copy();
        int[] before = snapshot(handler, template);
        int inserted = insert(handler, template, template.getCount(), false);
        int[] after = snapshot(handler, template);
        int[] given = new int[after.length];

        for (int slot = 0; slot < given.length; slot++) {given[slot] = Math.max(0, after[slot] - before[slot]);}

        return new Placement(inserted, context -> remove(handler, template, given));
    }

    public static Placement combine(List<Placement> placements) {
        int total = 0;
        for (Placement placement : placements) {total += placement.count();}

        return new Placement(total, context -> {for (int i = placements.size() - 1; i >= 0; i--) {placements.get(i).undo().undo(context);}});
    }

    private static int[] snapshot(IItemHandler handler, ItemStack template) {
        int[] counts = new int[handler.getSlots()];

        for (int slot = 0; slot < counts.length; slot++) {
            ItemStack stack = handler.getStackInSlot(slot);
            if (ItemStack.isSameItemSameComponents(stack, template)) {counts[slot] = stack.getCount();}
        }

        return counts;
    }

    private static void remove(IItemHandler handler, ItemStack template, int[] given) {
        for ( int slot = 0; slot < given.length && slot < handler.getSlots(); slot++) {
            if (given[slot] > 0 && ItemStack.isSameItemSameComponents(handler.getStackInSlot(slot), template)) {handler.extractItem(slot, given[slot], false);}
        }
    }
}
