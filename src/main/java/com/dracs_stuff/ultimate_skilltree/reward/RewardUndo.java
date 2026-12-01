package com.dracs_stuff.ultimate_skilltree.reward;

import com.dracs_stuff.ultimate_skilltree.progress.SkillContext;

public interface RewardUndo {

    RewardUndo NOTHING = context -> {};

    void undo(SkillContext context);
}
