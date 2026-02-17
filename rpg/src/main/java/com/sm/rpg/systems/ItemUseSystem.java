package com.sm.rpg.systems;

import java.util.List;

import com.sime.commands.CommandBuffer;
import com.sime.components.Component;
import com.sime.systems.SimSystem;
import com.sime.world.World;
import com.sm.rpg.components.Health;
import com.sm.rpg.components.Intent;
import com.sm.rpg.components.Inventory;
import com.sm.rpg.components.PlayerTag;
import com.sm.rpg.content.ItemType;
import com.sm.rpg.loop.GameLog;

public final class ItemUseSystem extends SimSystem {

    private static final int POTION_HEAL = 40;
    private final GameLog log;

    public ItemUseSystem(GameLog log) {
        this.log = log;
    }

    @Override
    public void apply(World w, CommandBuffer queue, double dt) {
        var registry = w.getComponentRegistry();
        for (var id : registry.entitiesWith(requiredComponents())) {
            var intent = registry.get(id, Intent.class);
            if (!intent.usePotionFlag()) {
                continue;
            }

            var inventory = registry.get(id, Inventory.class);
            if (!inventory.removeItem(ItemType.POTION, 1)) {
                log.add("You reach for a potion, but your inventory is empty.");
                continue;
            }

            var health = registry.get(id, Health.class);
            int before = health.current();
            health.heal(POTION_HEAL);
            int healed = health.current() - before;
            log.add("You drink a potion and recover " + healed + " HP.");
        }
    }

    @Override
    protected List<Class<? extends Component>> requiredComponents() {
        return List.of(PlayerTag.class, Intent.class, Inventory.class, Health.class);
    }
}

