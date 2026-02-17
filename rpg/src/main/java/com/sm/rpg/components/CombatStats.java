package com.sm.rpg.components;

import com.sime.components.Component;

public record CombatStats(int damage, int range, int cooldownTicks) implements Component {

    public CombatStats {
        if (damage < 0 || range < 0 || cooldownTicks < 0) {
            throw new IllegalArgumentException("Combat stats values must be non-negative");
        }
    }
}
