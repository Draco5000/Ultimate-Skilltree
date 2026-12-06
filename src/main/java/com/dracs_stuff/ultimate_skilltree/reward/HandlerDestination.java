package com.dracs_stuff.ultimate_skilltree.reward;

import java.util.ArrayList;
import java.util.List;

import com.dracs_stuff.ultimate_skilltree.log.LogCategory;
import com.dracs_stuff.ultimate_skilltree.log.UstLog;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

public abstract class HandlerDestination implements ItemDestination {

    protected abstract List<IItemHandler> handlers(ServerPlayer actor);

    @Override 
    public int room(ServerPlayer actor, ItemStack stack) {
        int room = 0;

        for (IItemHandler handler : safeHandlers(actor)) {room += ItemHandlers.insert(handler, stack, stack.getCount(), true);}

        return Math.min(room, stack.getCount());
    }

    @Override 
    public Placement give(ServerPlayer actor, ItemStack stack) {
        int left = stack.getCount();
        List<Placement> placements = new ArrayList<>();

        for (IItemHandler handler : prioritized(actor, stack)) {
            if (left > 0) {
                ItemStack part = stack.copy();
                part.setCount(left);
                Placement placement = ItemHandlers.give(handler, part);
                left -= placement.count();
                placements.add(placement);
            }
        }

        return ItemHandlers.combine(placements);
    }

    private List<IItemHandler> safeHandlers(ServerPlayer actor) {
        try {return handlers(actor);}
        catch (LinkageError e) {
            UstLog.error(LogCategory.REWARD, "Item destination {} is incompatible with the installed mod version : {}.", getClass().getSimpleName(), e.toString());
            return List.of();
        }
    }

    private List<IItemHandler> prioritized(ServerPlayer actor, ItemStack stack) {
        List<IItemHandler> matching = new ArrayList<>();
        List<IItemHandler> others = new ArrayList<>();
        for (IItemHandler handler : safeHandlers(actor)) {
            if (contains(handler, stack)) {matching.add(handler);
            } else {others.add(handler);}
        }
        matching.addAll(others);
        return matching;
    }

    private static boolean contains(IItemHandler handler, ItemStack stack) {
        for (int slot = 0; slot < handler.getSlots(); slot++) {if (ItemStack.isSameItemSameComponents(handler.getStackInSlot(slot), stack)) {return true;}}
        return false;
    }
}
