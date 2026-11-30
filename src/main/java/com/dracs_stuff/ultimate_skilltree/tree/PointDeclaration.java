package com.dracs_stuff.ultimate_skilltree.tree;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.resources.ResourceLocation;

public record PointDeclaration(ResourceLocation type, BalanceScope balance) {

    private static final Codec<PointDeclaration> OBJECT_CODEC = RecordCodecBuilder.create(instance -> instance.group(
        ResourceLocation.CODEC.fieldOf("type").forGetter(PointDeclaration::type),
        BalanceScope.CODEC.optionalFieldOf("balance", BalanceScope.LOCAL).forGetter(PointDeclaration::balance)
    ).apply(instance, PointDeclaration::new));

    public static final Codec<PointDeclaration> CODEC = Codec.either(ResourceLocation.CODEC, OBJECT_CODEC).xmap(
        either -> either.map(type -> new PointDeclaration(type, BalanceScope.LOCAL), declaration -> declaration),
        declaration -> Either.<ResourceLocation, PointDeclaration>right(declaration)
    );

    public static Optional<PointDeclaration> find(List<PointDeclaration> declarations, ResourceLocation type) {
        for (PointDeclaration declaration : declarations) {
            if (declaration.type().equals(type)) {
                return Optional.of(declaration);
            }
        }
        return Optional.empty();
    }

    public static List<ResourceLocation> types(List<PointDeclaration> declarations) {
        List<ResourceLocation> result = new ArrayList<>();
        for (PointDeclaration declaration : declarations) {
            result.add(declaration.type());
        }
        return result;
    }

    public static boolean hasDuplicateTypes(List<PointDeclaration> declarations) {
        List<ResourceLocation> types = types(declarations);
        return new HashSet<>(types).size() != types.size();
    }
}
