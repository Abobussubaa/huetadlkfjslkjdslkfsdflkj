package com.xpglow;

import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityTypes;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;

import net.minecraft.client.gui.screens.inventory.EnchantmentScreen;

public class XpGlowClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // Ванильный квадратный шар не рисуем — вместо него свечение из OrbGlow.
        EntityRenderers.register(EntityTypes.EXPERIENCE_ORB, NoopRenderer::new);
        LevelRenderEvents.COLLECT_SUBMITS.register(OrbGlow::render);

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("xpglow", "pickup"), PickupFx::render);

        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof EnchantmentScreen) {
                EnchantFx fx = new EnchantFx();
                ScreenEvents.afterExtract(screen).register(
                        (s, graphics, mouseX, mouseY, tickDelta) -> fx.render(graphics));
            }
        });
    }
}
