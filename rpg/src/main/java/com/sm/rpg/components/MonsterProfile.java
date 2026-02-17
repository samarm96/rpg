package com.sm.rpg.components;

import com.sime.components.Component;
import com.sm.rpg.content.MonsterArchetype;

public final class MonsterProfile implements Component {

    private final MonsterArchetype archetype;

    public MonsterProfile(MonsterArchetype archetype) {
        this.archetype = archetype;
    }

    public MonsterArchetype archetype() {
        return archetype;
    }
}

