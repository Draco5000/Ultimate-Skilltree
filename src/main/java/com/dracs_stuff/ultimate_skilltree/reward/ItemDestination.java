package com.dracs_stuff.ultimate_skilltree.reward;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public interface ItemDestination {

    int room(ServerPlayer actor, ItemStack stack);

    Placement give(ServerPlayer actor, ItemStack stack);
}
