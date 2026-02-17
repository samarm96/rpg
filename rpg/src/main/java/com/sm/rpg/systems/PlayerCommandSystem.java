package com.sm.rpg.systems;

import java.util.List;

import com.sime.commands.CommandBuffer;
import com.sime.components.Component;
import com.sime.systems.SimSystem;
import com.sime.world.World;
import com.sm.rpg.components.Intent;
import com.sm.rpg.components.PlayerTag;
import com.sm.rpg.loop.TurnCommand;
import com.sm.rpg.loop.TurnInputBuffer;

public final class PlayerCommandSystem extends SimSystem {

    private final TurnInputBuffer input;

    public PlayerCommandSystem(TurnInputBuffer input) {
        this.input = input;
    }

    @Override
    public void apply(World w, CommandBuffer queue, double dt) {
        var command = input.consume();
        var registry = w.getComponentRegistry();

        for (var id : registry.entitiesWith(requiredComponents())) {
            var intent = registry.get(id, Intent.class);
            applyCommand(intent, command);
        }
    }

    @Override
    protected List<Class<? extends Component>> requiredComponents() {
        return List.of(PlayerTag.class, Intent.class);
    }

    private static void applyCommand(Intent intent, TurnCommand command) {
        switch (command) {
            case NORTH -> intent.move(0, -1);
            case SOUTH -> intent.move(0, 1);
            case WEST -> intent.move(-1, 0);
            case EAST -> intent.move(1, 0);
            case ATTACK -> intent.attack();
            case USE_POTION -> intent.usePotion();
            case WAIT -> intent.waitTurn();
        }
    }
}
