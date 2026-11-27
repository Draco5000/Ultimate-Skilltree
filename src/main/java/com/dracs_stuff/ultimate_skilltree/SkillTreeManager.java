package com.dracs_stuff.ultimate_skilltree;

import java.util.HashMap;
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
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;

public class SkillTreeManager extends SimpleJsonResourceReloadListener {

    private static final Logger LOGGER = LogUtils.getLogger();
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
                LOGGER.error("Skill tree {} could not be read: {}", id, message);
                continue;
            }

            SkillTree tree = parsed.get();
            var errors = tree.validate();
            if (!errors.isEmpty()) {
                for (String error : errors) {
                    LOGGER.error("Skill tree {} is invalid : {}", id, error);
                }
                continue;
            }

            loaded.put(id, tree);
        }

        trees = Map.copyOf(loaded);
        LOGGER.info("Loaded {} skill tree(s).", trees.size());
    }

    public static Optional<SkillTree> get(ResourceLocation id) {
        return Optional.ofNullable(trees.get(id));
    }

    public static Set<ResourceLocation> ids() {
        return trees.keySet();
    }
}
