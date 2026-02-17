package com.sm.rpg.components;

import com.sime.components.Component;
import com.sm.rpg.content.NpcArchetype;

public final class NpcProfile implements Component {

    private final NpcArchetype archetype;
    private int greetingCooldownTicks;

    public NpcProfile(NpcArchetype archetype) {
        this.archetype = archetype;
    }

    public NpcArchetype archetype() {
        return archetype;
    }

    public void tick() {
        greetingCooldownTicks = Math.max(0, greetingCooldownTicks - 1);
    }

    public boolean canGreet() {
        return greetingCooldownTicks <= 0;
    }

    public void resetGreetingCooldown(int ticks) {
        greetingCooldownTicks = Math.max(0, ticks);
    }
}

