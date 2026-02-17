package com.sm.rpg.gui.render;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.sime.gui.camera.Camera2D;
import com.sime.gui.render.FrameContext;
import com.sime.gui.render.Renderer;
import com.sime.gui.render.SquareRenderer2D;
import com.sime.gui.shaders.ShaderProgram;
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
import com.sm.rpg.gui.RpgCallbackMappings;
import com.sm.rpg.viewer.RpgBodyView;
import com.sm.rpg.viewer.RpgSimDriver;
import com.sm.rpg.world.RpgFields;

public final class RpgAsciiWorldRenderer implements Renderer {

    private static final int HUD_LOG_LINES = 8;
    private static final float TILE_PIXEL_SIZE = 0.16f;
    private static final float HUD_LEFT_PX = 10f;
    private static final float HUD_TOP_PX = 10f;
    private static final float HUD_WIDTH_PX = 520f;
    private static final float HUD_PADDING_PX = 10f;
    private static final float HUD_TEXT_PX = 3.2f;
    private static final float HUD_LINE_PX = 20f;
    private static final int HUD_MAX_CHARS = 42;

    private final SquareRenderer2D squares;
    private final BlockTextRenderer text;
    private final RpgSimDriver driver;

    public RpgAsciiWorldRenderer(ShaderProgram program, RpgSimDriver driver) {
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

        var camera = fc.camera();
        if (fc.input().follow() == 1) {
            centerOnPlayer(fc, camera);
        }

        squares.begin(camera);

        var terrain = world.getFieldStore().scalar2D(RpgFields.TERRAIN);
        var loot = world.getFieldStore().scalar2D(RpgFields.LOOT);
        var danger = world.getFieldStore().scalar2D(RpgFields.DANGER);
        var landmarks = world.getFieldStore().hasScalar2D(RpgFields.LANDMARKS)
            ? world.getFieldStore().scalar2D(RpgFields.LANDMARKS)
            : null;

        int width = model.width();
        int height = model.height();

        int xMin = visibleXMin(camera, width);
        int xMax = visibleXMax(camera, width);
        int yMin = visibleYMin(camera, height);
        int yMax = visibleYMax(camera, height);

        var actors = actorInfoMap(world);
        var hover = hoverState(fc, camera, width, height, terrain, loot, danger, landmarks, actors);
        var hudLines = hudLines(fc, world, hover);
        var panel = hudPanelRect(hudLines.size());

        for (int y = yMin; y <= yMax; y++) {
            float renderY = toRenderY(y, height);
            for (int x = xMin; x <= xMax; x++) {
                float renderX = x + 0.5f;
                if (insideUiRect(renderX, renderY, camera, panel)) {
                    continue;
                }

                long key = (((long) x) << 32) | (y & 0xffffffffL);
                var actor = actors.get(key);

                char tile;
                if (actor != null) {
                    tile = actor.glyph();
                } else if (terrain.get(x, y) >= RpgFields.WALL) {
                    tile = '#';
                } else if (landmarks != null && landmarks.get(x, y) == RpgFields.LANDMARK_TOWN) {
                    tile = 'T';
                } else if (landmarks != null && landmarks.get(x, y) == RpgFields.LANDMARK_DUNGEON) {
                    tile = 'D';
                } else if (loot.get(x, y) >= 1.0) {
                    tile = '$';
                } else {
                    double d = danger.get(x, y);
                    if (d > 8.0) {
                        tile = '!';
                    } else if (d > 4.0) {
                        tile = ';';
                    } else if (d > 1.5) {
                        tile = ',';
                    } else {
                        tile = '.';
                    }
                }

                var color = glyphColor(tile);
                text.drawCharCentered(squares, tile, renderX, renderY, TILE_PIXEL_SIZE,
                    color[0], color[1], color[2], color[3]);
            }
        }

        if (hover != null && hover.inBounds() && hover.actor() != null) {
            float hoverRenderY = toRenderY(hover.gridY(), height);
            if (!insideUiRect(hover.gridX() + 0.5f, hoverRenderY, camera, panel)) {
                squares.color(0.95f, 0.95f, 0.95f, 0.18f);
                squares.drawRect(hover.gridX() + 0.5f, hoverRenderY, 1.0f, 1.0f);
            }
        }

        drawHud(camera, hudLines, panel);
    }

