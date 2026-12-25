package com.xpglow;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;

/** Зачарование: кометы из полоски опыта влетают в предмет, слот светится зелёным. */
final class EnchantFx {
    private final List<Comet> comets = new ArrayList<>();
    private int lastLevel = -1;
    private float lastProgress;
    private double glowStart = -10;

    void render(GuiGraphicsExtractor graphics) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;

        double now = Palette.now();
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        // Окно стола зачарования 176x166, слот предмета в точке (15, 47).
        int slotX = (width - 176) / 2 + 15;
        int slotY = (height - 166) / 2 + 47;

        if (lastLevel >= 0 && player.experienceLevel < lastLevel) {
            int spent = lastLevel - player.experienceLevel;
            var random = ThreadLocalRandom.current();
            int count = Math.min(24, 6 + spent * 4);
            for (int i = 0; i < count; i++) {
                float x = width / 2f - 91 + random.nextFloat(Math.max(1f, 182 * lastProgress));
                float y = height - 26.5f;
                float cx = x + random.nextFloat(-90, 60);
                float cy = random.nextFloat(slotY + 20, y);
                comets.add(new Comet(x, y, cx, cy, slotX + 8, slotY + 8,
                        now + i * 0.04, random.nextDouble(0.55, 0.85), random.nextDouble(6.3)));
            }
            glowStart = now + 0.55;
        }
        lastLevel = player.experienceLevel;
        lastProgress = player.experienceProgress;

        double age = now - glowStart;
        if (age >= 0 && age < 1.4) {
            float fade = (float) Math.min(1.0, age / 0.15) * (1f - (float) (age / 1.4));
            graphics.fill(slotX, slotY, slotX + 16, slotY + 16, Palette.argb(0.55f * fade, 0.25f, 1f, 0.25f));
            for (int grow = 1; grow <= 5; grow++) {
                graphics.fill(slotX - grow, slotY - grow, slotX + 16 + grow, slotY + 16 + grow,
                        Palette.argb(0.09f * fade, 0.3f, 1f, 0.2f));
            }
        }

        comets.removeIf(comet -> comet.finished(now));
        for (Comet comet : comets) comet.draw(graphics, now);
    }
}
