package com.dracs_stuff.ultimate_skilltree.condition;

import java.util.Optional;

import com.dracs_stuff.ultimate_skilltree.log.LogCategory;
import com.dracs_stuff.ultimate_skilltree.log.UstLog;
import com.dracs_stuff.ultimate_skilltree.progress.SkillContext;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;

public record ScoreboardCondition(String objective, int min, Optional<String> holder) implements Condition {

    public static final MapCodec<ScoreboardCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Codec.STRING.fieldOf("objective").forGetter(ScoreboardCondition::objective),
        Codec.INT.fieldOf("min").forGetter(ScoreboardCondition::min),
        Codec.STRING.optionalFieldOf("holder").forGetter(ScoreboardCondition::holder)
    ).apply(instance, ScoreboardCondition::new));

    @Override 
    public boolean test(SkillContext context) {
        Scoreboard scoreboard = context.server().getScoreboard();
        Objective found = scoreboard.getObjective(objective);
        if (found == null) {
            UstLog.debug(LogCategory.CONDITION, "Scoreboard objective '{}' does not exist.", objective);
            return false;
        }

        ScoreHolder scoreHolder;
        if (holder.isPresent()) {scoreHolder = ScoreHolder.forNameOnly(holder.get());
        } else if (context.actor() != null) {scoreHolder = context.actor();
        } else {return false;}

        ReadOnlyScoreInfo score = scoreboard.getPlayerScoreInfo(scoreHolder, found);
        return score != null && score.value() >= min;
    }

    @Override 
    public MapCodec<? extends Condition> codec() {return CODEC;}
}
