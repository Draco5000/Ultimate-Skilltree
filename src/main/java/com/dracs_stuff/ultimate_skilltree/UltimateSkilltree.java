package com.dracs_stuff.ultimate_skilltree;

import com.dracs_stuff.ultimate_skilltree.condition.ConditionTypes;
import com.dracs_stuff.ultimate_skilltree.experience.ExperienceSourceTypes;
import com.dracs_stuff.ultimate_skilltree.log.LogCategory;
import com.dracs_stuff.ultimate_skilltree.log.UstLog;
import com.dracs_stuff.ultimate_skilltree.reward.RewardTypes;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(UltimateSkilltree.MODID)
public class UltimateSkilltree {
	public static final String MODID = "ultimate_skilltree";

	public UltimateSkilltree(IEventBus modEventBus) {
		ConditionTypes.register(modEventBus);
		RewardTypes.register(modEventBus);
		ExperienceSourceTypes.register(modEventBus);
		UstLog.info(LogCategory.LOAD, "Ultimate Skilltree is loading.");
	}
	

}