package com.sm.rpg.components;

import com.sime.components.Component;

public final class LevelProgress implements Component {

    private int level;
    private int xp;

    public LevelProgress() {
        this(1, 0);
    }

    public LevelProgress(int level, int xp) {
        this.level = Math.max(1, level);
        this.xp = Math.max(0, xp);
    }

    public int level() {
        return level;
    }

    public int xp() {
        return xp;
    }

    public void addXp(int amount) {
        xp = Math.max(0, xp + Math.max(0, amount));
    }

    public void spendXp(int amount) {
        xp = Math.max(0, xp - Math.max(0, amount));
    }

    public void levelUp() {
        level++;
    }
}

