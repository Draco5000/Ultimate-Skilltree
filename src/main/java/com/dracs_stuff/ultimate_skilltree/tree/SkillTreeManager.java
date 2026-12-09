package com.dracs_stuff.ultimate_skilltree.tree;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.dracs_stuff.ultimate_skilltree.experience.PointTypeManager;
import com.dracs_stuff.ultimate_skilltree.log.LogCategory;
import com.dracs_stuff.ultimate_skilltree.log.UstLog;
import com.dracs_stuff.ultimate_skilltree.progress.PointTypes;
import com.google.gson.Gson;
import com.google.gson.JsonElement;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;

public class SkillTreeManager extends SimpleJsonResourceReloadListener {
    private static final Gson GSON = new Gson();
    private static final String DIRECTORY = "skill_tree";

    private static volatile Map<ResourceLocation, SkillTree> trees = Map.of();

    public SkillTreeManager() {
        super(GSON, DIRECTORY);
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager resourceManager, ProfilerFiller profiler) {
        Map<ResourceLocation, SkillTree> loaded = new HashMap<>();

        for (Map.Entry<ResourceLocation, JsonElement> entry : files.entrySet()) {
            ResourceLocation id = entry.getKey();

            DataResult<SkillTree> result = SkillTree.CODEC.parse(JsonOps.INSTANCE, entry.getValue());
            Optional<SkillTree> parsed = result.result();
            if (parsed.isEmpty()) {
                String message = result.error().map(DataResult.Error::message).orElse("Unknown error.");
                UstLog.error(LogCategory.LOAD, "Skill tree {} could not be read: {}", id, message);
                continue;
            }

            SkillTree tree = parsed.get();
            var errors = tree.validate();
            if (!errors.isEmpty()) {
                for (String error : errors) {
                    UstLog.error(LogCategory.LOAD, "Skill tree {} is invalid : {}", id, error);
                }
                continue;
            }

            loaded.put(id, tree);
        }

        Map<ResourceLocation, SkillTree> valid = new HashMap<>();
        for (Map.Entry<ResourceLocation, SkillTree> entry : loaded.entrySet()) {
            List<String> errors = entry.getValue().validateReferences(entry.getKey(), loaded);
            if (errors.isEmpty()) {
                valid.put(entry.getKey(), entry.getValue());
            } else {
                for (String error : errors) {
                    UstLog.error(LogCategory.LOAD, "Skilltree {} is invalid : {}", entry.getKey(), error);
                }
            }
        }
        SkillDataReload.submitTrees(valid);
    }

    static void publish(Map<ResourceLocation, SkillTree> valid) {
        trees = Map.copyOf(valid);
        UstLog.info(LogCategory.LOAD, "Loaded {} skill tree(s).", trees.size());
    }

    public static Optional<SkillTree> get(ResourceLocation id) {
        return Optional.ofNullable(trees.get(id));
    }

    public static Set<ResourceLocation> ids() {
        return trees.keySet();
    }

    public static Set<ResourceLocation> pointTypes() {
        Set<ResourceLocation> result = new LinkedHashSet<>();
        result.add(PointTypes.DEFAULT);
        for (SkillTree tree : trees.values()) {
            result.addAll(tree.allPointTypes());
        }
        result.addAll(NodeGroupManager.pointTypes());
        result.addAll(PointTypeManager.all().keySet());
        return result;
    }
}
