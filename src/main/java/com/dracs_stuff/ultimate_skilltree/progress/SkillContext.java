package com.dracs_stuff.ultimate_skilltree.progress;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public record SkillContext(ServerPlayer actor, OwnerId owner, MinecraftServer server) {}
