package com.sm.rpg.world;

import java.util.Random;

import com.sime.entities.EntityBuilder;
import com.sime.world.World;
import com.sm.rpg.components.AttackCooldown;
import com.sm.rpg.components.CombatStats;
import com.sm.rpg.components.EnemyTag;
import com.sm.rpg.components.Faction;
import com.sm.rpg.components.FriendlyNpcTag;
import com.sm.rpg.components.Health;
import com.sm.rpg.components.HomePosition;
import com.sm.rpg.components.Intent;
import com.sm.rpg.components.Inventory;
import com.sm.rpg.components.LevelProgress;
import com.sm.rpg.components.MonsterProfile;
import com.sm.rpg.components.NpcProfile;
import com.sm.rpg.components.PlayerTag;
import com.sm.rpg.components.Position;
import com.sm.rpg.content.ItemType;
import com.sm.rpg.content.MonsterArchetype;
import com.sm.rpg.content.NpcArchetype;

public final class RpgEntityFactory {

    private RpgEntityFactory() {
    }

    public static int spawnPlayer(World world, int x, int y) {
        var inventory = new Inventory(0);
        inventory.addItem(ItemType.POTION, 1);

        return new EntityBuilder(world)
            .with(new PlayerTag())
            .with(Faction.PLAYER)
            .with(new Position(x, y))
            .with(new Intent())
            .with(new Health(130))
            .with(inventory)
            .with(new LevelProgress())
            .with(new CombatStats(24, 1, 1))
            .with(new AttackCooldown(0))
            .build();
    }

    public static int spawnMonster(World world, int x, int y, MonsterArchetype archetype, int initialCooldown) {
        return new EntityBuilder(world)
            .with(new EnemyTag())
            .with(Faction.ENEMY)
            .with(new Position(x, y))
            .with(new Intent())
            .with(new Health(archetype.maxHp()))
            .with(new CombatStats(archetype.damage(), archetype.range(), archetype.cooldownTicks()))
            .with(new AttackCooldown(initialCooldown))
            .with(new MonsterProfile(archetype))
            .build();
    }

    public static int spawnFriendlyNpc(World world, int x, int y, NpcArchetype archetype, Random rng) {
        int roam = 2 + rng.nextInt(4);

        return new EntityBuilder(world)
            .with(new FriendlyNpcTag())
            .with(Faction.FRIENDLY)
            .with(new Position(x, y))
            .with(new HomePosition(x, y, roam))
            .with(new Intent())
            .with(new NpcProfile(archetype))
            .with(new Health(80))
            .with(new CombatStats(0, 0, 0))
            .with(new AttackCooldown(0))
            .build();
    }
}

