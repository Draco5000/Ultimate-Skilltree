package com.dracs_stuff.ultimate_skilltree.event;

import com.dracs_stuff.ultimate_skilltree.UltimateSkilltree;
import com.dracs_stuff.ultimate_skilltree.experience.PointTypeManager;
import com.dracs_stuff.ultimate_skilltree.progress.SkillClaims;
import com.dracs_stuff.ultimate_skilltree.tree.NodeGroupManager;
import com.dracs_stuff.ultimate_skilltree.tree.SkillTreeManager;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

@EventBusSubscriber(modid = UltimateSkilltree.MODID)
public class ModEvents {

    @SubscribeEvent 
    public static void onAddReloadListeners(AddReloadListenerEvent event) {
        event.addListener(new SkillTreeManager());
        event.addListener(new NodeGroupManager());
        event.addListener(new PointTypeManager());
    }

    @SubscribeEvent 
    public static void onServerStopped(ServerStoppedEvent event) {
        SkillClaims.clearCooldowns();
    }
}
