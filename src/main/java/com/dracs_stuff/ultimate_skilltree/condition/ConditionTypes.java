package com.dracs_stuff.ultimate_skilltree.condition;

import com.dracs_stuff.ultimate_skilltree.UltimateSkilltree;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ConditionTypes {

    public static final ResourceKey<Registry<MapCodec<? extends Condition>>> KEY =
        ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(UltimateSkilltree.MODID, "condition_type"));

    private static final DeferredRegister<MapCodec<? extends Condition>> TYPES =
        DeferredRegister.create(KEY, UltimateSkilltree.MODID);

    public static final Registry<MapCodec<? extends Condition>> REGISTRY =
        TYPES.makeRegistry(builder -> {});

    static {
        TYPES.register("xp_level", () -> XpLevelCondition.CODEC);
        TYPES.register("all", () -> AllCondition.CODEC);
        TYPES.register("any", () -> AnyCondition.CODEC);
        TYPES.register("not", () -> NotCondition.CODEC);
        TYPES.register("node_unlocked", () -> NodeUnlockedCondition.CODEC);
        TYPES.register("scoreboard", () -> ScoreboardCondition.CODEC);
        TYPES.register("advancement", () -> AdvancementCondition.CODEC);
        TYPES.register("node_available", () -> NodeAvailableCondition.CODEC);
        TYPES.register("points", () -> PointsCondition.CODEC);
    }

    public static void register(IEventBus modEventBus) {
        TYPES.register(modEventBus);
    }
}
