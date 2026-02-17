package com.sm.rpg.worldgen;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.sime.spatial.DefaultOutOfBoundsRule;
import com.sime.spatial.ScalarField2D;
import com.sime.world.World;
import com.sm.rpg.content.MonsterCatalog;
import com.sm.rpg.content.NpcCatalog;
import com.sm.rpg.loop.GameLog;
import com.sm.rpg.model.RpgModel;
import com.sm.rpg.world.RpgFields;

public final class ProceduralWorldGenerator implements WorldGenerator {

    private final int townCount;
    private final int dungeonCount;

    public ProceduralWorldGenerator(int townCount, int dungeonCount) {
        this.townCount = Math.max(1, townCount);
        this.dungeonCount = Math.max(1, dungeonCount);
    }

    @Override
    public String id() {
        return "procedural";
    }

    @Override
    public WorldSpawnPlan generate(World world, RpgModel model, Random rng, GameLog log) {
        int width = model.width();
        int height = model.height();

        var terrain = new double[height][width];
        var loot = new double[height][width];
        var landmarks = new double[height][width];

        fill(terrain, RpgFields.OPEN);
        fill(loot, 0.0);
        fill(landmarks, RpgFields.LANDMARK_NONE);

        buildBorders(terrain, width, height);
        scatterObstacles(terrain, model.obstacleCount(), rng, width, height);

        var towns = placeLandmarkRooms(
            terrain,
            landmarks,
            RpgFields.LANDMARK_TOWN,
            townCount,
            4,
            6,
            rng,
            width,
            height);

        var dungeons = placeLandmarkRooms(
            terrain,
            landmarks,
            RpgFields.LANDMARK_DUNGEON,
            dungeonCount,
            3,
            5,
            rng,
            width,
            height);

        connectHubs(terrain, towns, dungeons, rng, width, height);
        scatterLoot(loot, terrain, model.initialLootPiles(), rng, width, height);

        int[] playerSpawn = !towns.isEmpty()
            ? towns.get(0)
            : new int[]{Math.max(1, width / 2), Math.max(1, height / 2)};

        var spawns = new ArrayList<SpawnEntry>();
        spawns.addAll(buildMonsterSpawns(dungeons, terrain, model.enemyCount(), rng, width, height));
        spawns.addAll(buildFriendlyNpcSpawns(towns, terrain, rng, width, height));

        commitFields(world, terrain, loot, landmarks, width, height);

        log.add("Generated procedural world with " + towns.size() + " towns and " + dungeons.size() + " dungeons.");
        return new WorldSpawnPlan(playerSpawn[0], playerSpawn[1], spawns);
    }

    private static void buildBorders(double[][] terrain, int width, int height) {
        for (int x = 0; x < width; x++) {
            terrain[0][x] = RpgFields.WALL;
            terrain[height - 1][x] = RpgFields.WALL;
        }

        for (int y = 0; y < height; y++) {
            terrain[y][0] = RpgFields.WALL;
            terrain[y][width - 1] = RpgFields.WALL;
        }
    }

    private static void scatterObstacles(double[][] terrain, int obstacleCount, Random rng, int width, int height) {
        for (int i = 0; i < obstacleCount; i++) {
            int x = 1 + rng.nextInt(Math.max(1, width - 2));
            int y = 1 + rng.nextInt(Math.max(1, height - 2));
            terrain[y][x] = RpgFields.WALL;
        }
    }

    private static List<int[]> placeLandmarkRooms(
        double[][] terrain,
        double[][] landmarks,
        double landmarkCode,
        int count,
        int minRadius,
        int maxRadius,
        Random rng,
        int width,
        int height) {

        var hubs = new ArrayList<int[]>();

        int attempts = count * 120;
        while (hubs.size() < count && attempts-- > 0) {
            int cx = 2 + rng.nextInt(Math.max(1, width - 4));
            int cy = 2 + rng.nextInt(Math.max(1, height - 4));
            int radius = minRadius + rng.nextInt(Math.max(1, maxRadius - minRadius + 1));

            if (!isFarFromOtherHubs(cx, cy, hubs, radius + 3)) {
                continue;
            }

            carveRoom(terrain, landmarks, cx, cy, radius, landmarkCode, width, height);
            hubs.add(new int[]{cx, cy});
        }

        return hubs;
    }

    private static boolean isFarFromOtherHubs(int x, int y, List<int[]> hubs, int minDistance) {
        for (var hub : hubs) {
            int distance = Math.abs(hub[0] - x) + Math.abs(hub[1] - y);
            if (distance < minDistance) {
                return false;
            }
        }
        return true;
    }

    private static void carveRoom(
        double[][] terrain,
        double[][] landmarks,
        int cx,
        int cy,
        int radius,
        double landmarkCode,
        int width,
        int height) {

        int yStart = clamp(cy - radius, 1, height - 2);
        int yEnd = clamp(cy + radius, 1, height - 2);
        int xStart = clamp(cx - radius, 1, width - 2);
        int xEnd = clamp(cx + radius, 1, width - 2);

        for (int y = yStart; y <= yEnd; y++) {
            for (int x = xStart; x <= xEnd; x++) {
                terrain[y][x] = RpgFields.OPEN;
                landmarks[y][x] = landmarkCode;
            }
        }
    }

