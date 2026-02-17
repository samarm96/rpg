package com.sm.rpg.loop;

import com.sime.world.World;
import com.sm.rpg.components.AttackCooldown;
import com.sm.rpg.components.EnemyTag;
import com.sm.rpg.components.FriendlyNpcTag;
import com.sm.rpg.components.Health;
import com.sm.rpg.components.Inventory;
import com.sm.rpg.components.LevelProgress;
import com.sm.rpg.components.MonsterProfile;
import com.sm.rpg.components.NpcProfile;
import com.sm.rpg.components.PlayerTag;
import com.sm.rpg.components.Position;
import com.sm.rpg.content.ItemType;
import com.sm.rpg.model.RpgModel;
import com.sm.rpg.world.RpgFields;

public final class ConsoleRenderer {

    public void render(World world, long tick, GameLog log) {
        var model = (RpgModel) world.getSimulationModel();
        var terrain = world.getFieldStore().scalar2D(RpgFields.TERRAIN);
        var loot = world.getFieldStore().scalar2D(RpgFields.LOOT);
        var danger = world.getFieldStore().scalar2D(RpgFields.DANGER);
        var landmarks = world.getFieldStore().hasScalar2D(RpgFields.LANDMARKS)
            ? world.getFieldStore().scalar2D(RpgFields.LANDMARKS)
            : null;
        var registry = world.getComponentRegistry();

        char[][] grid = new char[model.height()][model.width()];

        for (int y = 0; y < model.height(); y++) {
            for (int x = 0; x < model.width(); x++) {
                if (terrain.get(x, y) >= 0.5) {
                    grid[y][x] = '#';
                    continue;
                }

                if (landmarks != null && landmarks.get(x, y) == RpgFields.LANDMARK_TOWN) {
                    grid[y][x] = 'T';
                    continue;
                }

                if (landmarks != null && landmarks.get(x, y) == RpgFields.LANDMARK_DUNGEON) {
                    grid[y][x] = 'D';
                    continue;
                }

                if (loot.get(x, y) >= 1.0) {
                    grid[y][x] = '$';
                    continue;
                }

                double d = danger.get(x, y);
                if (d > 8.0) {
                    grid[y][x] = '!';
                } else if (d > 4.0) {
                    grid[y][x] = ';';
                } else if (d > 1.5) {
                    grid[y][x] = ',';
                } else {
                    grid[y][x] = '.';
                }
            }
        }

        int playerId = -1;
        int enemyCount = 0;
        int npcCount = 0;

        for (var id : world.getEntityManager().activeEntities()) {
            var position = registry.get(id, Position.class);
            if (position == null) {
                continue;
            }

            if (registry.has(id, MonsterProfile.class)) {
                var monster = registry.get(id, MonsterProfile.class).archetype();
                grid[position.y()][position.x()] = monster.glyph();
                enemyCount++;
            }

            if (registry.has(id, FriendlyNpcTag.class) && registry.has(id, NpcProfile.class)) {
                var npc = registry.get(id, NpcProfile.class).archetype();
                grid[position.y()][position.x()] = npc.glyph();
                npcCount++;
            }

            if (registry.has(id, PlayerTag.class)) {
                playerId = id;
                grid[position.y()][position.x()] = '@';
            }
        }

        StringBuilder out = new StringBuilder();
        out.append("\033[H\033[2J");
        out.append("TICK ").append(tick).append("\n");

        for (char[] row : grid) {
            out.append(row).append('\n');
        }

        if (playerId >= 0) {
            var hp = registry.get(playerId, Health.class);
            var inventory = registry.get(playerId, Inventory.class);
            var p = registry.get(playerId, Position.class);
            var cooldown = registry.get(playerId, AttackCooldown.class);
            var level = registry.get(playerId, LevelProgress.class);
            int potions = inventory.itemCount(ItemType.POTION);

            out.append("\nPLAYER  HP ")
                .append(hp.current()).append('/').append(hp.max())
                .append("  LVL ").append(level.level())
                .append(" XP ").append(level.xp())
                .append("  GOLD ").append(inventory.gold())
                .append("  POT ").append(potions)
                .append("  POS (").append(p.x()).append(',').append(p.y()).append(')')
                .append("  ATK CD ").append(cooldown.remainingTicks())
                .append('\n');
            out.append("ITEMS   ").append(formatItems(inventory)).append('\n');
        }

        out.append("ENEMIES ").append(enemyCount).append("  FRIENDLIES ").append(npcCount).append('\n');
        out.append("Legend: @ player, g/w/s/O monsters, n/m/h NPCs, # wall, T town, D dungeon, $ loot, ! high danger\n");

        var recent = log.recent();
        if (!recent.isEmpty()) {
            out.append("\nRecent:\n");
            for (String entry : recent) {
                out.append("- ").append(entry).append('\n');
            }
        }

        System.out.print(out);
        System.out.flush();
    }

    private static String formatItems(Inventory inventory) {
        var items = inventory.items();
        if (items.isEmpty()) {
            return "(none)";
        }

        var out = new StringBuilder();
        for (var type : ItemType.values()) {
            int count = items.getOrDefault(type, 0);
            if (count <= 0) {
                continue;
            }

            if (!out.isEmpty()) {
                out.append(", ");
            }
            out.append(type.label()).append(" x").append(count);
        }
        return out.isEmpty() ? "(none)" : out.toString();
    }
}
