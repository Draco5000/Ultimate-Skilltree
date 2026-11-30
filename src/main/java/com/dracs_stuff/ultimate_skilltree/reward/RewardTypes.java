package com.dracs_stuff.ultimate_skilltree.reward;

import com.dracs_stuff.ultimate_skilltree.UltimateSkilltree;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public class RewardTypes {

    public static final ResourceKey<Registry<MapCodec<? extends Reward>>> KEY =
        ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(UltimateSkilltree.MODID, "reward_type"));

    private static final DeferredRegister<MapCodec<? extends Reward>> TYPES =
        DeferredRegister.create(KEY, UltimateSkilltree.MODID);

    public static final Registry<MapCodec<? extends Reward>> REGISTRY =
        TYPES.makeRegistry(builder -> {});

    static {
        TYPES.register("commands", () -> CommandsReward.CODEC);
        TYPES.register("function", () -> FunctionReward.CODEC);
        TYPES.register("give_item", () -> GiveItemReward.CODEC);
    }

    public static void register(IEventBus modEventBus) {
        TYPES.register(modEventBus);
    }
}
