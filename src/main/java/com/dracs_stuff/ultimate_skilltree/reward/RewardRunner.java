package com.dracs_stuff.ultimate_skilltree.reward;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;

import com.dracs_stuff.ultimate_skilltree.progress.SkillContext;
import com.mojang.logging.LogUtils;

public class RewardRunner {

    private static final Logger LOGGER = LogUtils.getLogger();

    public static boolean run(List<RewardEntry> entries, SkillContext context) {
        List<RewardEntry> toApply = new ArrayList<>();
        for (RewardEntry entry : entries) {
            if (entry.reward().canApply(context)) {
                toApply.add(entry);
            } else if (entry.onFailure() == FailureMode.CANCEL) {
                LOGGER.warn("Reward {} cannot be applied, cancelling.", entry.reward());
                return false;
            } else {
                LOGGER.warn("Reward {} cannot be applied, skipping.", entry.reward());
            }
        }

        List<RewardEntry> applied = new ArrayList<>();
        for (RewardEntry entry : toApply) {
            if (entry.reward().apply(context)) {
                applied.add(entry);
            } else if (entry.onFailure() == FailureMode.CANCEL) {
                LOGGER.warn("Reward {} failed, cancelling.", entry.reward());
                return false;
            } else {
                LOGGER.warn("Reward {} failed, skipping.");
            }
        }
        return true;
    }
}
