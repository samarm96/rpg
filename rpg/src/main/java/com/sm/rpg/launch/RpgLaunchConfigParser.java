package com.sm.rpg.launch;

import com.sm.rpg.model.RpgModel;
import com.sm.rpg.worldgen.HandmadeWorldGenerator;
import com.sm.rpg.worldgen.ProceduralWorldGenerator;
import com.sm.rpg.worldgen.WorldGenerator;

public final class RpgLaunchConfigParser {

    private RpgLaunchConfigParser() {
    }

    public static RpgLaunchConfig parse(String[] args) {
        var defaults = RpgModel.defaults();

        String worldType = "procedural";
        String mapResource = "worlds/handmade-town-dungeon.txt";

        Integer width = null;
        Integer height = null;

        int enemyCount = defaults.enemyCount();
        int obstacleCount = defaults.obstacleCount();
        int lootPiles = defaults.initialLootPiles();
        long seed = defaults.seed();

        int towns = 2;
        int dungeons = 3;

        boolean help = false;

        if (args != null) {
            for (int i = 0; i < args.length; i++) {
                String arg = args[i];
                switch (arg) {
                    case "--help", "-h" -> help = true;
                    case "--world" -> worldType = requireValue(args, ++i, arg).toLowerCase();
                    case "--map" -> mapResource = requireValue(args, ++i, arg);
                    case "--size" -> {
                        String value = requireValue(args, ++i, arg);
                        var parts = value.toLowerCase().split("x", 2);
                        if (parts.length != 2) {
                            throw new IllegalArgumentException("Invalid --size value: " + value + ". Use WIDTHxHEIGHT.");
                        }
                        width = parseInt(parts[0], "--size width");
                        height = parseInt(parts[1], "--size height");
                    }
                    case "--width" -> width = parseInt(requireValue(args, ++i, arg), arg);
                    case "--height" -> height = parseInt(requireValue(args, ++i, arg), arg);
                    case "--enemies" -> enemyCount = parseInt(requireValue(args, ++i, arg), arg);
                    case "--obstacles" -> obstacleCount = parseInt(requireValue(args, ++i, arg), arg);
                    case "--loot" -> lootPiles = parseInt(requireValue(args, ++i, arg), arg);
                    case "--seed" -> seed = parseLong(requireValue(args, ++i, arg), arg);
                    case "--towns" -> towns = parseInt(requireValue(args, ++i, arg), arg);
                    case "--dungeons" -> dungeons = parseInt(requireValue(args, ++i, arg), arg);
                    case "--preset" -> {
                        String preset = requireValue(args, ++i, arg).toLowerCase();
                        var values = preset(preset);
                        width = values.width;
                        height = values.height;
                        enemyCount = values.enemies;
                        obstacleCount = values.obstacles;
                        lootPiles = values.loot;
                        towns = values.towns;
                        dungeons = values.dungeons;
                    }
                    default -> throw new IllegalArgumentException("Unknown option: " + arg);
                }
            }
        }

        if (help) {
            return new RpgLaunchConfig(defaults, new ProceduralWorldGenerator(towns, dungeons), "help", true);
        }

        if ("handmade".equals(worldType)) {
            if (width == null || height == null) {
                var dims = HandmadeWorldGenerator.dimensions(mapResource);
                width = dims[0];
                height = dims[1];
            }
        }

        int finalWidth = width == null ? defaults.width() : width;
        int finalHeight = height == null ? defaults.height() : height;

        if (finalWidth < 8 || finalHeight < 8) {
            throw new IllegalArgumentException("World size must be at least 8x8.");
        }

        var model = new RpgModel(
            finalWidth,
            finalHeight,
            Math.max(0, enemyCount),
            Math.max(0, obstacleCount),
            Math.max(0, lootPiles),
            seed);

        WorldGenerator generator;
        String summary;

        if ("handmade".equals(worldType)) {
            generator = new HandmadeWorldGenerator(mapResource);
            summary = "World: handmade ('" + mapResource + "') " + finalWidth + "x" + finalHeight;
        } else if ("procedural".equals(worldType)) {
            generator = new ProceduralWorldGenerator(Math.max(1, towns), Math.max(1, dungeons));
            summary = "World: procedural " + finalWidth + "x" + finalHeight
                + ", enemies=" + model.enemyCount()
                + ", towns=" + Math.max(1, towns)
                + ", dungeons=" + Math.max(1, dungeons)
                + ", seed=" + seed;
        } else {
            throw new IllegalArgumentException("Unsupported --world value: " + worldType + ". Use procedural or handmade.");
        }

        return new RpgLaunchConfig(model, generator, summary, false);
    }

    public static String helpText() {
        return String.join("\n",
            "RPG launch options:",
            "  --world procedural|handmade   (default: procedural)",
            "  --map <classpath-resource>    (for handmade worlds)",
            "  --size <width>x<height>",
            "  --width <n> --height <n>",
            "  --enemies <n>",
            "  --obstacles <n>",
            "  --loot <n>",
            "  --towns <n> --dungeons <n>    (procedural only)",
            "  --seed <n>",
            "  --preset large|huge", 
            "  --help", 
            "", 
            "Examples:",
            "  Procedural large world:",
            "    --world procedural --preset huge --seed 42",
            "  Handmade world from resource:",
            "    --world handmade --map worlds/handmade-town-dungeon.txt");
    }

    private static String requireValue(String[] args, int i, String optionName) {
        if (i >= args.length) {
            throw new IllegalArgumentException("Missing value for " + optionName);
        }
        return args[i];
    }

    private static int parseInt(String value, String optionName) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Invalid integer for " + optionName + ": " + value);
        }
    }

    private static long parseLong(String value, String optionName) {
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Invalid long for " + optionName + ": " + value);
        }
    }

    private static Preset preset(String name) {
        return switch (name) {
            case "large" -> new Preset(120, 72, 120, 1500, 600, 4, 8);
            case "huge" -> new Preset(240, 140, 340, 5200, 1800, 8, 14);
            default -> throw new IllegalArgumentException("Unknown preset: " + name + ". Use large or huge.");
        };
    }

    private record Preset(int width, int height, int enemies, int obstacles, int loot, int towns, int dungeons) {
    }
}