    @Override
    public void delete() {
        squares.delete();
    }

    private List<String> hudLines(FrameContext fc, com.sime.world.World world, HoverState hover) {
        var registry = world.getComponentRegistry();

        int playerHp = 0;
        int playerMaxHp = 0;
        int playerGold = 0;
        int playerLevel = 1;
        int playerPotions = 0;
        int enemies = 0;
        int friendlies = 0;

        for (var id : world.getEntityManager().activeEntities()) {
            if (registry.has(id, EnemyTag.class)) {
                enemies++;
            }
            if (registry.has(id, FriendlyNpcTag.class)) {
                friendlies++;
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
                var inv = registry.get(id, Inventory.class);
                playerGold = inv.gold();
                playerPotions = inv.itemCount(ItemType.POTION);
            }
            if (registry.has(id, LevelProgress.class)) {
                playerLevel = registry.get(id, LevelProgress.class).level();
            }
        }

        var lines = new ArrayList<String>();
        lines.add(limit("EVENT LOG"));
        lines.add(limit("TICK " + fc.snapshot().tick() + "  ENM " + enemies + "  NPC " + friendlies));
        lines.add(limit("HP " + playerHp + "/" + playerMaxHp + "  LVL " + playerLevel + "  GOLD " + playerGold + "  POT " + playerPotions));
        lines.add(limit("-"));

        var recent = driver.log().recent();
        int start = Math.max(0, recent.size() - HUD_LOG_LINES);
        for (int i = start; i < recent.size(); i++) {
            lines.add(limit(recent.get(i)));
        }

        lines.add(limit("-"));
        lines.add(limit("HOVER"));

        if (hover == null) {
            lines.add(limit("MOVE MOUSE TO INSPECT TILE"));
            lines.add(limit("POS -,-"));
            return lines;
        }

        if (!hover.inBounds()) {
            lines.add(limit("OUTSIDE WORLD"));
            lines.add(limit("POS " + hover.gridX() + "," + hover.gridY()));
            return lines;
        }

        lines.add(limit("POS " + hover.gridX() + "," + hover.gridY()));
        lines.add(limit("TERRAIN " + hover.terrainLabel()));
        lines.add(limit("LANDMARK " + hover.landmarkLabel()));
        lines.add(limit("LOOT " + formatDouble(hover.loot())));
        lines.add(limit("DANGER " + formatDouble(hover.danger())));

        if (hover.actor() == null) {
            lines.add(limit("ENTITY NONE"));
        } else {
            lines.add(limit("ENTITY " + hover.actor().name() + " (" + hover.actor().type() + ")"));
            lines.add(limit("ID " + hover.actor().id() + "  FAC " + hover.actor().faction()));
            if (hover.actor().hpMax() > 0) {
                lines.add(limit("HP " + hover.actor().hpCurrent() + "/" + hover.actor().hpMax()));
            }
            if (hover.actor().level() > 0) {
                lines.add(limit("LEVEL " + hover.actor().level()));
            }
            if (hover.actor().gold() > 0) {
                lines.add(limit("GOLD " + hover.actor().gold()));
            }
            if (!hover.actor().items().isBlank()) {
                lines.add(limit("ITEMS " + hover.actor().items()));
            }
        }

        return lines;
    }

