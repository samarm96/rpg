package com.sm.rpg.gui;

import static org.lwjgl.glfw.GLFW.glfwGetFramebufferSize;
import static org.lwjgl.glfw.GLFW.glfwInit;
import static org.lwjgl.glfw.GLFW.glfwSetFramebufferSizeCallback;
import static org.lwjgl.opengl.GL11.glViewport;

import java.util.List;

import com.sime.gui.GuiDriverBuilder;
import com.sime.gui.WindowBuilder;
import com.sime.gui.camera.Camera2D;
import com.sime.gui.render.Renderer;
import com.sime.gui.shaders.ShaderProgram;
import com.sime.gui.shaders.Shaders;
import com.sm.rpg.gui.render.RpgAsciiWorldRenderer;
import com.sm.rpg.launch.RpgLaunchConfigParser;
import com.sm.rpg.loop.TurnInputBuffer;
import com.sm.rpg.viewer.RpgSimDriver;

public final class MainLoop {

    private MainLoop() {
    }

    public static void main(String[] args) {
        var config = parseConfig(mergedLaunchArgs(args));
        if (config == null || config.helpRequested()) {
            return;
        }

        if (!glfwInit()) {
            throw new IllegalStateException("Unable to initialize GLFW");
        }

        int viewportScale = 1;

        var windowBuilder = new WindowBuilder();
        long window = windowBuilder
            .withWidth(1280)
            .withHeight(760)
            .withTitle("RPG OpenGL")
            .withViewportScale(viewportScale)
            .build();
        windowBuilder.program();

        var camera = new Camera2D();
        var fbW = new int[1];
        var fbH = new int[1];
        glfwGetFramebufferSize(window, fbW, fbH);
        glViewport(0, 0, fbW[0], fbH[0]);
        camera.setViewport(fbW[0] * viewportScale, fbH[0] * viewportScale);

        var input = new TurnInputBuffer();
        var simDriver = new RpgSimDriver(input, config.model(), config.generator(), config.summary());
        simDriver.init();

        var model = simDriver.model();
        camera.centerValues(model.width() * 0.5f, model.height() * 0.5f);
        camera.setZoom(20.0f);

        glfwSetFramebufferSizeCallback(window, (win, w, h) -> {
            glViewport(0, 0, w, h);
            camera.setViewport(w * viewportScale, h * viewportScale);
        });

        System.out.println("RPG OpenGL Controls: WASD/Arrows move, Space attack, P potion, . wait, drag to pan, scroll to zoom.");
        System.out.println("Press F to toggle camera follow, -/= to adjust turn processing speed.");
        System.out.println(config.summary());

        new GuiDriverBuilder()
            .withWindow(window)
            .withCamera(camera)
            .withCallbackMappings(new RpgCallbackMappings(window, input))
            .withSimDriver(simDriver)
            .withRenderers(renderers(simDriver))
            .build()
            .run();
    }

    private static List<Renderer> renderers(RpgSimDriver simDriver) {
        return List.of(new RpgAsciiWorldRenderer(new ShaderProgram(Shaders.VERTEX, Shaders.FRAGMENT), simDriver));
    }

    private static com.sm.rpg.launch.RpgLaunchConfig parseConfig(String[] args) {
        try {
            var config = RpgLaunchConfigParser.parse(args);
            if (config.helpRequested()) {
                System.out.println(RpgLaunchConfigParser.helpText());
            }
            return config;
        } catch (IllegalArgumentException ex) {
            System.out.println("Invalid RPG GUI options: " + ex.getMessage());
            System.out.println();
            System.out.println(RpgLaunchConfigParser.helpText());
            return null;
        }
    }

    private static String[] mergedLaunchArgs(String[] args) {
        String property = System.getProperty("rpg.gui.args", "").trim();
        if (property.isEmpty()) {
            return args == null ? new String[0] : args;
        }

        var propertyArgs = property.split("\\s+");
        if (args == null || args.length == 0) {
            return propertyArgs;
        }

        var merged = new String[propertyArgs.length + args.length];
        System.arraycopy(propertyArgs, 0, merged, 0, propertyArgs.length);
        System.arraycopy(args, 0, merged, propertyArgs.length, args.length);
        return merged;
    }
}
