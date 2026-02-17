package com.sm.rpg.rules;

public final class LevelingRules {

    private LevelingRules() {
    }

    public static int xpForNextLevel(int level) {
        int safeLevel = Math.max(1, level);
        return 35 + (safeLevel - 1) * 25;
    }

    public static int bonusMaxHealth(int levelAfterGain) {
        return 8 + Math.max(0, levelAfterGain - 1) / 2;
    }

    public static int bonusDamage(int levelAfterGain) {
        return levelAfterGain % 2 == 0 ? 1 : 0;
    }
}

