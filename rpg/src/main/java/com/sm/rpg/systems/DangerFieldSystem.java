package com.sm.rpg.systems;

import java.util.List;

import com.sime.commands.CommandBuffer;
import com.sime.components.Component;
import com.sime.spatial.ScalarField2D;
import com.sime.systems.SimSystem;
import com.sime.world.World;
import com.sm.rpg.components.EnemyTag;
import com.sm.rpg.components.Position;
import com.sm.rpg.world.RpgFields;

public final class DangerFieldSystem extends SimSystem {

    private static final double DANGER_DECAY = 0.88;
    private static final double ENEMY_DANGER_DEPOSIT = 2.2;

    @Override
    public void apply(World w, CommandBuffer queue, double dt) {
        ScalarField2D danger = w.getFieldStore().scalar2D(RpgFields.DANGER);
        danger.copyReadToWrite();

        for (int y = 0; y < danger.rows(); y++) {
            for (int x = 0; x < danger.columns(); x++) {
                danger.set(x, y, danger.get(x, y) * DANGER_DECAY);
            }
        }

        var registry = w.getComponentRegistry();
        for (var enemyId : registry.entitiesWith(requiredComponents())) {
            var p = registry.get(enemyId, Position.class);
            danger.add(p.x(), p.y(), ENEMY_DANGER_DEPOSIT);
        }

        danger.swap();
    }

    @Override
    protected List<Class<? extends Component>> requiredComponents() {
        return List.of(EnemyTag.class, Position.class);
    }
}
