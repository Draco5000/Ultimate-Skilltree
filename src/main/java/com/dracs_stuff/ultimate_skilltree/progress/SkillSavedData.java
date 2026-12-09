package com.dracs_stuff.ultimate_skilltree.progress;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.dracs_stuff.ultimate_skilltree.experience.PointTypeManager;
import com.dracs_stuff.ultimate_skilltree.tree.NodeId;
import com.dracs_stuff.ultimate_skilltree.tree.PointSource;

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
    private static final String KEY_POINTS = "points";
    private static final String KEY_AMOUNT = "amount";
    private static final String KEY_POINT_TYPE = "point_type";
    private static final String KEY_SOURCE_KIND = "source_kind";
    private static final String KEY_SOURCE_ID = "source_id";

    private final Map<OwnerId, Set<NodeId>> unlocked = new HashMap<>();
    private final Map<OwnerId, Map<PointWallet, Integer>> points = new HashMap<>();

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

        ListTag pointsList = new ListTag();
        for (Map.Entry<OwnerId, Map<PointWallet, Integer>> ownerEntry : points.entrySet()) {
            for (Map.Entry<PointWallet, Integer> balance : ownerEntry.getValue().entrySet()) {
                CompoundTag pointsTag = new CompoundTag();
                pointsTag.putString(KEY_OWNER_TYPE, ownerEntry.getKey().type());
                pointsTag.putString(KEY_OWNER_ID, ownerEntry.getKey().id());
                pointsTag.putString(KEY_SOURCE_KIND, balance.getKey().source().kind().name());
                pointsTag.putString(KEY_SOURCE_ID, balance.getKey().source().id());
                pointsTag.putString(KEY_POINT_TYPE, balance.getKey().type().toString());
                pointsTag.putInt(KEY_AMOUNT, balance.getValue());
                pointsList.add(pointsTag);
            }
        }
        tag.put(KEY_POINTS, pointsList);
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

        ListTag pointsList = tag.getList(KEY_POINTS, Tag.TAG_COMPOUND);
        for (int i = 0; i < pointsList.size(); i++) {
            CompoundTag pointsTag = pointsList.getCompound(i);
            OwnerId owner = new OwnerId(
                pointsTag.getString(KEY_OWNER_TYPE),
                pointsTag.getString(KEY_OWNER_ID)
            );

            String rawType = pointsTag.getString(KEY_POINT_TYPE);
            ResourceLocation type = rawType.isEmpty() ? PointTypes.DEFAULT : ResourceLocation.tryParse(rawType);
            if (type == null) {
                continue;
            }

            PointSource source = PointSource.global();
            if (pointsTag.contains(KEY_SOURCE_KIND)) {
                Optional<PointSource> parsed = PointSource.of(pointsTag.getString(KEY_SOURCE_KIND), pointsTag.getString(KEY_SOURCE_ID));
                if (parsed.isEmpty()) {continue;}
                source = parsed.get();
            }

            int amount = pointsTag.getInt(KEY_AMOUNT);
            if (amount > 0) {
                data.points.computeIfAbsent(owner, k -> new HashMap<>()).put(new PointWallet(source, type), amount);
            }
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

    public void lock(OwnerId owner, NodeId node) {
        Set<NodeId> nodes = unlocked.get(owner);
        if (nodes != null && nodes.remove(node)) {
            setDirty();
        }
    }

    public Set<NodeId> getUnlocked(OwnerId owner) {
        return Set.copyOf(unlocked.getOrDefault(owner, Set.of()));
    }

    public int getPoints(OwnerId owner, PointWallet wallet) {
        return points.getOrDefault(owner, Map.of()).getOrDefault(wallet, 0);
    }

    public Map<PointWallet, Integer> getAllPoints(OwnerId owner) {
        return Map.copyOf(points.getOrDefault(owner, Map.of()));
    }

    public void setPoints(OwnerId owner, PointWallet wallet, int amount) {
        int clamped = Math.min(PointTypeManager.maxOf(wallet.type()), Math.max(0, amount));
        if (clamped == 0) {
            Map<PointWallet, Integer> balances = points.get(owner);
            if (balances != null) {
                balances.remove(wallet);
                if (balances.isEmpty()) {
                    points.remove(owner);
                }
            }
        } else {
            points.computeIfAbsent(owner, k -> new HashMap<>()).put(wallet, clamped);
        }
        setDirty();
    }

    public void addPoints(OwnerId owner, PointWallet wallet, int amount) {
        long total = (long) getPoints(owner, wallet) + amount;
        setPoints(owner, wallet, (int) Math.max(0, Math.min(Integer.MAX_VALUE, total)));
    }
}
