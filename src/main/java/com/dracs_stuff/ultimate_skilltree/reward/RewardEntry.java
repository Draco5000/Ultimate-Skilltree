package com.dracs_stuff.ultimate_skilltree.reward;

import java.util.Optional;

import com.dracs_stuff.ultimate_skilltree.tree.Visibility;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.network.chat.Component;

public record RewardEntry(Reward reward, FailureMode onFailure, Visibility visibility) {

    public static final Codec<RewardEntry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Reward.MAP_CODEC.forGetter(RewardEntry::reward),
        FailureMode.CODEC.optionalFieldOf("on_failure", FailureMode.IGNORE).forGetter(RewardEntry::onFailure),
        Visibility.CODEC.optionalFieldOf("visibility", Visibility.VISIBLE).forGetter(RewardEntry::visibility)
    ).apply(instance, RewardEntry::new));

    public Optional<Component> view(boolean unlocked) {return visibility.resolve(reward.describe(), unlocked);}
}
