package com.dracs_stuff.ultimate_skilltree.reward;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import com.dracs_stuff.ultimate_skilltree.compat.BackpackDestination;
import com.dracs_stuff.ultimate_skilltree.compat.CuriosDestination;
import com.dracs_stuff.ultimate_skilltree.log.LogCategory;
import com.dracs_stuff.ultimate_skilltree.log.UstLog;

import net.neoforged.fml.ModList;

public final class ItemDestinations {

    private static final Map<DestinationId, ItemDestination> AVAILABLE = new HashMap<>();

    static {
        AVAILABLE.put(DestinationId.INVENTORY, new InventoryDestination());

        if (ModList.get().isLoaded("curios")) {
            try {AVAILABLE.put(DestinationId.CURIOS, new CuriosDestination());}
            catch (LinkageError e) {UstLog.error(LogCategory.REWARD, "Curios is installed but incompatible : {}.", e.toString());}
        }

        if (ModList.get().isLoaded("sophisticatedbackpacks")) {
            try {AVAILABLE.put(DestinationId.BACKPACK, new BackpackDestination());}
            catch (LinkageError e) {UstLog.error(LogCategory.REWARD, "Sophisticated Backpacks is installed but incompatible : {}.", e.toString());}
        }

        UstLog.info(LogCategory.REWARD, "Item destinations available : {}.", AVAILABLE.keySet());
    }

    private ItemDestinations() {}

    public static Optional<ItemDestination> get(DestinationId id) {return Optional.ofNullable(AVAILABLE.get(id));}
}
