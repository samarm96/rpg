package com.sm.rpg.components;

import com.sime.components.Component;

public final class Health implements Component {

    private int max;
    private int current;

    public Health(int max) {
        this(max, max);
    }

    public Health(int max, int current) {
        this.max = Math.max(1, max);
        this.current = Math.max(0, Math.min(current, this.max));
    }

    public int max() {
        return max;
    }

    public int current() {
        return current;
    }

    public void damage(int amount) {
        current = Math.max(0, current - Math.max(0, amount));
    }

    public void heal(int amount) {
        current = Math.min(max, current + Math.max(0, amount));
    }

    public void increaseMax(int amount, boolean refill) {
        int gained = Math.max(0, amount);
        if (gained <= 0) {
            return;
        }

        max += gained;
        if (refill) {
            current = max;
        } else {
            current = Math.min(max, current + gained);
        }
    }

    public boolean isDead() {
        return current <= 0;
    }
}
