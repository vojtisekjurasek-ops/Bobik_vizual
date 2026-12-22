package dev.visual;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;

public final class Hud {
    private static final ArrayDeque<Long> LEFT = new ArrayDeque<>(), RIGHT = new ArrayDeque<>();
    private static boolean wasLeft, wasRight;
    private static final int WHITE = 0xFFFFFFFF, BACK = 0x90000000, PRESSED = 0xC0FFAA00;
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm");

    public static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.options.hideGui || mc.getDebugOverlay().showDebugScreen()) return;
        int y = 4;

        if (Config.on("Info")) {
            PlayerInfo info = mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(p.getUUID());
            int ping = info == null ? 0 : info.getLatency();
            y = line(g, mc, mc.getFps() + " FPS  " + ping + " ms  " + LocalTime.now().format(CLOCK), y);
        }
        if (Config.on("Coords")) {
            y = line(g, mc, String.format("XYZ %d %d %d  %s", p.getBlockX(), p.getBlockY(), p.getBlockZ(),
                    p.getDirection().getName()), y);
        }
        if (Config.on("Effects")) {
            for (MobEffectInstance e : p.getActiveEffects()) {
                String time = e.isInfiniteDuration() ? "inf"
                        : String.format("%d:%02d", e.getDuration() / 1200, e.getDuration() / 20 % 60);
                String name = e.getEffect().value().getDisplayName().getString();
                y = line(g, mc, name + " " + (e.getAmplifier() + 1) + "  " + time, y);
            }
        }
        if (Config.on("Spotify") && !Spotify.song().isEmpty()) {
            line(g, mc, "Spotify: " + Spotify.song(), y);
        }
        if (Config.on("Keystrokes")) keys(g, mc);
        if (Config.on("Armor")) armor(g, mc, p);
    }

    private static int line(GuiGraphics g, Minecraft mc, String text, int y) {
        g.fill(2, y - 2, 8 + mc.font.width(text), y + 10, BACK);
        g.drawString(mc.font, text, 5, y, WHITE, true);
        return y + 13;
    }

    private static int cps(ArrayDeque<Long> clicks, boolean clicked) {
        long now = System.currentTimeMillis();
        if (clicked) clicks.add(now);
        while (!clicks.isEmpty() && now - clicks.peek() > 1000) clicks.poll();
        return clicks.size();
    }

    private static void box(GuiGraphics g, Minecraft mc, String label, boolean down, int x, int y, int w) {
        g.fill(x, y, x + w, y + 18, down ? PRESSED : BACK);
        g.drawCenteredString(mc.font, label, x + w / 2, y + 5, WHITE);
    }

    private static void keys(GuiGraphics g, Minecraft mc) {
        var o = mc.options;
        boolean left = o.keyAttack.isDown(), right = o.keyUse.isDown();
        int l = cps(LEFT, left && !wasLeft), r = cps(RIGHT, right && !wasRight);
        wasLeft = left;
        wasRight = right;
        int x = g.guiWidth() - 64, y = 4;
        box(g, mc, "W", o.keyUp.isDown(), x + 20, y, 18);
        box(g, mc, "A", o.keyLeft.isDown(), x, y + 20, 18);
        box(g, mc, "S", o.keyDown.isDown(), x + 20, y + 20, 18);
        box(g, mc, "D", o.keyRight.isDown(), x + 40, y + 20, 18);
        box(g, mc, "L " + l, left, x, y + 40, 28);
        box(g, mc, "R " + r, right, x + 30, y + 40, 28);
        box(g, mc, "JUMP", o.keyJump.isDown(), x, y + 60, 58);
    }

    private static void armor(GuiGraphics g, Minecraft mc, LocalPlayer p) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
                EquipmentSlot.FEET, EquipmentSlot.MAINHAND};
        int y = g.guiHeight() - 100;
        for (EquipmentSlot slot : slots) {
            ItemStack stack = p.getItemBySlot(slot);
            if (stack.isEmpty()) continue;
            g.renderItem(stack, 4, y);
            g.renderItemDecorations(mc.font, stack, 4, y);
            if (stack.isDamageableItem()) {
                int left = stack.getMaxDamage() - stack.getDamageValue();
                g.drawString(mc.font, String.valueOf(left), 24, y + 4, WHITE, true);
            }
            y += 18;
        }
    }
}
