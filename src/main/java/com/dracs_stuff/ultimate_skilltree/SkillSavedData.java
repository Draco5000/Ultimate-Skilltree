package com.dracs_stuff.ultimate_skilltree;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;

public class SkillSavedData extends SavedData {

    private static final String FILE_NAME = "ultimate_skilltree_progress";
    private static final String KEY_OWNERS = "owners";
    private static final String KEY_OWNER_TYPE = "type";
    private static final String KEY_OWNER_ID = "id";
    private static final String KEY_NODES = "nodes";
    private static final String KEY_TREE = "tree";
    private static final String KEY_NODE = "node";

    private final Map<OwnerId, Set<NodeId>> unlocked = new HashMap<>();

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag ownersList = new ListTag();

        for (Map.Entry<OwnerId, Set<NodeId>> entry : unlocked.entrySet()) {
            OwnerId owner = entry.getKey();

            CompoundTag ownerTag = new CompoundTag();
            ownerTag.putString(KEY_OWNER_TYPE, owner.type());
            ownerTag.putString(KEY_OWNER_ID, owner.id());

            ListTag nodesList = new ListTag();
            for (NodeId node : entry.getValue()) {
                CompoundTag nodeTag = new CompoundTag();
                nodeTag.putString(KEY_TREE, node.tree().toString());
                nodeTag.putString(KEY_NODE, node.node());
                nodesList.add(nodeTag);
            }

            ownerTag.put(KEY_NODES, nodesList);
            ownersList.add(ownerTag);
        }

        tag.put(KEY_OWNERS, ownersList);
        return tag;
    }

    public static SkillSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        SkillSavedData data = new SkillSavedData();

        ListTag ownersList = tag.getList(KEY_OWNERS, Tag.TAG_COMPOUND);
        for (int i = 0; i < ownersList.size(); i++) {
            CompoundTag ownerTag = ownersList.getCompound(i);
            OwnerId owner = new OwnerId(
                ownerTag.getString(KEY_OWNER_TYPE),
                ownerTag.getString(KEY_OWNER_ID)
            );

            Set<NodeId> nodes = new HashSet<>();
            ListTag nodesList = ownerTag.getList(KEY_NODES, Tag.TAG_COMPOUND);
            for (int j = 0; j < nodesList.size(); j++) {
                CompoundTag nodeTag = nodesList.getCompound(j);
                ResourceLocation tree = ResourceLocation.parse(nodeTag.getString(KEY_TREE));
                nodes.add(NodeId.of(tree, nodeTag.getString(KEY_NODE)));
            }

            data.unlocked.put(owner, nodes);
        }

        return data;
    }

    public static SkillSavedData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
            new SavedData.Factory<>(SkillSavedData::new, SkillSavedData::load, null),
            FILE_NAME
        );
    }

    public boolean isUnlocked(OwnerId owner, NodeId node) {
        return unlocked.getOrDefault(owner, new HashSet<>()).contains(node);
    }

    public void unlock(OwnerId owner, NodeId node) {
        unlocked.computeIfAbsent(owner, k -> new HashSet<>()).add(node);
        setDirty();
    }

    public Set<NodeId> getUnlocked(OwnerId owner) {
        return Set.copyOf(unlocked.getOrDefault(owner, Set.of()));
    }
}
