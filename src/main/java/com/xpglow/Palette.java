package com.xpglow;

/** Цвета и настройки из видео: переливание жёлтый - зелёный. */
final class Palette {
    private Palette() { }

    static double now() {
        return System.nanoTime() / 1.0e9;
    }

    /** ARGB цвет опыта; phase сдвигает перелив, white (0..1) подмешивает белый. */
    static int color(double phase, float alpha, float white) {
        float t = (float) (0.5 + 0.5 * Math.sin(now() * 7.0 + phase));
        float r = lerp(0.10f, 0.85f, t);
        float g = lerp(0.90f, 0.95f, t);
        float b = lerp(0.10f, 0.02f, t);
        return argb(alpha, lerp(r, 1f, white), lerp(g, 1f, white), lerp(b, 1f, white));
    }

    static int argb(float a, float r, float g, float b) {
        return (channel(a) << 24) | (channel(r) << 16) | (channel(g) << 8) | channel(b);
    }

    private static int channel(float v) {
        return Math.max(0, Math.min(255, Math.round(v * 255f)));
    }

    static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }
}
