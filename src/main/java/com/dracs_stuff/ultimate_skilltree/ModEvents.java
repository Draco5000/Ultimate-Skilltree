package com.dracs_stuff.ultimate_skilltree;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;

@EventBusSubscriber(modid = UltimateSkilltree.MODID)
public class ModEvents {

    @SubscribeEvent 
    public static void onAddReloadListeners(AddReloadListenerEvent event) {
        event.addListener(new SkillTreeManager());
    }
}
