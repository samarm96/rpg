package com.sm.rpg.systems;

import java.util.List;

import com.sime.commands.CommandBuffer;
import com.sime.components.Component;
import com.sime.systems.SimSystem;
import com.sime.world.World;
import com.sm.rpg.components.CombatStats;
import com.sm.rpg.components.Health;
import com.sm.rpg.components.LevelProgress;
import com.sm.rpg.components.PlayerTag;
import com.sm.rpg.loop.GameLog;
import com.sm.rpg.rules.LevelingRules;

public final class LevelUpSystem extends SimSystem {

    private final GameLog log;

    public LevelUpSystem(GameLog log) {
        this.log = log;
    }

    @Override
    public void apply(World w, CommandBuffer queue, double dt) {
        var registry = w.getComponentRegistry();
        for (var id : registry.entitiesWith(requiredComponents())) {
            var progression = registry.get(id, LevelProgress.class);
            var health = registry.get(id, Health.class);
            var stats = registry.get(id, CombatStats.class);

            while (progression.xp() >= LevelingRules.xpForNextLevel(progression.level())) {
                int currentLevel = progression.level();
                progression.spendXp(LevelingRules.xpForNextLevel(currentLevel));
                progression.levelUp();

                int nextLevel = progression.level();
                int hpGain = LevelingRules.bonusMaxHealth(nextLevel);
                int damageGain = LevelingRules.bonusDamage(nextLevel);
                int nextCooldown = stats.cooldownTicks();

                if (nextLevel % 4 == 0 && nextCooldown > 1) {
                    nextCooldown--;
                }

                health.increaseMax(hpGain, true);
                stats = new CombatStats(
                    stats.damage() + damageGain,
                    stats.range(),
                    nextCooldown);
                registry.put(id, stats);

                log.add("Level up! You reached level " + nextLevel + ".");
            }
        }
    }

    @Override
    protected List<Class<? extends Component>> requiredComponents() {
        return List.of(PlayerTag.class, LevelProgress.class, Health.class, CombatStats.class);
    }
}

