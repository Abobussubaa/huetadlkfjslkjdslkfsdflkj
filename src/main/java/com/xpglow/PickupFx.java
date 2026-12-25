package com.xpglow;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;

/** Получение опыта: огоньки слетаются в полоску опыта, её край вспыхивает. */
final class PickupFx {
    private static final List<Comet> COMETS = new ArrayList<>();
    private static LocalPlayer player;
    private static double lastXp;
    private static double flashStart = -10;

    private PickupFx() { }

    static void render(GuiGraphicsExtractor graphics, DeltaTracker delta) {
        LocalPlayer current = Minecraft.getInstance().player;
        if (current == null) return;

        double xp = current.experienceLevel + current.experienceProgress;
        double now = Palette.now();
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        float barLeft = width / 2f - 91;
        float barY = height - 26.5f;
        float headX = barLeft + 182 * current.experienceProgress;

        if (current != player) {
            // Новый мир или возрождение — не считаем это получением опыта.
            player = current;
            COMETS.clear();
        } else if (xp > lastXp + 1.0e-4) {
            var random = ThreadLocalRandom.current();
            int count = Math.min(8, 2 + (int) ((xp - lastXp) * 12));
            for (int i = 0; i < count && COMETS.size() < 60; i++) {
                float x = width / 2f + random.nextFloat(-50, 50);
                float y = height * random.nextFloat(0.55f, 0.72f);
                float cx = x + random.nextFloat(-60, 60);
                float cy = y + random.nextFloat(-10, 40);
                COMETS.add(new Comet(x, y, cx, cy, headX, barY,
                        now + i * 0.035, random.nextDouble(0.35, 0.6), random.nextDouble(6.3)));
            }
            flashStart = now + 0.35;
        }
        lastXp = xp;

        COMETS.removeIf(comet -> comet.finished(now));
        for (Comet comet : COMETS) comet.draw(graphics, now);

        double age = now - flashStart;
        if (age >= 0 && age < 0.4) {
            float fade = 1f - (float) (age / 0.4);
            for (int grow = 1; grow <= 4; grow++) {
                graphics.fill((int) barLeft - grow, height - 29 - grow, (int) headX + grow, height - 24 + grow,
                        Palette.color(0, 0.10f * fade, 0.2f));
            }
        }
    }
}
