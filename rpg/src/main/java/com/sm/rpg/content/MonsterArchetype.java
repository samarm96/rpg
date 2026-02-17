package com.sm.rpg.content;

import java.util.Map;

public enum MonsterArchetype {
    GOBLIN(
        "goblin",
        "Goblin",
        'g',
        55,
        10,
        1,
        2,
        24,
        1,
        4,
        Map.of(ItemType.HERB, 0.20)),
    WOLF(
        "wolf",
        "Dire Wolf",
        'w',
        48,
        12,
        1,
        1,
        20,
        1,
        3,
        Map.of(ItemType.FANG, 0.35)),
    SKELETON(
        "skeleton",
        "Skeleton",
        's',
        62,
        12,
        1,
        2,
        30,
        1,
        5,
        Map.of(ItemType.BONE, 0.42)),
    OGRE(
        "ogre",
        "Ogre",
        'O',
        95,
        17,
        1,
        3,
        48,
        3,
        8,
        Map.of(ItemType.POTION, 0.20));

    private final String id;
    private final String displayName;
    private final char glyph;
    private final int maxHp;
    private final int damage;
    private final int range;
    private final int cooldownTicks;
    private final int xpReward;
    private final int goldMin;
    private final int goldMax;
    private final Map<ItemType, Double> drops;

    MonsterArchetype(
        String id,
        String displayName,
        char glyph,
        int maxHp,
        int damage,
        int range,
        int cooldownTicks,
        int xpReward,
        int goldMin,
        int goldMax,
        Map<ItemType, Double> drops) {

        this.id = id;
        this.displayName = displayName;
        this.glyph = glyph;
        this.maxHp = maxHp;
        this.damage = damage;
        this.range = range;
        this.cooldownTicks = cooldownTicks;
        this.xpReward = xpReward;
        this.goldMin = goldMin;
        this.goldMax = goldMax;
        this.drops = Map.copyOf(drops);
    }

    public String id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public char glyph() {
        return glyph;
    }

    public int maxHp() {
        return maxHp;
    }

    public int damage() {
        return damage;
    }

    public int range() {
        return range;
    }

    public int cooldownTicks() {
        return cooldownTicks;
    }

    public int xpReward() {
        return xpReward;
    }

    public int goldMin() {
        return goldMin;
    }

    public int goldMax() {
        return goldMax;
    }

    public Map<ItemType, Double> drops() {
        return drops;
    }
}

