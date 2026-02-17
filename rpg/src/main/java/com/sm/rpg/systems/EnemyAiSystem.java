package com.sm.rpg.systems;

import java.util.List;

import com.sime.commands.CommandBuffer;
import com.sime.components.Component;
import com.sime.systems.SimSystem;
import com.sime.world.World;
import com.sm.rpg.components.CombatStats;
import com.sm.rpg.components.EnemyTag;
import com.sm.rpg.components.Intent;
import com.sm.rpg.components.PlayerTag;
import com.sm.rpg.components.Position;

public final class EnemyAiSystem extends SimSystem {

    @Override
    public void apply(World w, CommandBuffer queue, double dt) {
        var registry = w.getComponentRegistry();

        var playerPosition = findPlayerPosition(w);
        if (playerPosition == null) {
            return;
        }

        for (var id : registry.entitiesWith(requiredComponents())) {
            var enemyPosition = registry.get(id, Position.class);
            var intent = registry.get(id, Intent.class);
            var stats = registry.get(id, CombatStats.class);

            int dx = playerPosition.x() - enemyPosition.x();
            int dy = playerPosition.y() - enemyPosition.y();

            if (Math.abs(dx) + Math.abs(dy) <= stats.range()) {
                intent.attack();
                continue;
            }

            int stepX = Integer.compare(playerPosition.x(), enemyPosition.x());
            int stepY = Integer.compare(playerPosition.y(), enemyPosition.y());

            // Prefer single-axis movement to keep motion readable in text mode.
            if (Math.abs(dx) >= Math.abs(dy)) {
                intent.move(stepX, 0);
            } else {
                intent.move(0, stepY);
            }
        }
    }

    @Override
    protected List<Class<? extends Component>> requiredComponents() {
        return List.of(EnemyTag.class, Position.class, Intent.class, CombatStats.class);
    }

    private Position findPlayerPosition(World world) {
        var registry = world.getComponentRegistry();
        for (var id : registry.entitiesWith(List.of(PlayerTag.class, Position.class))) {
            return registry.get(id, Position.class);
        }

        return null;
    }
}
