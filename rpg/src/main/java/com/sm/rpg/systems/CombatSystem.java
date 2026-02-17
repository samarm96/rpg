package com.sm.rpg.systems;

import java.util.List;
import java.util.Random;

import com.sime.commands.CommandBuffer;
import com.sime.components.Component;
import com.sime.systems.SimSystem;
import com.sime.world.World;
import com.sm.rpg.components.AttackCooldown;
import com.sm.rpg.components.CombatStats;
import com.sm.rpg.components.Faction;
import com.sm.rpg.components.FriendlyNpcTag;
import com.sm.rpg.components.Health;
import com.sm.rpg.components.Intent;
import com.sm.rpg.components.Inventory;
import com.sm.rpg.components.LevelProgress;
import com.sm.rpg.components.MonsterProfile;
import com.sm.rpg.components.PlayerTag;
import com.sm.rpg.components.Position;
import com.sm.rpg.content.ItemType;
import com.sm.rpg.loop.GameLog;
import com.sm.rpg.rules.CombatRelations;

public final class CombatSystem extends SimSystem {

    private final Random rng;
    private final GameLog log;

    public CombatSystem(Random rng, GameLog log) {
        this.rng = rng;
        this.log = log;
    }

    @Override
    public void apply(World w, CommandBuffer queue, double dt) {
        var registry = w.getComponentRegistry();

        for (var attackerId : w.getEntityManager().activeEntities().stream().sorted().toList()) {
            if (!hasRequired(registry, attackerId)) {
                continue;
            }

            var cooldown = registry.get(attackerId, AttackCooldown.class);
            cooldown.tick();

            var intent = registry.get(attackerId, Intent.class);
            if (!intent.attackFlag() || !cooldown.ready()) {
                continue;
            }

            var attackerPosition = registry.get(attackerId, Position.class);
            var attackerFaction = registry.get(attackerId, Faction.class);
            var stats = registry.get(attackerId, CombatStats.class);
            int targetId = findNearestTarget(w, attackerId, attackerFaction, attackerPosition, stats.range());

            if (targetId < 0) {
                if (registry.has(attackerId, PlayerTag.class)) {
                    log.add("Your attack misses. No enemy in range.");
                }
                continue;
            }

            var targetHealth = registry.get(targetId, Health.class);
            targetHealth.damage(stats.damage());
            cooldown.reset(stats.cooldownTicks());

            if (registry.has(attackerId, PlayerTag.class)) {
                log.add("You hit " + targetName(registry, targetId) + " for " + stats.damage() + ".");
            } else if (registry.has(targetId, PlayerTag.class)) {
                log.add(targetName(registry, attackerId) + " hits you for " + stats.damage() + ".");
            }

            if (targetHealth.isDead()) {
                onTargetDefeated(w, attackerId, targetId);
            }
        }
    }

    @Override
    protected List<Class<? extends Component>> requiredComponents() {
        return List.of(Position.class, Faction.class, CombatStats.class, AttackCooldown.class, Intent.class, Health.class);
    }

    private static boolean hasRequired(com.sime.components.ComponentRegistry registry, int id) {
        return registry.has(id, Position.class)
            && registry.has(id, Faction.class)
            && registry.has(id, CombatStats.class)
            && registry.has(id, AttackCooldown.class)
            && registry.has(id, Intent.class)
            && registry.has(id, Health.class);
    }

    private static int findNearestTarget(World world, int attackerId, Faction faction, Position attackerPos, int range) {
        var registry = world.getComponentRegistry();
        int bestTarget = -1;
        int bestDistance = Integer.MAX_VALUE;

        for (var candidateId : world.getEntityManager().activeEntities()) {
            if (candidateId == attackerId) {
                continue;
            }

            if (!registry.has(candidateId, Position.class)
                || !registry.has(candidateId, Faction.class)
                || !registry.has(candidateId, Health.class)) {
                continue;
            }

            var candidateFaction = registry.get(candidateId, Faction.class);
            if (!CombatRelations.hostile(faction, candidateFaction)) {
                continue;
            }

            var candidateHealth = registry.get(candidateId, Health.class);
            if (candidateHealth.isDead()) {
                continue;
            }

            var candidatePos = registry.get(candidateId, Position.class);
            int distance = Math.abs(candidatePos.x() - attackerPos.x()) + Math.abs(candidatePos.y() - attackerPos.y());
            if (distance <= range && distance < bestDistance) {
                bestDistance = distance;
                bestTarget = candidateId;
            }
        }

        return bestTarget;
    }

    private void onTargetDefeated(World world, int attackerId, int targetId) {
        var registry = world.getComponentRegistry();

        if (registry.has(attackerId, PlayerTag.class)) {
            int xpReward = 10;
            int goldReward = 0;

            if (registry.has(targetId, MonsterProfile.class)) {
                var profile = registry.get(targetId, MonsterProfile.class).archetype();
                xpReward = profile.xpReward();
                goldReward = randomInRange(profile.goldMin(), profile.goldMax());

                if (registry.has(attackerId, Inventory.class)) {
                    var inventory = registry.get(attackerId, Inventory.class);
                    for (var entry : profile.drops().entrySet()) {
                        if (rng.nextDouble() <= entry.getValue()) {
                            inventory.addItem(entry.getKey(), 1);
                            log.add("Loot: " + entry.getKey().label() + " from " + profile.displayName() + ".");
                        }
                    }
                }
            }

            if (registry.has(attackerId, LevelProgress.class)) {
                registry.get(attackerId, LevelProgress.class).addXp(xpReward);
                log.add("+" + xpReward + " XP");
            }

            if (goldReward > 0 && registry.has(attackerId, Inventory.class)) {
                registry.get(attackerId, Inventory.class).addGold(goldReward);
                log.add("You loot " + goldReward + " gold.");
            }
        }

        if (registry.has(targetId, FriendlyNpcTag.class) && registry.has(attackerId, PlayerTag.class)) {
            log.add("You struck a friendly NPC.");
        }
    }

    private static String targetName(com.sime.components.ComponentRegistry registry, int id) {
        if (registry.has(id, PlayerTag.class)) {
            return "you";
        }
        if (registry.has(id, MonsterProfile.class)) {
            return registry.get(id, MonsterProfile.class).archetype().displayName() + " #" + id;
        }
        if (registry.has(id, FriendlyNpcTag.class)) {
            return "friendly #" + id;
        }
        return "entity #" + id;
    }

    private int randomInRange(int min, int max) {
        if (max <= min) {
            return Math.max(0, min);
        }
        return min + rng.nextInt(max - min + 1);
    }
}
