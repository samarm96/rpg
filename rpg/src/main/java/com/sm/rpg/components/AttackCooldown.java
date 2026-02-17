package com.sm.rpg.components;

import com.sime.components.Component;

public final class AttackCooldown implements Component {

    private int remainingTicks;

    public AttackCooldown(int remainingTicks) {
        this.remainingTicks = Math.max(0, remainingTicks);
    }

    public int remainingTicks() {
        return remainingTicks;
    }

    public boolean ready() {
        return remainingTicks <= 0;
    }

    public void tick() {
        remainingTicks = Math.max(0, remainingTicks - 1);
    }

    public void reset(int cooldownTicks) {
        remainingTicks = Math.max(0, cooldownTicks);
    }
}
