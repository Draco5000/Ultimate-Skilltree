package com.dracs_stuff.ultimate_skilltree.experience;

import com.dracs_stuff.ultimate_skilltree.UltimateSkilltree;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ExperienceSourceTypes {

    public static final ResourceKey<Registry<MapCodec<? extends ExperienceSource>>> KEY = ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(UltimateSkilltree.MODID, "experience_source_type"));

    private static final DeferredRegister<MapCodec<? extends ExperienceSource>> TYPES = DeferredRegister.create(KEY, UltimateSkilltree.MODID);

    public static final Registry<MapCodec<? extends ExperienceSource>> REGISTRY = TYPES.makeRegistry(builder -> {});

    static {
        TYPES.register("custom_event", () -> CustomEventSource.CODEC);
    }

    public static void register(IEventBus modEventBus) {TYPES.register(modEventBus);}
}
