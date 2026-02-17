package com.sm.rpg.worldgen;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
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

public final class HandmadeWorldGenerator implements WorldGenerator {

    private final String resourcePath;

    public HandmadeWorldGenerator(String resourcePath) {
        this.resourcePath = resourcePath;
    }

    @Override
    public String id() {
        return "handmade:" + resourcePath;
    }

    @Override
    public WorldSpawnPlan generate(World world, RpgModel model, Random rng, GameLog log) {
        var lines = loadLines(resourcePath);
        if (lines.isEmpty()) {
            throw new IllegalArgumentException("Handmade world is empty: " + resourcePath);
        }

        int mapHeight = lines.size();
        int mapWidth = lines.stream().mapToInt(String::length).max().orElse(0);

        if (mapWidth != model.width() || mapHeight != model.height()) {
            throw new IllegalArgumentException(
                "Handmade world dimensions mismatch for '" + resourcePath + "'. "
                    + "Map is " + mapWidth + "x" + mapHeight
                    + " but model is " + model.width() + "x" + model.height());
        }

        var terrain = new double[mapHeight][mapWidth];
        var loot = new double[mapHeight][mapWidth];
        var landmarks = new double[mapHeight][mapWidth];

        fill(terrain, RpgFields.OPEN);
        fill(loot, 0.0);
        fill(landmarks, RpgFields.LANDMARK_NONE);

        var spawns = new ArrayList<SpawnEntry>();
        int[] playerSpawn = null;

        for (int y = 0; y < mapHeight; y++) {
            var row = lines.get(y);
            for (int x = 0; x < mapWidth; x++) {
                char c = x < row.length() ? row.charAt(x) : ' ';

                switch (c) {
                    case '#':
                        terrain[y][x] = RpgFields.WALL;
                        break;
                    case 'P':
                    case '@':
                        playerSpawn = new int[]{x, y};
                        break;
                    case '$':
                        loot[y][x] = 2.0;
                        break;
                    case '1', '2', '3', '4', '5', '6', '7', '8', '9':
                        loot[y][x] = c - '0';
                        break;
                    case 'T':
                        landmarks[y][x] = RpgFields.LANDMARK_TOWN;
                        break;
                    case 'D':
                        landmarks[y][x] = RpgFields.LANDMARK_DUNGEON;
                        break;
                    case '!', ';', ',':
                        // Hand-made maps can include these visual chars without special behavior.
                        break;
                    default:
                        var monster = MonsterCatalog.fromMapSymbol(c);
                        if (monster != null) {
                            spawns.add(new SpawnEntry(x, y, SpawnKind.MONSTER, monster.id()));
                            break;
                        }

                        var npc = NpcCatalog.fromMapSymbol(c);
                        if (npc != null) {
                            spawns.add(new SpawnEntry(x, y, SpawnKind.FRIENDLY_NPC, npc.id()));
                            break;
                        }
                        break;
                }
            }
        }

        if (playerSpawn == null) {
            playerSpawn = firstOpenCell(terrain, mapWidth, mapHeight);
        }

        commitFields(world, terrain, loot, landmarks, mapWidth, mapHeight);

        log.add("Loaded hand-made world: " + resourcePath);
        return new WorldSpawnPlan(playerSpawn[0], playerSpawn[1], spawns);
    }

    public static int[] dimensions(String resourcePath) {
        var lines = loadLines(resourcePath);
        if (lines.isEmpty()) {
            throw new IllegalArgumentException("Handmade world is empty: " + resourcePath);
        }
        int mapHeight = lines.size();
        int mapWidth = lines.stream().mapToInt(String::length).max().orElse(0);
        return new int[]{mapWidth, mapHeight};
    }

    private static List<String> loadLines(String resourcePath) {
        ClassLoader classLoader = HandmadeWorldGenerator.class.getClassLoader();

        try (InputStream in = classLoader.getResourceAsStream(resourcePath)) {
            if (in == null) {
                throw new IllegalArgumentException("Handmade world resource not found: " + resourcePath);
            }

            try (var reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                var lines = new ArrayList<String>();
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.endsWith("\r")) {
                        line = line.substring(0, line.length() - 1);
                    }
                    lines.add(line);
                }
                return lines;
            }
        } catch (Exception ex) {
            throw new IllegalArgumentException("Failed to load handmade world: " + resourcePath, ex);
        }
    }

    private static int[] firstOpenCell(double[][] terrain, int width, int height) {
        for (int y = 1; y < height - 1; y++) {
            for (int x = 1; x < width - 1; x++) {
                if (terrain[y][x] < RpgFields.WALL) {
                    return new int[]{x, y};
                }
            }
        }

        return new int[]{Math.max(1, width / 2), Math.max(1, height / 2)};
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
}
