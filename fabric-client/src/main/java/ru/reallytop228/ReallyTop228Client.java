package ru.reallytop228;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.fabricmc.loader.api.FabricLoader;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class ReallyTop228Client implements ClientModInitializer {
    private static final Properties CONFIG = new Properties();
    private static final Path CONFIG_PATH =
            FabricLoader.getInstance().getConfigDir().resolve("really-top-228.properties");

    private static boolean hudEnabled = true;
    private static boolean showFps = true;
    private static boolean showCoordinates = true;
    private static boolean performanceProfile = false;

    private static KeyBinding openMenuKey;
    private static KeyBinding toggleHudKey;

    // HUD text is refreshed four times per second rather than rebuilt on every rendered frame.
    private static int refreshTicks = 0;
    private static String cachedFps = "FPS: --";
    private static String cachedCoords = "XYZ: --";

    @Override
    public void onInitializeClient() {
        loadConfig();

        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.really_top_228.open_menu", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT, "category.really_top_228"));

        toggleHudKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.really_top_228.toggle_hud", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_H, "category.really_top_228"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new ReallyTop228Screen());
            }
            while (toggleHudKey.wasPressed()) {
                hudEnabled = !hudEnabled;
                saveConfig();
            }
            if (++refreshTicks >= 5) {
                refreshTicks = 0;
                if (client.player != null) {
                    cachedFps = "FPS: " + client.getCurrentFps();
                    cachedCoords = String.format(java.util.Locale.ROOT, "XYZ: %.1f / %.1f / %.1f",
                            client.player.getX(), client.player.getY(), client.player.getZ());
                }
            }
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> renderHud(drawContext));
        ReallyTop228.LOGGER.info("REALLY TOP 228 v0.3.5 loaded");
    }

    static boolean isHudEnabled() { return hudEnabled; }
    static boolean isShowFps() { return showFps; }
    static boolean isShowCoordinates() { return showCoordinates; }
    static boolean isPerformanceProfile() { return performanceProfile; }

    static void toggleHud() { hudEnabled = !hudEnabled; saveConfig(); }
    static void toggleFps() { showFps = !showFps; saveConfig(); }
    static void toggleCoordinates() { showCoordinates = !showCoordinates; saveConfig(); }
    static void togglePerformanceProfile() { performanceProfile = !performanceProfile; saveConfig(); }

    private static void renderHud(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!hudEnabled || client.player == null || client.options.hudHidden) return;

        int lines = (showFps ? 1 : 0) + (showCoordinates ? 1 : 0) + 1;
        if (lines == 1) return;

        int x = 10, y = 10;
        int height = 8 + lines * 13;
        context.fill(x - 5, y - 5, x + 174, y + height, 0x990B0B12);
        context.fill(x - 5, y - 5, x + 174, y - 3, 0xFF9D72FF);

        int row = 0;
        if (showFps) {
            context.drawTextWithShadow(client.textRenderer, cachedFps, x, y + row++ * 13, 0xFFFFFFFF);
        }
        if (showCoordinates) {
            context.drawTextWithShadow(client.textRenderer, cachedCoords, x, y + row++ * 13, 0xFFB9A3FF);
        }
        context.drawTextWithShadow(client.textRenderer, "REALLY TOP 228", x, y + row * 13, 0xFFD7C8FF);
    }

    private static void loadConfig() {
        if (!Files.exists(CONFIG_PATH)) return;
        try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
            CONFIG.load(reader);
            hudEnabled = Boolean.parseBoolean(CONFIG.getProperty("hud.enabled", "true"));
            showFps = Boolean.parseBoolean(CONFIG.getProperty("hud.fps", "true"));
            showCoordinates = Boolean.parseBoolean(CONFIG.getProperty("hud.coordinates", "true"));
            performanceProfile = Boolean.parseBoolean(CONFIG.getProperty("profile.performance", "false"));
        } catch (IOException exception) {
            ReallyTop228.LOGGER.warn("Could not load client config", exception);
        }
    }

    private static void saveConfig() {
        CONFIG.setProperty("hud.enabled", Boolean.toString(hudEnabled));
        CONFIG.setProperty("hud.fps", Boolean.toString(showFps));
        CONFIG.setProperty("hud.coordinates", Boolean.toString(showCoordinates));
        CONFIG.setProperty("profile.performance", Boolean.toString(performanceProfile));
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                CONFIG.store(writer, "REALLY TOP 228 settings");
            }
        } catch (IOException exception) {
            ReallyTop228.LOGGER.warn("Could not save client config", exception);
        }
    }
}
