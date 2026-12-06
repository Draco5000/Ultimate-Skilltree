package com.dracs_stuff.ultimate_skilltree.reward;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.dracs_stuff.ultimate_skilltree.progress.SkillContext;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public record GiveItemReward(ItemStack item, List<DestinationId> destinations) implements Reward {

    private static final List<DestinationId> DEFAULT_DESTINATIONS = List.of(DestinationId.INVENTORY, DestinationId.BACKPACK, DestinationId.CURIOS);
    public static final MapCodec<GiveItemReward> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        ItemStack.CODEC.fieldOf("item").forGetter(GiveItemReward::item),
        DestinationId.CODEC.listOf().optionalFieldOf("destinations", DEFAULT_DESTINATIONS).forGetter(GiveItemReward::destinations)
    ).apply(instance, GiveItemReward::new));

    public GiveItemReward {destinations = List.copyOf(destinations);}

    @Override 
    public boolean canApply(SkillContext context) {
        ServerPlayer actor = context.actor();
        if (actor == null) {
            return false;
        }
        for (ItemDestination destination : availableDestinations()) {if (destination.room(actor, item) > 0) {return true;}}
        return false;
    }

    @Override 
    public Optional<RewardUndo> apply(SkillContext context) {
        ServerPlayer actor = context.actor();
        if (actor == null) {
            return Optional.empty();
        }

        ItemStack remaining = item.copy();
        List<RewardUndo> undos = new ArrayList<>();
        for (ItemDestination destination : availableDestinations()) {
            if (!remaining.isEmpty()) {
                Placement placement = destination.give(actor, remaining);
                remaining.shrink(placement.count());
                undos.add(placement.undo());
            }
        }

        ItemEntity dropped = remaining.isEmpty() ? null : actor.drop(remaining, false);
        return Optional.of(undoContext -> undoAll(undos, dropped, undoContext));
    }

    private static void undoAll(List<RewardUndo> undos, ItemEntity dropped, SkillContext context) {
        if (dropped != null && !dropped.isRemoved()) {dropped.discard();}
        for (int i = undos.size() - 1; i >= 0; i--) {
            undos.get(i).undo(context);
        }
    }

    private List<ItemDestination> availableDestinations() {
        List<ItemDestination> result = new ArrayList<>();
        for (DestinationId id : destinations) {
            ItemDestinations.get(id).ifPresent(result::add);
        }
        return result;
    }

    @Override 
    public MapCodec<? extends Reward> codec() {return CODEC;}
}