    private static void connectHubs(
        double[][] terrain,
        List<int[]> towns,
        List<int[]> dungeons,
        Random rng,
        int width,
        int height) {

        var hubs = new ArrayList<int[]>();
        hubs.addAll(towns);
        hubs.addAll(dungeons);

        if (hubs.size() <= 1) {
            return;
        }

        for (int i = 1; i < hubs.size(); i++) {
            carveCorridor(terrain, hubs.get(i - 1), hubs.get(i), rng.nextBoolean(), width, height);
        }
    }

    private static void carveCorridor(
        double[][] terrain,
        int[] a,
        int[] b,
        boolean xFirst,
        int width,
        int height) {

        int x = a[0];
        int y = a[1];

        if (xFirst) {
            while (x != b[0]) {
                x += Integer.compare(b[0], x);
                terrain[clamp(y, 1, height - 2)][clamp(x, 1, width - 2)] = RpgFields.OPEN;
            }
            while (y != b[1]) {
                y += Integer.compare(b[1], y);
                terrain[clamp(y, 1, height - 2)][clamp(x, 1, width - 2)] = RpgFields.OPEN;
            }
        } else {
            while (y != b[1]) {
                y += Integer.compare(b[1], y);
                terrain[clamp(y, 1, height - 2)][clamp(x, 1, width - 2)] = RpgFields.OPEN;
            }
            while (x != b[0]) {
                x += Integer.compare(b[0], x);
                terrain[clamp(y, 1, height - 2)][clamp(x, 1, width - 2)] = RpgFields.OPEN;
            }
        }
    }

    private static void scatterLoot(
        double[][] loot,
        double[][] terrain,
        int pileCount,
        Random rng,
        int width,
        int height) {

        int placed = 0;
        int attempts = Math.max(pileCount * 8, 400);
        while (placed < pileCount && attempts-- > 0) {
            int x = 1 + rng.nextInt(Math.max(1, width - 2));
            int y = 1 + rng.nextInt(Math.max(1, height - 2));

            if (terrain[y][x] >= RpgFields.WALL) {
                continue;
            }
            if (loot[y][x] > 0.0) {
                continue;
            }

            loot[y][x] = 1 + rng.nextInt(5);
            placed++;
        }
    }

    private static List<SpawnEntry> buildMonsterSpawns(
        List<int[]> dungeons,
        double[][] terrain,
        int targetEnemies,
        Random rng,
        int width,
        int height) {

        var spawns = new ArrayList<SpawnEntry>();

        for (var dungeon : dungeons) {
            for (int i = 0; i < 4; i++) {
                int ex = clamp(dungeon[0] + rng.nextInt(7) - 3, 1, width - 2);
                int ey = clamp(dungeon[1] + rng.nextInt(7) - 3, 1, height - 2);
                if (terrain[ey][ex] < RpgFields.WALL) {
                    spawns.add(new SpawnEntry(ex, ey, SpawnKind.MONSTER, MonsterCatalog.random(rng).id()));
                }
            }
        }

        while (spawns.size() < targetEnemies) {
            int x = 1 + rng.nextInt(Math.max(1, width - 2));
            int y = 1 + rng.nextInt(Math.max(1, height - 2));
            if (terrain[y][x] < RpgFields.WALL) {
                spawns.add(new SpawnEntry(x, y, SpawnKind.MONSTER, MonsterCatalog.random(rng).id()));
            }
        }

        return spawns;
    }

    private static List<SpawnEntry> buildFriendlyNpcSpawns(
        List<int[]> towns,
        double[][] terrain,
        Random rng,
        int width,
        int height) {

        var spawns = new ArrayList<SpawnEntry>();
        for (var town : towns) {
            int npcCount = 1 + rng.nextInt(2);
            for (int i = 0; i < npcCount; i++) {
                int nx = clamp(town[0] + rng.nextInt(5) - 2, 1, width - 2);
                int ny = clamp(town[1] + rng.nextInt(5) - 2, 1, height - 2);
                if (terrain[ny][nx] >= RpgFields.WALL) {
                    continue;
                }
                spawns.add(new SpawnEntry(nx, ny, SpawnKind.FRIENDLY_NPC, NpcCatalog.random(rng).id()));
            }
        }
        return spawns;
    }

    private static void commitFields(
        World world,
        double[][] terrainValues,
        double[][] lootValues,
        double[][] landmarkValues,
        int width,
        int height) {

        var fields = world.getFieldStore();

        var terrain = fields.createScalar2D(RpgFields.TERRAIN, height, width, DefaultOutOfBoundsRule.clamp());
        var loot = fields.createScalar2D(RpgFields.LOOT, height, width, DefaultOutOfBoundsRule.clamp());
        var danger = fields.createScalar2D(RpgFields.DANGER, height, width, DefaultOutOfBoundsRule.clamp());
        var landmarks = fields.createScalar2D(RpgFields.LANDMARKS, height, width, DefaultOutOfBoundsRule.clamp());

        writeField(terrain, terrainValues, width, height);
        writeField(loot, lootValues, width, height);
        writeField(landmarks, landmarkValues, width, height);

        danger.fill(0.0);
        danger.swap();
        danger.copyReadToWrite();
    }

    private static void writeField(ScalarField2D field, double[][] values, int width, int height) {
        field.fill(0.0);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                field.set(x, y, values[y][x]);
            }
        }
        field.swap();
        field.copyReadToWrite();
    }

    private static void fill(double[][] values, double value) {
        for (int y = 0; y < values.length; y++) {
            for (int x = 0; x < values[y].length; x++) {
                values[y][x] = value;
            }
        }
    }

    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