    private void drawHud(Camera2D camera, List<String> lines, UiRect panel) {
        float panelLeft = screenToWorldX(panel.left(), camera);
        float panelRight = screenToWorldX(panel.right(), camera);
        float panelTop = screenToWorldY(panel.top(), camera);
        float panelBottom = screenToWorldY(panel.bottom(), camera);

        float panelCenterX = (panelLeft + panelRight) * 0.5f;
        float panelCenterY = (panelTop + panelBottom) * 0.5f;
        float panelWidth = panelRight - panelLeft;
        float panelHeight = panelTop - panelBottom;

        squares.color(0.03f, 0.04f, 0.05f, 0.98f);
        squares.drawRect(panelCenterX, panelCenterY, panelWidth, panelHeight);

        squares.color(0.75f, 0.78f, 0.82f, 1.0f);
        squares.drawRect(panelCenterX, panelTop - pixelsToWorld(1f, camera), panelWidth, pixelsToWorld(2f, camera));
        squares.drawRect(panelCenterX, panelBottom + pixelsToWorld(1f, camera), panelWidth, pixelsToWorld(2f, camera));
        squares.drawRect(panelLeft + pixelsToWorld(1f, camera), panelCenterY, pixelsToWorld(2f, camera), panelHeight);
        squares.drawRect(panelRight - pixelsToWorld(1f, camera), panelCenterY, pixelsToWorld(2f, camera), panelHeight);

        float left = screenToWorldX(panel.left() + HUD_PADDING_PX, camera);
        float top = screenToWorldY(panel.top() + HUD_PADDING_PX, camera);
        float textSize = pixelsToWorld(HUD_TEXT_PX, camera);
        float lineHeight = pixelsToWorld(HUD_LINE_PX, camera);

        for (int i = 0; i < lines.size(); i++) {
            float y = top - i * lineHeight;
            if (i == 0) {
                text.drawText(squares, lines.get(i), left, y, textSize, 0.98f, 0.98f, 0.98f, 1.0f);
            } else if (lines.get(i).equals("HOVER")) {
                text.drawText(squares, lines.get(i), left, y, textSize, 0.90f, 0.94f, 0.98f, 1.0f);
            } else if (lines.get(i).equals("-")) {
                text.drawText(squares, lines.get(i), left, y, textSize, 0.40f, 0.44f, 0.50f, 1.0f);
            } else {
                text.drawText(squares, lines.get(i), left, y, textSize, 0.78f, 0.82f, 0.86f, 1.0f);
            }
        }
    }

    private static Map<Long, ActorInfo> actorInfoMap(com.sime.world.World world) {
        var values = new HashMap<Long, ActorInfo>();
        var registry = world.getComponentRegistry();

        for (var id : world.getEntityManager().activeEntities()) {
            if (!registry.has(id, Position.class)) {
                continue;
            }

            var position = registry.get(id, Position.class);
            long key = (((long) position.x()) << 32) | (position.y() & 0xffffffffL);

            if (registry.has(id, PlayerTag.class)) {
                int hpCurrent = 0;
                int hpMax = 0;
                int gold = 0;
                int level = 1;
                String items = "";

                if (registry.has(id, Health.class)) {
                    var hp = registry.get(id, Health.class);
                    hpCurrent = hp.current();
                    hpMax = hp.max();
                }
                if (registry.has(id, Inventory.class)) {
                    var inv = registry.get(id, Inventory.class);
                    gold = inv.gold();
                    items = itemSummary(inv);
                }
                if (registry.has(id, LevelProgress.class)) {
                    level = registry.get(id, LevelProgress.class).level();
                }

                values.put(key, new ActorInfo(id, '@', "PLAYER", "Player", "PLAYER", hpCurrent, hpMax, level, gold, items));
                continue;
            }

            if (registry.has(id, MonsterProfile.class)) {
                int hpCurrent = 0;
                int hpMax = 0;
                if (registry.has(id, Health.class)) {
                    var hp = registry.get(id, Health.class);
                    hpCurrent = hp.current();
                    hpMax = hp.max();
                }

                var monster = registry.get(id, MonsterProfile.class).archetype();
                values.putIfAbsent(key,
                    new ActorInfo(
                        id,
                        monster.glyph(),
                        "MONSTER",
                        monster.displayName(),
                        "ENEMY",
                        hpCurrent,
                        hpMax,
                        0,
                        0,
                        ""));
                continue;
            }

            if (registry.has(id, FriendlyNpcTag.class) && registry.has(id, NpcProfile.class)) {
                var npc = registry.get(id, NpcProfile.class).archetype();
                int hpCurrent = 0;
                int hpMax = 0;
                if (registry.has(id, Health.class)) {
                    var hp = registry.get(id, Health.class);
                    hpCurrent = hp.current();
                    hpMax = hp.max();
                }
                values.putIfAbsent(key,
                    new ActorInfo(
                        id,
                        npc.glyph(),
                        "NPC",
                        npc.displayName(),
                        "FRIENDLY",
                        hpCurrent,
                        hpMax,
                        0,
                        0,
                        ""));
            }
        }

        return values;
    }

