package com.sm.rpg.world;

import java.util.Random;

import com.sime.world.World;
import com.sm.rpg.content.MonsterArchetype;
import com.sm.rpg.content.MonsterCatalog;
import com.sm.rpg.content.NpcCatalog;
import com.sm.rpg.loop.GameLog;
import com.sm.rpg.model.RpgModel;
import com.sm.rpg.worldgen.ProceduralWorldGenerator;
import com.sm.rpg.worldgen.SpawnEntry;
import com.sm.rpg.worldgen.SpawnKind;
import com.sm.rpg.worldgen.WorldGenerator;

public final class RpgWorldBootstrap {

    private RpgWorldBootstrap() {
    }

    public static void initialize(World world, RpgModel model, Random rng, GameLog log) {
        initialize(world, model, rng, log, new ProceduralWorldGenerator(2, 3));
    }

    public static void initialize(World world, RpgModel model, Random rng, GameLog log, WorldGenerator generator) {
        var spawnPlan = generator.generate(world, model, rng, log);
        spawnPlayer(world, model, spawnPlan.playerX(), spawnPlan.playerY());
        spawnActors(world, model, rng, spawnPlan.spawns(), spawnPlan.playerX(), spawnPlan.playerY());

        log.add("A hostile biome surrounds you. Defeat all enemies.");
        log.add("Collect $ cells for gold and avoid danger hotspots.");
    }

    private static void spawnPlayer(World world, RpgModel model, int playerX, int playerY) {

        if (!GridWorld.isWalkable(world, playerX, playerY)) {
            var fallback = firstWalkableCell(world, model);
            playerX = fallback[0];
            playerY = fallback[1];
        }

        RpgEntityFactory.spawnPlayer(world, playerX, playerY);
    }

    private static void spawnActors(
        World world,
        RpgModel model,
        Random rng,
        java.util.List<SpawnEntry> plannedSpawns,
        int playerX,
        int playerY) {

        int spawnedMonsters = 0;
        for (var spawn : plannedSpawns) {
            if (spawn == null) {
                continue;
            }

            if (spawn.kind() == SpawnKind.MONSTER) {
                if (spawnedMonsters >= model.enemyCount()) {
                    continue;
                }
                var type = MonsterCatalog.byId(spawn.archetypeId());
                if (spawnMonsterAt(world, spawn.x(), spawn.y(), type, rng.nextInt(2))) {
                    spawnedMonsters++;
                }
                continue;
            }

            if (spawn.kind() == SpawnKind.FRIENDLY_NPC) {
                spawnNpcAt(world, spawn.x(), spawn.y(), spawn.archetypeId(), rng);
            }
        }

        while (spawnedMonsters < model.enemyCount()) {
            var cell = GridWorld.randomOpenUnoccupiedCell(world, rng, 400);
            if (cell == null) {
                break;
            }

            int distanceToPlayer = Math.abs(cell[0] - playerX) + Math.abs(cell[1] - playerY);
            if (distanceToPlayer < 8) {
                continue;
            }

            if (spawnMonsterAt(world, cell[0], cell[1], MonsterCatalog.random(rng), rng.nextInt(2))) {
                spawnedMonsters++;
            }
        }
    }

    private static boolean spawnMonsterAt(World world, int x, int y, MonsterArchetype archetype, int cooldown) {
        if (!GridWorld.isWalkable(world, x, y) || GridWorld.isOccupied(world, x, y, -1)) {
            return false;
        }

        RpgEntityFactory.spawnMonster(world, x, y, archetype, cooldown);
        return true;
    }

    private static boolean spawnNpcAt(World world, int x, int y, String archetypeId, Random rng) {
        if (!GridWorld.isWalkable(world, x, y) || GridWorld.isOccupied(world, x, y, -1)) {
            return false;
        }

        RpgEntityFactory.spawnFriendlyNpc(world, x, y, NpcCatalog.byId(archetypeId), rng);
        return true;
    }

    private static int[] firstWalkableCell(World world, RpgModel model) {
        for (int y = 1; y < model.height() - 1; y++) {
            for (int x = 1; x < model.width() - 1; x++) {
                if (GridWorld.isWalkable(world, x, y)) {
                    return new int[]{x, y};
                }
            }
        }

        throw new IllegalStateException("No walkable tile found for player spawn");
    }
}
