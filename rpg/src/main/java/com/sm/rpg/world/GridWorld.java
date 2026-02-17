package com.sm.rpg.world;

import java.util.Random;

import com.sime.components.ComponentRegistry;
import com.sime.world.World;
import com.sm.rpg.components.Position;
import com.sm.rpg.model.RpgModel;

public final class GridWorld {

    private GridWorld() {
    }

    public static boolean inBounds(World world, int x, int y) {
        var model = (RpgModel) world.getSimulationModel();
        return x >= 0 && y >= 0 && x < model.width() && y < model.height();
    }

    public static boolean isWalkable(World world, int x, int y) {
        if (!inBounds(world, x, y)) {
            return false;
        }

        var terrain = world.getFieldStore().scalar2D(RpgFields.TERRAIN);
        return terrain.get(x, y) < 0.5;
    }

    public static boolean isOccupied(World world, int x, int y, int ignoreId) {
        ComponentRegistry registry = world.getComponentRegistry();

        for (var id : world.getEntityManager().activeEntities()) {
            if (id == ignoreId) {
                continue;
            }

            var position = registry.get(id, Position.class);
            if (position == null) {
                continue;
            }

            if (position.x() == x && position.y() == y) {
                return true;
            }
        }

        return false;
    }

    public static int[] randomOpenUnoccupiedCell(World world, Random rng, int maxAttempts) {
        var model = (RpgModel) world.getSimulationModel();
        for (int i = 0; i < maxAttempts; i++) {
            int x = 1 + rng.nextInt(model.width() - 2);
            int y = 1 + rng.nextInt(model.height() - 2);

            if (!isWalkable(world, x, y)) {
                continue;
            }
            if (isOccupied(world, x, y, -1)) {
                continue;
            }

            return new int[]{x, y};
        }

        return null;
    }

    public static long pack(int x, int y) {
        return (((long) x) << 32) | (y & 0xffffffffL);
    }
}
