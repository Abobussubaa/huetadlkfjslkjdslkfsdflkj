package com.xpglow;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Vector3f;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;

/** Свечение шаров опыта в мире: ступенчатый ореол, яркое ядро и хвост. */
final class OrbGlow {
    private static final double TRAIL_SECONDS = 0.45;
    private static final double MAX_DISTANCE_SQR = 64 * 64;
    private static final Map<Integer, Deque<Point>> TRAILS = new HashMap<>();

    private record Point(Vec3 pos, double time) { }

    private record Quad(Vec3 center, float size, int color) { }

    private OrbGlow() { }

    static void render(LevelRenderContext context) {
        Minecraft client = Minecraft.getInstance();
        if (client.level == null) {
            TRAILS.clear();
            return;
        }

        float partial = client.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        Vec3 camera = context.levelState().cameraRenderState.pos;
        double now = Palette.now();
        List<Quad> quads = new ArrayList<>();

        for (Entity entity : client.level.entitiesForRendering()) {
            if (!(entity instanceof ExperienceOrb orb)) continue;

            Vec3 pos = orb.getPosition(partial).add(0, 0.15, 0);
            if (pos.distanceToSqr(camera) > MAX_DISTANCE_SQR) continue;

            Deque<Point> trail = TRAILS.computeIfAbsent(orb.getId(), id -> new ArrayDeque<>());
            if (trail.isEmpty() || trail.peekLast().pos().distanceToSqr(pos) > 0.01) {
                trail.addLast(new Point(pos, now));
            }

            float radius = Math.min(0.42f, 0.13f + 0.025f * (float) (Math.log(orb.getValue() + 1) / Math.log(2)));
            double phase = orb.getId() * 1.7;

            // Хвост: от старых точек к новым, всё крупнее и ярче.
            Point previous = null;
            for (Point point : trail) {
                if (previous != null) {
                    for (int i = 0; i < 3; i++) {
                        double f = i / 3.0;
                        float life = 1f - (float) ((now - previous.time()) / TRAIL_SECONDS);
                        if (life <= 0) continue;
                        Vec3 at = previous.pos().lerp(point.pos(), f);
                        quads.add(new Quad(at, radius * 0.45f * life, Palette.color(phase + life * 3, 0.45f * life, 0f)));
                    }
                }
                previous = point;
            }

            // Ореол из вложенных квадратов даёт «пиксельное» свечение, как на видео.
            float pulse = 1f + 0.08f * (float) Math.sin(now * 10 + phase);
            float[] sizes = {1.00f, 0.80f, 0.62f, 0.46f, 0.32f};
            float[] alphas = {0.05f, 0.08f, 0.12f, 0.18f, 0.28f};
            for (int i = 0; i < sizes.length; i++) {
                quads.add(new Quad(pos, radius * sizes[i] * pulse, Palette.color(phase, alphas[i], 0f)));
            }
            quads.add(new Quad(pos, radius * 0.17f, Palette.color(phase, 0.95f, 0.35f)));
        }

        TRAILS.values().forEach(trail -> {
            while (!trail.isEmpty() && now - trail.peekFirst().time() > TRAIL_SECONDS) trail.removeFirst();
        });
        TRAILS.values().removeIf(Deque::isEmpty);

        if (quads.isEmpty()) return;

        Vector3f right = context.levelState().cameraRenderState.orientation.transform(new Vector3f(1, 0, 0));
        Vector3f up = context.levelState().cameraRenderState.orientation.transform(new Vector3f(0, 1, 0));
        PoseStack poseStack = context.poseStack();

        // lightning — аддитивное смешивание: близкие шары складываются в яркий луч.
        context.submitNodeCollector().submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, buffer) -> {
            for (Quad quad : quads) {
                float x = (float) (quad.center().x - camera.x);
                float y = (float) (quad.center().y - camera.y);
                float z = (float) (quad.center().z - camera.z);
                corner(pose, buffer, quad, x, y, z, right, up, -1, -1);
                corner(pose, buffer, quad, x, y, z, right, up, 1, -1);
                corner(pose, buffer, quad, x, y, z, right, up, 1, 1);
                corner(pose, buffer, quad, x, y, z, right, up, -1, 1);
            }
        });
    }

    private static void corner(PoseStack.Pose pose, VertexConsumer buffer, Quad quad, float x, float y, float z,
                               Vector3f right, Vector3f up, int sx, int sy) {
        float s = quad.size();
        buffer.addVertex(pose,
                x + (right.x * sx + up.x * sy) * s,
                y + (right.y * sx + up.y * sy) * s,
                z + (right.z * sx + up.z * sy) * s).setColor(quad.color());
    }
}
