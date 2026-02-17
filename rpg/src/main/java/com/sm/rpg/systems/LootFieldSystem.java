package com.sm.rpg.systems;

import java.util.List;
import java.util.Random;

import com.sime.commands.CommandBuffer;
import com.sime.components.Component;
import com.sime.spatial.ScalarField2D;
import com.sime.systems.SimSystem;
import com.sime.world.World;
import com.sm.rpg.components.Inventory;
import com.sm.rpg.components.PlayerTag;
import com.sm.rpg.components.Position;
import com.sm.rpg.content.ItemType;
import com.sm.rpg.loop.GameLog;
import com.sm.rpg.world.GridWorld;
import com.sm.rpg.world.RpgFields;

public final class LootFieldSystem extends SimSystem {

    private final Random rng;
    private final GameLog log;

    public LootFieldSystem(Random rng, GameLog log) {
        this.rng = rng;
        this.log = log;
    }

    @Override
    public void apply(World w, CommandBuffer queue, double dt) {
        ScalarField2D loot = w.getFieldStore().scalar2D(RpgFields.LOOT);
        loot.copyReadToWrite();

        var registry = w.getComponentRegistry();
        for (var id : registry.entitiesWith(requiredComponents())) {
            var p = registry.get(id, Position.class);
            int amount = (int) Math.floor(loot.get(p.x(), p.y()));
            if (amount > 0) {
                var inventory = registry.get(id, Inventory.class);
                inventory.addGold(amount);
                loot.set(p.x(), p.y(), 0.0);
                log.add("You collect " + amount + " gold.");

                if (rng.nextDouble() < 0.24) {
                    inventory.addItem(ItemType.HERB, 1);
                    log.add("You found a Herb.");
                }

                if (amount >= 4 && rng.nextDouble() < 0.08) {
                    inventory.addItem(ItemType.POTION, 1);
                    log.add("You found a Potion.");
                }
            }
        }

        // Keep the world persistent by slowly respawning small loot piles.
        if (rng.nextDouble() < 0.30) {
            var cell = GridWorld.randomOpenUnoccupiedCell(w, rng, 100);
            if (cell != null && loot.get(cell[0], cell[1]) < 1.0) {
                loot.set(cell[0], cell[1], 1.0);
            }
        }

        loot.swap();
    }

    @Override
    protected List<Class<? extends Component>> requiredComponents() {
        return List.of(PlayerTag.class, Position.class, Inventory.class);
    }
}
