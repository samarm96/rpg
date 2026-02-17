package com.sm.rpg.worldgen;

import java.util.ArrayList;
import java.util.List;

public record WorldSpawnPlan(int playerX, int playerY, List<SpawnEntry> spawns) {

    public WorldSpawnPlan {
        spawns = spawns == null ? List.of() : List.copyOf(spawns);
    }

    public static WorldSpawnPlan empty(int playerX, int playerY) {
        return new WorldSpawnPlan(playerX, playerY, List.of());
    }

    public WorldSpawnPlan withSpawn(SpawnEntry spawn) {
        var next = new ArrayList<SpawnEntry>(spawns);
        next.add(spawn);
        return new WorldSpawnPlan(playerX, playerY, next);
    }
}

