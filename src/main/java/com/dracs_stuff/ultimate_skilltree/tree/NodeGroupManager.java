package com.dracs_stuff.ultimate_skilltree.tree;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.slf4j.Logger;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

public class NodeGroupManager extends SimpleJsonResourceReloadListener {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new Gson();
    private static final String DIRECTORY = "node_group";

    private static volatile Map<ResourceLocation, NodeGroup> groups = Map.of();

    public NodeGroupManager() {
        super(GSON, DIRECTORY);
    }

    @Override 
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager resourceManager, ProfilerFiller profiler) {
        Map<ResourceLocation, NodeGroup> parsed = new HashMap<>();

        for (Map.Entry<ResourceLocation, JsonElement> entry : files.entrySet()) {
            ResourceLocation id = entry.getKey();

            DataResult<NodeGroup> result = NodeGroup.CODEC.parse(JsonOps.INSTANCE, entry.getValue());
            Optional<NodeGroup> group = result.result();
            if (group.isEmpty()) {
                String message = result.error().map(DataResult.Error::message).orElse("Unknown error.");
                LOGGER.error("Node group {} could not be read : {}", id, message);
            } else {
                parsed.put(id, group.get());
            }
        }

        SkillDataReload.submitGroups(parsed);
    }

    static void publish(Map<ResourceLocation, NodeGroup> valid) {
        groups = Map.copyOf(valid);
        LOGGER.info("Loaded {} node group(s).", groups.size());
    }

    public static Map<ResourceLocation, NodeGroup> groupsOf(NodeId node) {
        Map<ResourceLocation, NodeGroup> result = new LinkedHashMap<>();
        for (Map.Entry<ResourceLocation, NodeGroup> entry : groups.entrySet()) {
            if (entry.getValue().nodes().contains(node)) {
                result.put(entry.getKey(), entry.getValue());
            }
        }
        return result;
    }

    public static Set<ResourceLocation> pointTypes() {
        Set<ResourceLocation> result = new LinkedHashSet<>();
        for (NodeGroup group : groups.values()) {
            result.addAll(PointDeclaration.types(group.pointTypes()));
        }
        return result;
    }
}
