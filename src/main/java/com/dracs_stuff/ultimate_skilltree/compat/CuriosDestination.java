package com.dracs_stuff.ultimate_skilltree.compat;

import java.util.ArrayList;
import java.util.List;

import com.dracs_stuff.ultimate_skilltree.reward.HandlerDestination;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.items.IItemHandler;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

public class CuriosDestination extends HandlerDestination {

    @Override 
    protected List<IItemHandler> handlers(ServerPlayer actor) {
        List<IItemHandler> result = new ArrayList<>();
        CuriosApi.getCuriosInventory(actor).ifPresent(inventory -> {
            for (ICurioStacksHandler slotType : inventory.getCurios().values()) {result.add(slotType.getStacks());}
        });

        return result;
    }
}