    private static void centerOnPlayer(FrameContext fc, Camera2D camera) {
        for (var body : fc.snapshot().bodies()) {
            var actor = (RpgBodyView) body;
            if (actor.player()) {
                camera.centerValues(actor.x(), actor.y());
                return;
            }
        }
    }

    private static float[] glyphColor(char glyph) {
        return switch (glyph) {
            case '@' -> new float[]{0.96f, 0.97f, 0.99f, 1.0f};
            case 'g', 'w', 's', 'O' -> new float[]{0.95f, 0.72f, 0.72f, 1.0f};
            case 'n', 'm', 'h' -> new float[]{0.68f, 0.88f, 0.72f, 1.0f};
            case '#', 'T', 'D' -> new float[]{0.88f, 0.90f, 0.92f, 1.0f};
            case '$' -> new float[]{0.95f, 0.84f, 0.55f, 1.0f};
            case '!' -> new float[]{0.93f, 0.58f, 0.58f, 1.0f};
            case ';', ',' -> new float[]{0.78f, 0.80f, 0.84f, 1.0f};
            default -> new float[]{0.62f, 0.65f, 0.70f, 1.0f};
        };
    }

    private static int visibleXMin(Camera2D camera, int worldWidth) {
        float halfW = camera.viewPortWidth() / (2.0f * camera.zoom());
        int x = (int) Math.floor(camera.centerX() - halfW) - 1;
        return clamp(x, 0, worldWidth - 1);
    }

    private static int visibleXMax(Camera2D camera, int worldWidth) {
        float halfW = camera.viewPortWidth() / (2.0f * camera.zoom());
        int x = (int) Math.ceil(camera.centerX() + halfW) + 1;
        return clamp(x, 0, worldWidth - 1);
    }

    private static int visibleYMin(Camera2D camera, int worldHeight) {
        float halfH = camera.viewPortHeight() / (2.0f * camera.zoom());
        float renderYMax = camera.centerY() + halfH;
        int y = (int) Math.floor(worldHeight - renderYMax - 0.5f) - 1;
        return clamp(y, 0, worldHeight - 1);
    }

