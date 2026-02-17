package com.sm.rpg.model;

import com.sime.model.SimulationModel;

public final class RpgModel implements SimulationModel {

    private final int width;
    private final int height;
    private final int enemyCount;
    private final int obstacleCount;
    private final int initialLootPiles;
    private final long seed;

    public RpgModel(int width, int height, int enemyCount, int obstacleCount, int initialLootPiles, long seed) {
        this.width = width;
        this.height = height;
        this.enemyCount = enemyCount;
        this.obstacleCount = obstacleCount;
        this.initialLootPiles = initialLootPiles;
        this.seed = seed;
    }

    public static RpgModel defaults() {
        return new RpgModel(36, 18, 12, 55, 24, 17L);
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public int enemyCount() {
        return enemyCount;
    }

    public int obstacleCount() {
        return obstacleCount;
    }

    public int initialLootPiles() {
        return initialLootPiles;
    }

    public long seed() {
        return seed;
    }
}
