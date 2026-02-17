package com.sm.rpg.viewer;

import java.util.ArrayList;

import com.sime.commands.WorldCommand;
import com.sime.world.World;
import com.sm.rpg.components.EnemyTag;
import com.sm.rpg.components.Health;
import com.sm.rpg.components.PlayerTag;
import com.sm.rpg.components.Position;
import com.sm.rpg.game.RpgGameState;
import com.sm.rpg.loop.GameLog;
import com.sm.rpg.loop.TurnInputBuffer;
import com.sm.rpg.model.RpgModel;
import com.sm.rpg.worldgen.ProceduralWorldGenerator;
import com.sm.rpg.worldgen.WorldGenerator;
import com.sime.viewer.BodyView;
import com.sime.viewer.SimDriver;
import com.sime.viewer.SimSnapshot;

public final class RpgSimDriver implements SimDriver {

    private final TurnInputBuffer input;
    private final RpgModel model;
    private final WorldGenerator worldGenerator;
    private final String startupSummary;

    private RpgGameState game;
    private boolean initialized;
    private boolean announcedEnd;

    public RpgSimDriver(TurnInputBuffer input) {
        this(
            input,
            RpgModel.defaults(),
            new ProceduralWorldGenerator(2, 3),
            "World: procedural default");
    }

    public RpgSimDriver(TurnInputBuffer input, RpgModel model, WorldGenerator worldGenerator, String startupSummary) {
        this.input = input;
        this.model = model;
        this.worldGenerator = worldGenerator;
        this.startupSummary = startupSummary;
    }

    @Override
    public void init() {
        rebuild();
        initialized = true;
        announcedEnd = false;
    }

    @Override
    public void reset() {
        rebuild();
        announcedEnd = false;
    }

    @Override
    public void step() {
        if (!initialized) {
            return;
        }

        if (input.pendingCount() <= 0) {
            return;
        }

        game.step();
        maybeAnnounceEnd();
    }

    @Override
    public void stepMultiple(int steps) {
        if (!initialized || steps <= 0) {
            return;
        }

        int queued = input.pendingCount();
        int turns = Math.min(steps, queued);

        for (int i = 0; i < turns; i++) {
            game.step();
            if (!game.playerAlive() || game.enemyCount() == 0) {
                break;
            }
        }

        maybeAnnounceEnd();
    }

    @Override
    public SimSnapshot snapshot() {
        var registry = game.world().getComponentRegistry();
        var bodyViews = new ArrayList<BodyView>();

        var sortedIds = game.world().getEntityManager().activeEntities().stream().sorted().toList();
        for (var id : sortedIds) {
            if (!registry.has(id, Position.class) || !registry.has(id, Health.class)) {
                continue;
            }

            boolean isPlayer = registry.has(id, PlayerTag.class);
            boolean isEnemy = registry.has(id, EnemyTag.class);
            if (!isPlayer && !isEnemy) {
                continue;
            }

            var position = registry.get(id, Position.class);
            var health = registry.get(id, Health.class);
            float healthRatio = (float) health.current() / Math.max(1.0f, (float) health.max());

            bodyViews.add(new RpgBodyView(
                id,
                position.x() + 0.5f,
                toRenderY(position.y(), game.model().height()),
                isPlayer,
                healthRatio));
        }

        return new SimSnapshot(
            game.simulation().getClock().time(),
            game.simulation().getClock().tick(),
            bodyViews.toArray(BodyView[]::new));
    }

    @Override
    public void submit(WorldCommand cmd) {
        throw new UnsupportedOperationException("RPG GUI mode does not accept direct world commands");
    }

    @Override
    public double simStepSize() {
        return game == null ? 1.0 : game.dt();
    }

    public World world() {
        return game.world();
    }

    public RpgModel model() {
        return game == null ? model : game.model();
    }

    public GameLog log() {
        return game.log();
    }

    public int pendingCommands() {
        return input.pendingCount();
    }

    private void rebuild() {
        game = RpgGameState.create(model, input, new GameLog(10), worldGenerator);
        if (startupSummary != null && !startupSummary.isBlank()) {
            game.log().add(startupSummary);
        }
    }

    private static float toRenderY(int gridY, int worldHeight) {
        return worldHeight - gridY - 0.5f;
    }

    private void maybeAnnounceEnd() {
        if (announcedEnd) {
            return;
        }

        if (!game.playerAlive()) {
            System.out.println("Game Over. Press ESC to close window.");
            announcedEnd = true;
            return;
        }

        if (game.enemyCount() == 0) {
            System.out.println("Victory! Press ESC to close window.");
            announcedEnd = true;
        }
    }
}