    private static int visibleYMax(Camera2D camera, int worldHeight) {
        float halfH = camera.viewPortHeight() / (2.0f * camera.zoom());
        float renderYMin = camera.centerY() - halfH;
        int y = (int) Math.ceil(worldHeight - renderYMin - 0.5f) + 1;
        return clamp(y, 0, worldHeight - 1);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static float toRenderY(int gridY, int worldHeight) {
        return worldHeight - gridY - 0.5f;
    }

    private static float pixelsToWorld(float pixels, Camera2D camera) {
        return pixels / camera.zoom();
    }

    private static float screenToWorldX(float screenX, Camera2D camera) {
        return camera.centerX() + (screenX - camera.viewPortWidth() * 0.5f) / camera.zoom();
    }

    private static float screenToWorldY(float screenY, Camera2D camera) {
        return camera.centerY() + (camera.viewPortHeight() * 0.5f - screenY) / camera.zoom();
    }

    private static float worldToScreenX(float worldX, Camera2D camera) {
        return (worldX - camera.centerX()) * camera.zoom() + camera.viewPortWidth() * 0.5f;
    }

    private static float worldToScreenY(float worldY, Camera2D camera) {
        return camera.viewPortHeight() * 0.5f - (worldY - camera.centerY()) * camera.zoom();
    }

    private static HoverState hoverState(
        FrameContext fc,
        Camera2D camera,
        int worldWidth,
        int worldHeight,
        com.sime.spatial.ScalarField2D terrain,
        com.sime.spatial.ScalarField2D loot,
        com.sime.spatial.ScalarField2D danger,
        com.sime.spatial.ScalarField2D landmarks,
        Map<Long, ActorInfo> actors) {

        if (!(fc.input() instanceof RpgCallbackMappings mappings)) {
            return null;
        }

        if (Double.isNaN(mappings.cursorX()) || Double.isNaN(mappings.cursorY())) {
            return null;
        }

        int gridX = (int) Math.floor(screenToWorldX((float) mappings.cursorX(), camera));
        int gridY = (int) Math.floor(worldHeight - screenToWorldY((float) mappings.cursorY(), camera));

        if (gridX < 0 || gridY < 0 || gridY >= worldHeight || gridX >= worldWidth) {
            return new HoverState(false, gridX, gridY, "VOID", "NONE", 0.0, 0.0, null);
        }

        long key = (((long) gridX) << 32) | (gridY & 0xffffffffL);
        String terrainLabel = terrain.get(gridX, gridY) >= RpgFields.WALL ? "WALL" : "OPEN";
        String landmarkLabel = "NONE";
        if (landmarks != null && landmarks.get(gridX, gridY) == RpgFields.LANDMARK_TOWN) {
            landmarkLabel = "TOWN";
        } else if (landmarks != null && landmarks.get(gridX, gridY) == RpgFields.LANDMARK_DUNGEON) {
            landmarkLabel = "DUNGEON";
        }

        return new HoverState(
            true,
            gridX,
            gridY,
            terrainLabel,
            landmarkLabel,
            loot.get(gridX, gridY),
            danger.get(gridX, gridY),
            actors.get(key));
    }

    private static UiRect hudPanelRect(int lineCount) {
        float panelHeight = HUD_PADDING_PX * 2f + lineCount * HUD_LINE_PX + 6f;
        return new UiRect(HUD_LEFT_PX, HUD_TOP_PX, HUD_LEFT_PX + HUD_WIDTH_PX, HUD_TOP_PX + panelHeight);
    }

    private static boolean insideUiRect(float worldX, float worldY, Camera2D camera, UiRect rect) {
        float sx = worldToScreenX(worldX, camera);
        float sy = worldToScreenY(worldY, camera);
        return sx >= rect.left() && sx <= rect.right() && sy >= rect.top() && sy <= rect.bottom();
    }

    private static String limit(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }

        if (value.length() <= HUD_MAX_CHARS) {
            return value;
        }

        return value.substring(0, HUD_MAX_CHARS - 1) + "~";
    }

    private static String formatDouble(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }

    private static String itemSummary(Inventory inventory) {
        var parts = new ArrayList<String>();
        for (var type : ItemType.values()) {
            int count = inventory.itemCount(type);
            if (count > 0) {
                parts.add(type.label() + "x" + count);
            }
        }
        return parts.isEmpty() ? "" : String.join(",", parts);
    }

    private record ActorInfo(
        long id,
        char glyph,
        String type,
        String name,
        String faction,
        int hpCurrent,
        int hpMax,
        int level,
        int gold,
        String items) {
    }

    private record HoverState(
        boolean inBounds,
        int gridX,
        int gridY,
        String terrainLabel,
        String landmarkLabel,
        double loot,
        double danger,
        ActorInfo actor) {
    }

    private record UiRect(float left, float top, float right, float bottom) {
    }
}
