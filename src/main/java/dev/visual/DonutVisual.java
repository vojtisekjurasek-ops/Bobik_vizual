package dev.visual;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class DonutVisual implements ClientModInitializer {
    private static KeyMapping menu, zoom, play, next, previous;

    public static boolean zooming() {
        return zoom != null && zoom.isDown() && Config.on("Zoom");
    }

    @Override
    public void onInitializeClient() {
        Config.load();
        Spotify.start();

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("donutvisual", "main"));
        menu = key("menu", GLFW.GLFW_KEY_RIGHT_SHIFT, category);
        zoom = key("zoom", GLFW.GLFW_KEY_C, category);
        play = key("play", GLFW.GLFW_KEY_UP, category);
        next = key("next", GLFW.GLFW_KEY_RIGHT, category);
        previous = key("previous", GLFW.GLFW_KEY_LEFT, category);

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("donutvisual", "hud"), Hud::render);

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.consumeClick()) mc.setScreen(new MenuScreen());
            while (play.consumeClick()) Spotify.press(Spotify.PLAY_PAUSE);
            while (next.consumeClick()) Spotify.press(Spotify.NEXT);
            while (previous.consumeClick()) Spotify.press(Spotify.PREVIOUS);
            Schematic.tick(mc);
        });
    }

    private static KeyMapping key(String name, int code, KeyMapping.Category category) {
        return KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.donutvisual." + name, InputConstants.Type.KEYSYM, code, category));
    }
}
