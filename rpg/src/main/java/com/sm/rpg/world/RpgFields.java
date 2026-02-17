package com.sm.rpg.world;

public final class RpgFields {

    private RpgFields() {
    }

    public static final String TERRAIN = "terrain";
    public static final String LOOT = "loot";
    public static final String DANGER = "danger";
    public static final String LANDMARKS = "landmarks";

    public static final double WALL = 1.0;
    public static final double OPEN = 0.0;

    public static final double LANDMARK_NONE = 0.0;
    public static final double LANDMARK_TOWN = 1.0;
    public static final double LANDMARK_DUNGEON = 2.0;
}
