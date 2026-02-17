package com.sm.rpg.systems;

import java.util.List;

import com.sime.commands.CommandBuffer;
import com.sime.commands.DeleteEntityCommand;
import com.sime.components.Component;
import com.sime.systems.SimSystem;
import com.sime.world.World;
import com.sm.rpg.components.EnemyTag;
import com.sm.rpg.components.FriendlyNpcTag;
import com.sm.rpg.components.Health;
import com.sm.rpg.components.MonsterProfile;
import com.sm.rpg.components.PlayerTag;
import com.sm.rpg.loop.GameLog;

public final class CleanupSystem extends SimSystem {

    private final GameLog log;

    public CleanupSystem(GameLog log) {
        this.log = log;
    }

    @Override
    public void apply(World w, CommandBuffer queue, double dt) {
        var registry = w.getComponentRegistry();
        for (var id : w.getEntityManager().activeEntities()) {
            if (!registry.has(id, Health.class)) {
                continue;
            }

            var health = registry.get(id, Health.class);
            if (!health.isDead()) {
                continue;
            }

            if (registry.has(id, PlayerTag.class)) {
                log.add("You have fallen.");
            } else if (registry.has(id, FriendlyNpcTag.class)) {
                log.add("A friendly NPC has fallen.");
            } else if (registry.has(id, MonsterProfile.class)) {
                var name = registry.get(id, MonsterProfile.class).archetype().displayName();
                log.add(name + " #" + id + " is defeated.");
            } else if (registry.has(id, EnemyTag.class)) {
                log.add("Enemy #" + id + " is defeated.");
            }

            queue.add(new DeleteEntityCommand(id));
        }
    }

    @Override
    protected List<Class<? extends Component>> requiredComponents() {
        return List.of(Health.class);
    }
}
