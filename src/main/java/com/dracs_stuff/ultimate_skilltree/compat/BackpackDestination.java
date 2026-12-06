package com.dracs_stuff.ultimate_skilltree.compat;

import java.util.ArrayList;
import java.util.List;

import com.dracs_stuff.ultimate_skilltree.reward.HandlerDestination;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.items.IItemHandler;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.util.PlayerInventoryProvider;

public class BackpackDestination extends HandlerDestination {

    @Override 
    protected List<IItemHandler> handlers(ServerPlayer actor) {
        List<IItemHandler> result = new ArrayList<>();
        PlayerInventoryProvider.get().runOnBackpacks(actor, (backpack, inventoryName, identifier, slot) -> {
            result.add(BackpackWrapper.fromStack(backpack).getInventoryHandler());
            return false;
        });
        return result;
    }
}
