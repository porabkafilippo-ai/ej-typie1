package pl.pvpvisuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.Deque;

public class HudPanels {
    private static final int BG = 0x99101018;
    private static final int BORDER = 0xCC8A5CFF;
    private static final int TEXT = 0xFFFFFFFF;
    private static final int DIM = 0xFFB0B0C0;

    private static final Deque<Long> clicks = new ArrayDeque<>();
    private static boolean lastAttack;

    static void tick(MinecraftClient mc) {
        if (mc.options == null) return;
        boolean now = mc.options.attackKey.isPressed();
        if (now && !lastAttack) clicks.addLast(System.currentTimeMillis());
        lastAttack = now;
        long cutoff = System.currentTimeMillis() - 1000;
        while (!clicks.isEmpty() && clicks.peekFirst() < cutoff) clicks.pollFirst();
    }

    private static void panel(DrawContext c, int x, int y, int w, int h) {
        c.fill(x, y, x + w, y + h, BG);
        c.fill(x, y, x + w, y + 1, BORDER);
        c.fill(x, y + h - 1, x + w, y + h, BORDER);
        c.fill(x, y, x + 1, y + h, BORDER);
        c.fill(x + w - 1, y, x + w, y + h, BORDER);
    }

    static void render(DrawContext c, MinecraftClient mc) {
        if (mc.player == null || mc.options == null || mc.options.hudHidden) return;
        var tr = mc.textRenderer;
        int sw = c.getScaledWindowWidth(), sh = c.getScaledWindowHeight();

        // Fioletowy tint + winieta (kosmetyka ekranu)
        if (Config.purpleTint) {
            c.fill(0, 0, sw, sh, 0x187A2CFF);
            c.fillGradient(0, 0, sw, sh / 4, 0x60300A5A, 0x00000000);
            c.fillGradient(0, sh - sh / 4, sw, sh, 0x00000000, 0x60300A5A);
        }

        // Pasek gorny: zegar + rotujaca linijka tekstu
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        String line = Config.lines.get((int) ((System.currentTimeMillis() / (Config.lineSeconds * 1000L)) % Config.lines.size()));
        int lw = tr.getWidth(line) + 14;
        int total = tr.getWidth(time) + 10 + lw;
        int bx = sw / 2 - total / 2;
        c.drawText(tr, time, bx, 8, TEXT, true);
        int px = bx + tr.getWidth(time) + 10;
        panel(c, px, 3, lw, 16);
        c.drawText(tr, line, px + 7, 8, TEXT, false);

        // Licznik FPS (lewy dolny rog)
        String fps = mc.getCurrentFps() + " FPS";
        int fw = tr.getWidth(fps) + 14;
        panel(c, 4, sh - 42, fw, 14);
        c.drawText(tr, fps, 11, sh - 38, TEXT, false);

        // Maly celownik-kropka
        c.fill(sw / 2 - 1, sh / 2 - 1, sw / 2 + 1, sh / 2 + 1, 0xFFFFFFFF);

        // Keystrokes + CPS (top-left)
        int x = 4, y = 24;
        panel(c, x, y, 70, 38);
        key(c, tr, "W", mc.options.forwardKey.isPressed(), x + 26, y + 3);
        key(c, tr, "A", mc.options.leftKey.isPressed(), x + 5, y + 14);
        key(c, tr, "S", mc.options.backKey.isPressed(), x + 26, y + 14);
        key(c, tr, "D", mc.options.rightKey.isPressed(), x + 47, y + 14);
        c.drawText(tr, "CPS " + clicks.size(), x + 5, y + 27, DIM, false);

        // Potion effects (next to keystrokes)
        int ex = 78;
        var effects = mc.player.getStatusEffects();
        int h = 14 + Math.max(1, effects.size()) * 10;
        panel(c, ex, y, 130, h);
        c.drawText(tr, "Efekty", ex + 5, y + 3, TEXT, false);
        int ey = y + 14;
        if (effects.isEmpty()) {
            c.drawText(tr, "brak", ex + 5, ey, DIM, false);
        } else {
            for (StatusEffectInstance e : effects) {
                String name = e.getEffectType().value().getName().getString();
                int amp = e.getAmplifier() + 1;
                int sec = e.getDuration() / 20;
                String t = String.format("%d:%02d", sec / 60, sec % 60);
                c.drawText(tr, name + " " + amp, ex + 5, ey, TEXT, false);
                c.drawText(tr, t, ex + 130 - 5 - tr.getWidth(t), ey, DIM, false);
                ey += 10;
            }
        }

        // Target HUD (bottom-right) for the player/mob under your crosshair
        if (mc.targetedEntity instanceof LivingEntity t) {
            int w = 110, th = 34;
            int tx = sw - w - 6;
            int ty = sh - th - 60;
            panel(c, tx, ty, w, th);
            String name = t instanceof PlayerEntity p ? p.getName().getString() : t.getName().getString();
            c.drawText(tr, name, tx + 5, ty + 4, TEXT, false);
            float hp = t.getHealth(), max = Math.max(1f, t.getMaxHealth());
            int bw = w - 10;
            c.fill(tx + 5, ty + 16, tx + 5 + bw, ty + 22, 0xFF2A2A35);
            c.fill(tx + 5, ty + 16, tx + 5 + (int) (bw * Math.min(1f, hp / max)), ty + 22, 0xFF8A5CFF);
            c.drawText(tr, String.format("%.1f / %.0f", hp, max), tx + 5, ty + 24, DIM, false);
        }
    }

    private static void key(DrawContext c, net.minecraft.client.font.TextRenderer tr, String k, boolean down, int x, int y) {
        c.fill(x, y, x + 16, y + 11, down ? 0xCC8A5CFF : 0x66000000);
        c.drawText(tr, k, x + 8 - tr.getWidth(k) / 2, y + 2, TEXT, false);
    }
}
