package com.sm.rpg.systems;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.sime.commands.CommandBuffer;
import com.sime.components.Component;
import com.sime.systems.SimSystem;
import com.sime.world.World;
import com.sm.rpg.components.Intent;
import com.sm.rpg.components.PlayerTag;
import com.sm.rpg.components.Position;
import com.sm.rpg.loop.GameLog;
import com.sm.rpg.world.GridWorld;

public final class MovementSystem extends SimSystem {

    private final GameLog log;

    public MovementSystem(GameLog log) {
        this.log = log;
    }

    @Override
    public void apply(World w, CommandBuffer queue, double dt) {
        var registry = w.getComponentRegistry();
        var ids = registry.entitiesWith(requiredComponents());

        Set<Long> occupied = new HashSet<>();
        for (var id : ids) {
            var pos = registry.get(id, Position.class);
            occupied.add(GridWorld.pack(pos.x(), pos.y()));
        }

        var sortedIds = w.getEntityManager().activeEntities().stream().sorted().toList();
        for (var id : sortedIds) {
            if (!registry.has(id, Position.class) || !registry.has(id, Intent.class)) {
                continue;
            }

            var intent = registry.get(id, Intent.class);
            var position = registry.get(id, Position.class);

            if (intent.attackFlag()) {
                continue;
            }

            int targetX = position.x() + intent.dx();
            int targetY = position.y() + intent.dy();

            if (intent.dx() == 0 && intent.dy() == 0) {
                continue;
            }

            if (!GridWorld.isWalkable(w, targetX, targetY)) {
                if (registry.has(id, PlayerTag.class)) {
                    log.add("You bump into a wall.");
                }
                continue;
            }

            long source = GridWorld.pack(position.x(), position.y());
            long destination = GridWorld.pack(targetX, targetY);
            if (occupied.contains(destination)) {
                if (registry.has(id, PlayerTag.class)) {
                    log.add("That tile is occupied.");
                }
                continue;
            }

            occupied.remove(source);
            occupied.add(destination);
            position.set(targetX, targetY);
        }
    }

    @Override
    protected List<Class<? extends Component>> requiredComponents() {
        return List.of(Position.class, Intent.class);
    }
}
