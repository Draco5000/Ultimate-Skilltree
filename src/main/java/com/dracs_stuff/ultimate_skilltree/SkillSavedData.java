package com.dracs_stuff.ultimate_skilltree;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.saveddata.SavedData;

public class SkillSavedData extends SavedData {
    private final Map<OwnerId, Set<NodeId>> unlocked = new HashMap<>();

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        return tag;
    }

    public boolean isUnlocked(OwnerId owner, NodeId node) {
        return unlocked.getOrDefault(owner, new HashSet<>()).contains(node);
    }

    public void unlock(OwnerId owner, NodeId node) {
        unlocked.computeIfAbsent(owner, k -> new HashSet<>()).add(node);
        setDirty();
    }
}
