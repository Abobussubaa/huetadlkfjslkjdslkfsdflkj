package com.xpglow;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Комета на экране: летит по кривой Безье и оставляет гаснущий хвост. */
record Comet(float x0, float y0, float cx, float cy, float x1, float y1, double start, double duration, double phase) {
    private static final int TAIL = 28;
    private static final float SCALE = 4f;

    boolean finished(double now) {
        return now > start + duration * 1.4;
    }

    void draw(GuiGraphicsExtractor graphics, double now) {
        double progress = (now - start) / duration;
        if (progress < 0) return;

        graphics.pose().pushMatrix();
        graphics.pose().scale(1f / SCALE);
        for (int i = TAIL; i >= 0; i--) {
            double t = progress - i * 0.012;
            if (t < 0 || t > 1) continue;
            float e = (float) (t * t * (3 - 2 * t));
            float u = 1 - e;
            float x = u * u * x0 + 2 * u * e * cx + e * e * x1;
            float y = u * u * y0 + 2 * u * e * cy + e * e * y1;
            float life = 1f - i / (float) (TAIL + 1);
            square(graphics, x, y, 0.3f + 0.7f * life, Palette.color(phase, 0.8f * life * life, 0f));
            if (i == 0) {
                square(graphics, x, y, 3.0f, Palette.color(phase, 0.12f, 0f));
                square(graphics, x, y, 2.0f, Palette.color(phase, 0.28f, 0f));
                square(graphics, x, y, 0.9f, Palette.color(phase, 1f, 0.55f));
            }
        }
        graphics.pose().popMatrix();
    }

    static void square(GuiGraphicsExtractor graphics, float x, float y, float radius, int color) {
        int r = Math.max(1, Math.round(radius * SCALE));
        int px = Math.round(x * SCALE);
        int py = Math.round(y * SCALE);
        graphics.fill(px - r, py - r, px + r, py + r, color);
    }
}
