package com.dracs_stuff.ultimate_skilltree.reward;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.dracs_stuff.ultimate_skilltree.log.LogCategory;
import com.dracs_stuff.ultimate_skilltree.log.UstLog;
import com.dracs_stuff.ultimate_skilltree.progress.SkillContext;

public class RewardRunner {

    public static boolean run(List<RewardEntry> entries, SkillContext context) {
        List<RewardEntry> toApply = new ArrayList<>();
        for (RewardEntry entry : entries) {
            if (entry.reward().canApply(context)) {
                toApply.add(entry);
            } else if (entry.onFailure() == FailureMode.CANCEL) {
                UstLog.warn(LogCategory.REWARD, "Reward {} cannot be applied, cancelling.", entry.reward());
                return false;
            } else {
                UstLog.warn(LogCategory.REWARD, "Reward {} cannot be applied, skipping.", entry.reward());
            }
        }

        List<RewardUndo> applied = new ArrayList<>();
        for (RewardEntry entry : toApply) {
            Optional<RewardUndo> undo = entry.reward().apply(context);
            if (undo.isPresent()) {
                applied.add(undo.get());
            } else if (entry.onFailure() == FailureMode.CANCEL) {
                UstLog.warn(LogCategory.REWARD, "Reward {} failed, cancelling.", entry.reward());
                undoAll(applied, context);
                return false;
            } else {
                UstLog.warn(LogCategory.REWARD, "Reward {} failed, skipping.", entry.reward());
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
