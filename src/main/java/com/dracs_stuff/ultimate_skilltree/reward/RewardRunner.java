package com.dracs_stuff.ultimate_skilltree.reward;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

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

        List<RewardUndo> applied = new ArrayList<>();
        for (RewardEntry entry : toApply) {
            Optional<RewardUndo> undo = entry.reward().apply(context);
            if (undo.isPresent()) {
                applied.add(undo.get());
            } else if (entry.onFailure() == FailureMode.CANCEL) {
                LOGGER.warn("Reward {} failed, cancelling.", entry.reward());
                undoAll(applied, context);
                return false;
            } else {
                LOGGER.warn("Reward {} failed, skipping.", entry.reward());
            }
        }
        return true;
    }

    private static void undoAll(List<RewardUndo> applied, SkillContext context) {
        for (int i = applied.size() - 1; i >= 0; i--) {
            applied.get(i).undo(context);
        }
    }
}
