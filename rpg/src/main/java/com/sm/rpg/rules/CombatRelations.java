package com.sm.rpg.rules;

import com.sm.rpg.components.Faction;

public final class CombatRelations {

    private CombatRelations() {
    }

    public static boolean hostile(Faction source, Faction target) {
        if (source == null || target == null) {
            return false;
        }

        return (source == Faction.PLAYER && target == Faction.ENEMY)
            || (source == Faction.ENEMY && target == Faction.PLAYER);
    }
}

