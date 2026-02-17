package com.sm.rpg.gui;

import static org.lwjgl.glfw.GLFW.GLFW_KEY_0;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_A;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_D;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_DOWN;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_EQUAL;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_F;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_KP_ADD;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_KP_SUBTRACT;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_MINUS;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_P;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_PERIOD;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_S;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_SPACE;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_UP;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_W;
import static org.lwjgl.glfw.GLFW.GLFW_MOUSE_BUTTON_LEFT;
import static org.lwjgl.glfw.GLFW.GLFW_PRESS;
import static org.lwjgl.glfw.GLFW.GLFW_RELEASE;
import static org.lwjgl.glfw.GLFW.GLFW_REPEAT;
import static org.lwjgl.glfw.GLFW.glfwGetCursorPos;
import static org.lwjgl.glfw.GLFW.glfwSetCursorPosCallback;
import static org.lwjgl.glfw.GLFW.glfwSetKeyCallback;
import static org.lwjgl.glfw.GLFW.glfwSetMouseButtonCallback;
import static org.lwjgl.glfw.GLFW.glfwSetScrollCallback;

import com.sime.gui.camera.Camera2D;
import com.sime.gui.controls.CallbackMappings;
import com.sm.rpg.loop.TurnCommand;
import com.sm.rpg.loop.TurnInputBuffer;

public final class RpgCallbackMappings implements CallbackMappings {

    private static final double DEFAULT_TIME_SCALE = 120.0;
    private static final double MIN_TIME_SCALE = 30.0;
    private static final double MAX_TIME_SCALE = 600.0;

    private final long window;
    private final TurnInputBuffer input;

    private boolean panning;
    private double lastMx;
    private double lastMy;
    private double cursorX = Double.NaN;
    private double cursorY = Double.NaN;
    private double timeScale = DEFAULT_TIME_SCALE;
    private int follow = 1;

    public RpgCallbackMappings(long window, TurnInputBuffer input) {
        this.window = window;
        this.input = input;
    }

    @Override
    public void init(Camera2D camera) {
        keyCallback(camera);
        mouseCallback(camera);
        scrollCallback(camera);
        cursorCallback(camera);
    }

    @Override
    public void mouseCallback(Camera2D camera) {
        glfwSetMouseButtonCallback(window, (win, button, action, mods) -> {
            if (button != GLFW_MOUSE_BUTTON_LEFT) {
                return;
            }

            if (action == GLFW_PRESS) {
                panning = true;
                var mx = new double[1];
                var my = new double[1];
                glfwGetCursorPos(window, mx, my);
                lastMx = mx[0];
                lastMy = my[0];
                cursorX = mx[0];
                cursorY = my[0];
            }

            if (action == GLFW_RELEASE) {
                panning = false;
            }
        });
    }

    @Override
    public void keyCallback(Camera2D camera) {
        glfwSetKeyCallback(window, (win, key, scancode, action, mods) -> {
            if (action != GLFW_PRESS && action != GLFW_REPEAT) {
                return;
            }

            switch (key) {
                case GLFW_KEY_W, GLFW_KEY_UP -> input.submit(TurnCommand.NORTH);
                case GLFW_KEY_S, GLFW_KEY_DOWN -> input.submit(TurnCommand.SOUTH);
                case GLFW_KEY_A, GLFW_KEY_LEFT -> input.submit(TurnCommand.WEST);
                case GLFW_KEY_D, GLFW_KEY_RIGHT -> input.submit(TurnCommand.EAST);
                case GLFW_KEY_SPACE -> input.submit(TurnCommand.ATTACK);
                case GLFW_KEY_P -> input.submit(TurnCommand.USE_POTION);
                case GLFW_KEY_PERIOD -> input.submit(TurnCommand.WAIT);

                case GLFW_KEY_MINUS, GLFW_KEY_KP_SUBTRACT -> {
                    if (action == GLFW_PRESS) {
                        timeScale = Math.max(MIN_TIME_SCALE, timeScale / 1.25);
                        System.out.println("Time scale: " + timeScale);
                    }
                }
                case GLFW_KEY_EQUAL, GLFW_KEY_KP_ADD -> {
                    if (action == GLFW_PRESS) {
                        timeScale = Math.min(MAX_TIME_SCALE, timeScale * 1.25);
                        System.out.println("Time scale: " + timeScale);
                    }
                }
                case GLFW_KEY_0 -> {
                    if (action == GLFW_PRESS) {
                        timeScale = DEFAULT_TIME_SCALE;
                        System.out.println("Time scale: " + timeScale);
                    }
                }
                case GLFW_KEY_F -> {
                    if (action == GLFW_PRESS) {
                        follow = follow == 1 ? 0 : 1;
                        System.out.println(follow == 1 ? "Follow player: ON" : "Follow player: OFF");
                    }
                }
                default -> {
                }
            }
        });
    }

    @Override
    public double timeScale() {
        return timeScale;
    }

    @Override
    public int follow() {
        return follow;
    }

    public double cursorX() {
        return cursorX;
    }

    public double cursorY() {
        return cursorY;
    }

    private void scrollCallback(Camera2D camera) {
        glfwSetScrollCallback(window, (win, xoff, yoff) -> {
            if (yoff > 0) {
                camera.zoomBy(1.1f);
            } else if (yoff < 0) {
                camera.zoomBy(0.9f);
            }
        });
    }

    private void cursorCallback(Camera2D camera) {
        glfwSetCursorPosCallback(window, (win, mx, my) -> {
            cursorX = mx;
            cursorY = my;

            if (!panning) {
                return;
            }

            double dx = mx - lastMx;
            double dy = my - lastMy;
            camera.panPixels((float) dx, (float) dy);

            lastMx = mx;
            lastMy = my;
        });
    }
}
