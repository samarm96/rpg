package com.sm.rpg.systems;

import java.util.List;
import java.util.Random;

import com.sime.commands.CommandBuffer;
import com.sime.components.Component;
import com.sime.systems.SimSystem;
import com.sime.world.World;
import com.sm.rpg.components.FriendlyNpcTag;
import com.sm.rpg.components.HomePosition;
import com.sm.rpg.components.Intent;
import com.sm.rpg.components.NpcProfile;
import com.sm.rpg.components.PlayerTag;
import com.sm.rpg.components.Position;
import com.sm.rpg.loop.GameLog;
import com.sm.rpg.world.GridWorld;

public final class FriendlyNpcSystem extends SimSystem {

    private final Random rng;
    private final GameLog log;

    public FriendlyNpcSystem(Random rng, GameLog log) {
        this.rng = rng;
        this.log = log;
    }

    @Override
    public void apply(World w, CommandBuffer queue, double dt) {
        var registry = w.getComponentRegistry();
        var player = playerPosition(w);

        for (var id : registry.entitiesWith(requiredComponents())) {
            var position = registry.get(id, Position.class);
            var home = registry.get(id, HomePosition.class);
            var profile = registry.get(id, NpcProfile.class);
            var intent = registry.get(id, Intent.class);

            profile.tick();
            intent.waitTurn();

            if (player != null && adjacent(position, player) && profile.canGreet()) {
                log.add(profile.archetype().displayName() + ": " + profile.archetype().greeting());
                profile.resetGreetingCooldown(15);
            }

            if (rng.nextDouble() > 0.22) {
                continue;
            }

            int[][] dirs = shuffledDirs(rng);
            for (var d : dirs) {
                int nx = position.x() + d[0];
                int ny = position.y() + d[1];
                int dist = Math.abs(nx - home.x()) + Math.abs(ny - home.y());
                if (dist > home.roamRadius()) {
                    continue;
                }
                if (!GridWorld.isWalkable(w, nx, ny)) {
                    continue;
                }
                if (GridWorld.isOccupied(w, nx, ny, id)) {
                    continue;
                }

                intent.move(d[0], d[1]);
                break;
            }
        }
    }

    @Override
    protected List<Class<? extends Component>> requiredComponents() {
        return List.of(FriendlyNpcTag.class, Position.class, HomePosition.class, NpcProfile.class, Intent.class);
    }

    private static Position playerPosition(World w) {
        var registry = w.getComponentRegistry();
        for (var id : registry.entitiesWith(List.of(PlayerTag.class, Position.class))) {
            return registry.get(id, Position.class);
        }
        return null;
    }

    private static boolean adjacent(Position a, Position b) {
        return Math.abs(a.x() - b.x()) + Math.abs(a.y() - b.y()) <= 1;
    }

    private static int[][] shuffledDirs(Random rng) {
        int[][] dirs = new int[][]{
            {1, 0}, {-1, 0}, {0, 1}, {0, -1}
        };

        for (int i = dirs.length - 1; i > 0; i--) {
            int j = rng.nextInt(i + 1);
            int[] tmp = dirs[i];
            dirs[i] = dirs[j];
            dirs[j] = tmp;
        }

        return dirs;
    }
}

