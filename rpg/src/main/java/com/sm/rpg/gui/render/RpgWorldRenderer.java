package com.sm.rpg.gui.render;

import java.util.ArrayList;

import com.sime.gui.render.FrameContext;
import com.sime.gui.render.Renderer;
import com.sime.gui.render.SquareRenderer2D;
import com.sime.gui.shaders.ShaderProgram;
import com.sm.rpg.components.EnemyTag;
import com.sm.rpg.components.Health;
import com.sm.rpg.components.Inventory;
import com.sm.rpg.components.PlayerTag;
import com.sm.rpg.viewer.RpgBodyView;
import com.sm.rpg.viewer.RpgSimDriver;
import com.sm.rpg.world.RpgFields;

public final class RpgWorldRenderer implements Renderer {

    private static final int HUD_LOG_LINES = 7;

    private final SquareRenderer2D squares;
    private final BlockTextRenderer text;
    private final RpgSimDriver driver;

    public RpgWorldRenderer(ShaderProgram program, RpgSimDriver driver) {
        this.squares = new SquareRenderer2D(program);
        this.text = new BlockTextRenderer();
        this.driver = driver;
    }

    @Override
    public void init() {
    }

    @Override
    public void render(FrameContext fc) {
        var world = driver.world();
        var model = driver.model();
        var terrain = world.getFieldStore().scalar2D(RpgFields.TERRAIN);
        var loot = world.getFieldStore().scalar2D(RpgFields.LOOT);
        var danger = world.getFieldStore().scalar2D(RpgFields.DANGER);

        var camera = fc.camera();
        if (fc.input().follow() == 1) {
            centerOnPlayer(fc, camera);
        }

        squares.begin(camera);

        for (int y = 0; y < model.height(); y++) {
            float renderY = toRenderY(y, model.height());
            for (int x = 0; x < model.width(); x++) {
                float renderX = x + 0.5f;

                if (terrain.get(x, y) >= 0.5) {
                    squares.color(0.15f, 0.17f, 0.20f, 1.0f);
                    squares.drawSquare(renderX, renderY, 0.92f);
                    continue;
                }

                double d = danger.get(x, y);
                if (d > 0.5) {
                    float intensity = clamp((float) (d / 10.0), 0.1f, 1.0f);
                    squares.color(0.75f, 0.18f, 0.14f, 0.20f + 0.35f * intensity);
                    squares.drawSquare(renderX, renderY, 0.28f + 0.22f * intensity);
                }

                if (loot.get(x, y) >= 1.0) {
                    squares.color(0.95f, 0.78f, 0.20f, 0.95f);
                    squares.drawSquare(renderX, renderY, 0.24f);
                }
            }
        }

        for (var bodyView : fc.snapshot().bodies()) {
            var body = (RpgBodyView) bodyView;
            float hp = clamp(body.healthRatio(), 0.15f, 1.0f);

            if (body.player()) {
                squares.color(0.20f * (2.0f - hp), 0.95f * hp, 0.30f, 1.0f);
                squares.drawSquare(body.x(), body.y(), 0.62f);
            } else {
                squares.color(0.95f * hp, 0.22f, 0.22f, 1.0f);
                squares.drawSquare(body.x(), body.y(), 0.56f);
            }
        }

        drawHud(fc);
    }

    @Override
    public void delete() {
        squares.delete();
    }

    private void drawHud(FrameContext fc) {
        var camera = fc.camera();
        var world = driver.world();
        var registry = world.getComponentRegistry();

        int playerHp = 0;
        int playerMaxHp = 0;
        int playerGold = 0;
        int enemies = 0;

        for (var id : world.getEntityManager().activeEntities()) {
            if (registry.has(id, EnemyTag.class)) {
                enemies++;
            }

            if (!registry.has(id, PlayerTag.class)) {
                continue;
            }

            if (registry.has(id, Health.class)) {
                var hp = registry.get(id, Health.class);
                playerHp = hp.current();
                playerMaxHp = hp.max();
            }
            if (registry.has(id, Inventory.class)) {
                playerGold = registry.get(id, Inventory.class).gold();
            }
        }

        var lines = new ArrayList<String>();
        lines.add("EVENT LOG");
        lines.add("TICK " + fc.snapshot().tick() + "  ENEMIES " + enemies);
        lines.add("HP " + playerHp + "/" + playerMaxHp + "  GOLD " + playerGold);
        lines.add("QUEUE " + driver.pendingCommands());
        lines.add("-");

        var recent = driver.log().recent();
        int start = Math.max(0, recent.size() - HUD_LOG_LINES);
        for (int i = start; i < recent.size(); i++) {
            lines.add(recent.get(i));
        }

        float panelLeftPx = 12f;
        float panelTopPx = 12f;
        float panelWidthPx = 460f;
        float panelHeightPx = 24f + lines.size() * 24f;

        float left = screenToWorldX(panelLeftPx, camera);
        float top = screenToWorldY(panelTopPx, camera);
        float width = pixelsToWorld(panelWidthPx, camera);
        float height = pixelsToWorld(panelHeightPx, camera);

        squares.color(0.04f, 0.05f, 0.07f, 0.78f);
        squares.drawRect(left + width * 0.5f, top - height * 0.5f, width, height);

        float border = pixelsToWorld(2f, camera);
        squares.color(0.14f, 0.17f, 0.22f, 0.95f);
        squares.drawRect(left + width * 0.5f, top - border * 0.5f, width, border);
        squares.drawRect(left + width * 0.5f, top - height + border * 0.5f, width, border);
        squares.drawRect(left + border * 0.5f, top - height * 0.5f, border, height);
        squares.drawRect(left + width - border * 0.5f, top - height * 0.5f, border, height);

        float textPixel = 3.4f;
        float textSize = pixelsToWorld(textPixel, camera);
        float lineHeightPx = 24f;
        float textX = left + pixelsToWorld(10f, camera);
        float textTop = top - pixelsToWorld(8f, camera);

        for (int i = 0; i < lines.size(); i++) {
            float y = textTop - pixelsToWorld(i * lineHeightPx, camera);
            if (i == 0) {
                text.drawText(squares, lines.get(i), textX, y, textSize, 0.90f, 0.95f, 0.98f, 1.0f);
            } else if (i <= 3) {
                text.drawText(squares, lines.get(i), textX, y, textSize, 0.70f, 0.85f, 0.96f, 1.0f);
            } else {
                text.drawText(squares, lines.get(i), textX, y, textSize, 0.87f, 0.89f, 0.92f, 1.0f);
            }
        }
    }

    private static void centerOnPlayer(FrameContext fc, com.sime.gui.camera.Camera2D camera) {
        for (var body : fc.snapshot().bodies()) {
            var entity = (RpgBodyView) body;
            if (entity.player()) {
                camera.centerValues(entity.x(), entity.y());
                return;
            }
        }
    }

    private static float toRenderY(int gridY, int worldHeight) {
        return worldHeight - gridY - 0.5f;
    }

    private static float pixelsToWorld(float pixels, com.sime.gui.camera.Camera2D camera) {
        return pixels / camera.zoom();
    }

    private static float screenToWorldX(float screenX, com.sime.gui.camera.Camera2D camera) {
        return camera.centerX() + (screenX - camera.viewPortWidth() * 0.5f) / camera.zoom();
    }

    private static float screenToWorldY(float screenY, com.sime.gui.camera.Camera2D camera) {
        return camera.centerY() + (camera.viewPortHeight() * 0.5f - screenY) / camera.zoom();
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
