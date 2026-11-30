package com.dracs_stuff.ultimate_skilltree.progress;

import java.util.UUID;

public record OwnerId(String type, String id) {
    public static final OwnerId GLOBAL = new OwnerId("global", "global");

    public static OwnerId player(UUID uuid) {
        return new OwnerId("player", uuid.toString());
    }
}
