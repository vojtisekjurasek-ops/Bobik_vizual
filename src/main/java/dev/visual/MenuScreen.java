package dev.visual;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
    public MenuScreen() {
        super(Component.literal("Donut Visual"));
    }

    private void button(String label, int x, int y, int w, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> action.run())
                .bounds(x, y, w, 20).build());
    }

    @Override
    protected void init() {
        int left = width / 2 - 154, mid = width / 2 - 50, right = width / 2 + 54, top = 36;

        int y = top;
        for (String m : Config.MODULES) {
            button(m + (Config.on(m) ? ": ON" : ": OFF"), left, y, 100, () -> {
                Config.toggle(m);
                rebuildWidgets();
            });
            y += 22;
        }

        y = top;
        button("Play / Pause", mid, y, 100, () -> Spotify.press(Spotify.PLAY_PAUSE));
        button("Next song", mid, y += 22, 100, () -> Spotify.press(Spotify.NEXT));
        button("Previous song", mid, y += 22, 100, () -> Spotify.press(Spotify.PREVIOUS));
        button("Volume +", mid, y += 22, 100, () -> Spotify.press(Spotify.VOL_UP));
        button("Volume -", mid, y += 22, 100, () -> Spotify.press(Spotify.VOL_DOWN));

        y = top;
        for (int i = 0; i < Schematic.NAMES.length; i++) {
            int index = i;
            button(Schematic.NAMES[i], right, y, 100, () -> {
                Schematic.show(index);
                onClose();
            });
            y += 22;
        }
        button("Rotate", right, y, 100, Schematic::rotate);
        button("Remove preview", right, y + 22, 100, Schematic::clear);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, title, width / 2, 16, 0xFFFFAA00);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
