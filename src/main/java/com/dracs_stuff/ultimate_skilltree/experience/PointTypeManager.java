package com.dracs_stuff.ultimate_skilltree.experience;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.dracs_stuff.ultimate_skilltree.log.LogCategory;
import com.dracs_stuff.ultimate_skilltree.log.UstLog;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

public class PointTypeManager extends SimpleJsonResourceReloadListener {

    private static final Gson GSON = new Gson();
    private static final String DIRECTORY = "point_type";

    private static volatile Map<ResourceLocation, PointTypeDefinition> definitions = Map.of();

    public PointTypeManager() {super(GSON, DIRECTORY);}

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager resourceManager, ProfilerFiller profiler) {
        Map<ResourceLocation, PointTypeDefinition> parsed = new HashMap<>();

        for (Map.Entry<ResourceLocation, JsonElement> entry : files.entrySet()) {
            ResourceLocation id = entry.getKey();
            DataResult<PointTypeDefinition> result = PointTypeDefinition.CODEC.parse(JsonOps.INSTANCE, entry.getValue());
            Optional<PointTypeDefinition> definition = result.result();

            if (definition.isEmpty()) {
                String message = result.error().map(DataResult.Error::message).orElse("Unknown error.");
                UstLog.error(LogCategory.LOAD, "Point type {} could not be read : {}", id, message);
            } else {parsed.put(id, definition.get());}
        }

        definitions = Map.copyOf(parsed);
        UstLog.info(LogCategory.LOAD, "Loaded {} point type definition(s).", definitions.size());
    }

    public static Map<ResourceLocation, PointTypeDefinition> all() {return definitions;}

    public static int maxOf(ResourceLocation type) {
        PointTypeDefinition definition = definitions.get(type);
        if (definition == null) {return Integer.MAX_VALUE;}

        return definition.max().orElse(Integer.MAX_VALUE);
    }

    public static Set<ResourceLocation> customEvents() {
        Set<ResourceLocation> result = new LinkedHashSet<>();
        for (PointTypeDefinition definition : definitions.values()) {
            for (ExperienceEntry entry : definition.sources()) {
                if (entry.source() instanceof CustomEventSource custom) {
                    result.add(custom.event());
                }
            }
        }
        return result;
    }
}
