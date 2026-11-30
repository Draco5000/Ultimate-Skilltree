package com.dracs_stuff.ultimate_skilltree.reward;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record RewardEntry(Reward reward, FailureMode onFailure) {

    public static final Codec<RewardEntry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Reward.MAP_CODEC.forGetter(RewardEntry::reward),
        FailureMode.CODEC.optionalFieldOf("on_failure", FailureMode.IGNORE).forGetter(RewardEntry::onFailure)
    ).apply(instance, RewardEntry::new));
}
