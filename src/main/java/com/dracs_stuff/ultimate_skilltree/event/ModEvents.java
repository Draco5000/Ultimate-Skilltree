package com.dracs_stuff.ultimate_skilltree.event;

import com.dracs_stuff.ultimate_skilltree.UltimateSkilltree;
import com.dracs_stuff.ultimate_skilltree.tree.NodeGroupManager;
import com.dracs_stuff.ultimate_skilltree.tree.SkillTreeManager;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;

@EventBusSubscriber(modid = UltimateSkilltree.MODID)
public class ModEvents {

    @SubscribeEvent 
    public static void onAddReloadListeners(AddReloadListenerEvent event) {
        event.addListener(new SkillTreeManager());
        event.addListener(new NodeGroupManager());
    }
}
