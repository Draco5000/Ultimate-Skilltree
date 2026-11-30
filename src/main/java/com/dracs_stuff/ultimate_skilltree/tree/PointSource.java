package com.dracs_stuff.ultimate_skilltree.tree;

import java.util.Locale;
import java.util.Optional;

import net.minecraft.resources.ResourceLocation;

public record PointSource(Kind kind, String id) {

    public enum Kind {
        GLOBAL,
        GROUP,
        TREE,
        NODE
    }

    public static PointSource global() {return new PointSource(Kind.GLOBAL, "");}

    public static PointSource group(ResourceLocation id) {return new PointSource(Kind.GROUP, id.toString());}

    public static PointSource tree(ResourceLocation id) {return new PointSource(Kind.TREE, id.toString());}

    public static PointSource node(NodeId id) {return new PointSource(Kind.NODE, id.tree() + "/" + id.node());}

    public static Optional<PointSource> of(String kind, String id) {
        for (Kind value : Kind.values()) {
            if (value.name().equals(kind)) {return Optional.of(new PointSource(value, id));}
        }
        return Optional.empty();
    }

    @Override 
    public String toString() {
        if (kind == Kind.GLOBAL) {
            return "global";
        }
        return kind.name().toLowerCase(Locale.ROOT) + " " + id;
    }
}
