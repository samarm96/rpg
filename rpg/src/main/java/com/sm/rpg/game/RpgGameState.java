package com.sm.rpg.game;

import java.util.List;
import java.util.Random;

import com.sime.Simulation;
import com.sime.commands.CommandBuffer;
import com.sime.scenario.SimulationBuilder;
import com.sime.temporal.FixedStepSimulationClock;
import com.sime.world.World;
import com.sm.rpg.components.EnemyTag;
import com.sm.rpg.components.PlayerTag;
import com.sm.rpg.loop.GameLog;
import com.sm.rpg.loop.TurnInputBuffer;
import com.sm.rpg.model.RpgModel;
import com.sm.rpg.systems.CleanupSystem;
import com.sm.rpg.systems.CombatSystem;
import com.sm.rpg.systems.DangerFieldSystem;
import com.sm.rpg.systems.EnemyAiSystem;
import com.sm.rpg.systems.FriendlyNpcSystem;
import com.sm.rpg.systems.ItemUseSystem;
import com.sm.rpg.systems.LevelUpSystem;
import com.sm.rpg.systems.LootFieldSystem;
import com.sm.rpg.systems.MovementSystem;
import com.sm.rpg.systems.PlayerCommandSystem;
import com.sm.rpg.world.RpgWorldBootstrap;
import com.sm.rpg.worldgen.ProceduralWorldGenerator;
import com.sm.rpg.worldgen.WorldGenerator;

public final class RpgGameState {

    private final RpgModel model;
    private final World world;
    private final TurnInputBuffer input;
    private final GameLog log;
    private final Simulation simulation;

    private RpgGameState(RpgModel model, World world, TurnInputBuffer input, GameLog log, Simulation simulation) {
        this.model = model;
        this.world = world;
        this.input = input;
        this.log = log;
        this.simulation = simulation;
    }

    public static RpgGameState createDefault(TurnInputBuffer input, GameLog log) {
        return create(RpgModel.defaults(), input, log, new ProceduralWorldGenerator(2, 3));
    }

    public static RpgGameState create(RpgModel model, TurnInputBuffer input, GameLog log) {
        return create(model, input, log, new ProceduralWorldGenerator(2, 3));
    }

    public static RpgGameState create(RpgModel model, TurnInputBuffer input, GameLog log, WorldGenerator generator) {
        var world = new World(model);
        var rng = new Random(model.seed());

        input.clear();
        RpgWorldBootstrap.initialize(world, model, rng, log, generator);

        Simulation simulation = new SimulationBuilder()
            .withWorld(world)
            .withClock(new FixedStepSimulationClock(1.0))
            .withCommandBuffer(new CommandBuffer())
            .withSystems(List.of(
                new PlayerCommandSystem(input),
                new ItemUseSystem(log),
                new EnemyAiSystem(),
                new FriendlyNpcSystem(rng, log),
                new MovementSystem(log),
                new CombatSystem(rng, log),
                new LootFieldSystem(rng, log),
                new DangerFieldSystem(),
                new LevelUpSystem(log),
                new CleanupSystem(log)))
            .withObservers(List.of())
            .build();

        return new RpgGameState(model, world, input, log, simulation);
    }

    public void step() {
        simulation.step();
    }

    public void stepMultiple(int steps) {
        simulation.nSteps(Math.max(0, steps));
    }

    public RpgModel model() {
        return model;
    }

    public World world() {
        return world;
    }

    public TurnInputBuffer input() {
        return input;
    }

    public GameLog log() {
        return log;
    }

    public Simulation simulation() {
        return simulation;
    }

    public long tick() {
        return simulation.getClock().tick();
    }

    public double dt() {
        return simulation.getClock().dt();
    }

    public boolean playerAlive() {
        var registry = world.getComponentRegistry();
        for (var id : world.getEntityManager().activeEntities()) {
            if (registry.has(id, PlayerTag.class)) {
                return true;
            }
        }

        return false;
    }

    public int enemyCount() {
        var registry = world.getComponentRegistry();
        int count = 0;

        for (var id : world.getEntityManager().activeEntities()) {
            if (registry.has(id, EnemyTag.class)) {
                count++;
            }
        }

        return count;
    }
}
