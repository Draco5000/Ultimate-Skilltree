package com.dracs_stuff.ultimate_skilltree.experience;

import java.util.Map;
import java.util.function.Predicate;

import com.dracs_stuff.ultimate_skilltree.log.LogCategory;
import com.dracs_stuff.ultimate_skilltree.log.UstLog;
import com.dracs_stuff.ultimate_skilltree.progress.OwnerId;
import com.dracs_stuff.ultimate_skilltree.progress.PointWallet;
import com.dracs_stuff.ultimate_skilltree.progress.SkillContext;
import com.dracs_stuff.ultimate_skilltree.progress.SkillSavedData;
import com.dracs_stuff.ultimate_skilltree.tree.PointSource;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public final class Experience {

    private Experience() {}

    public static int fireCustomEvent(ServerPlayer player, ResourceLocation event, int times) {return award(player, source -> source instanceof CustomEventSource custom && custom.event().equals(event), times);}

    public static int award(ServerPlayer player, Predicate<ExperienceSource> matches, int times) {
        MinecraftServer server = player.getServer();
        SkillSavedData data = SkillSavedData.get(server);
        OwnerId owner = OwnerId.player(player.getUUID());
        SkillContext context = new SkillContext(player, owner, server);

        int matched = 0;
        for (Map.Entry<ResourceLocation, PointTypeDefinition> definition : PointTypeManager.all().entrySet()) {
            for (ExperienceEntry entry : definition.getValue().sources()) {
                if (matches.test(entry.source()) && entry.conditionsMet(context)) {
                    PointWallet wallet = new PointWallet(PointSource.global(), definition.getKey());
                    int before = data.getPoints(owner, wallet);
                    int gain = (int) Math.min(Integer.MAX_VALUE, (long) entry.amount() * times);
                    data.addPoints(owner, wallet, gain);
                    UstLog.debug(LogCategory.EXPERIENCE, "Experience of {} : {} -> {}.", definition.getKey(), before, data.getPoints(owner, wallet));
                    matched++;
                }
            }
        }
        return matched;
    }
}
