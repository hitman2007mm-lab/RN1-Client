package com.rn1.client.cosmetics;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/**
 * Renders client-side-only cosmetics (Wings, Scarf, Halo) strictly on the local player.
 * Other players on the server will not see them.
 */
public class Rn1CosmeticsFeatureRenderer extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {

    private static final Identifier WHITE_TEX = Identifier.of("minecraft", "textures/misc/white.png");

    public Rn1CosmeticsFeatureRenderer(FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> context) {
        super(context);
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
                       AbstractClientPlayerEntity player, float limbAngle, float limbDistance,
                       float tickDelta, float animationProgress, float headYaw, float headPitch) {

        MinecraftClient mc = MinecraftClient.getInstance();
        // STRICTLY LOCAL: Only render on the user's own character
        if (mc.player == null || !player.getUuid().equals(mc.player.getUuid())) return;
        if (player.isInvisible()) return;

        LocalCosmeticsConfig cfg = LocalCosmeticsConfig.get();
        VertexConsumer vc = vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(WHITE_TEX));

        // 1. Wings (Animated Flap)
        if (cfg.wingsEnabled) {
            renderWings(matrices, vc, light, animationProgress, cfg.wingsStyle);
        }

        // 2. Scarf (Flowing behind the neck)
        if (cfg.scarfEnabled) {
            int color = cfg.parseColor(cfg.scarfColor, 0xFF38BDF8);
            renderScarf(matrices, vc, light, animationProgress, limbDistance, color);
        }

        // 3. Halo (Floating ring above head)
        if (cfg.haloEnabled) {
            int color = cfg.parseColor(cfg.haloColor, 0xFF38BDF8);
            renderHalo(matrices, vc, light, animationProgress, headYaw, color);
        }
    }

    private void renderWings(MatrixStack matrices, VertexConsumer vc, int light, float time, String style) {
        int r = 56, g = 189, b = 248, a = 210; // dragon_cyan default
        if ("angel_white".equals(style)) { r = 245; g = 248; b = 255; a = 230; }
        else if ("shadow_dark".equals(style)) { r = 25; g = 28; b = 38; a = 225; }

        float flap = MathHelper.sin(time * 0.14f) * 0.25f;

        for (int side = -1; side <= 1; side += 2) {
            matrices.push();
            matrices.translate(side * 0.12f, 0.15f, 0.18f);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * (25f + flap * 45f)));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * -12f));

            drawQuad(matrices, vc, 0f, 0f, 0f, side * 0.85f, -0.32f, 0.08f, r, g, b, a, light);
            drawQuad(matrices, vc, 0f, 0.18f, 0f, side * 0.65f, 0.45f, 0.04f, r, g, b, a, light);
            matrices.pop();
        }
    }

    private void renderScarf(MatrixStack matrices, VertexConsumer vc, int light, float time, float limbDist, int argb) {
        int a = (argb >> 24) & 0xFF, r = (argb >> 16) & 0xFF, g = (argb >> 8) & 0xFF, b = argb & 0xFF;
        float wave = MathHelper.sin(time * 0.25f) * 0.06f + limbDist * 0.35f;

        matrices.push();
        matrices.translate(0f, 0.02f, 0.14f);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(15f + wave * 60f));
        // Tail strip 1
        drawQuad(matrices, vc, -0.10f, 0f, 0f, 0.10f, 0.55f, 0.05f, r, g, b, a, light);
        matrices.pop();
    }

    private void renderHalo(MatrixStack matrices, VertexConsumer vc, int light, float time, float headYaw, int argb) {
        int a = (argb >> 24) & 0xFF, r = (argb >> 16) & 0xFF, g = (argb >> 8) & 0xFF, b = argb & 0xFF;
        float bob = MathHelper.sin(time * 0.1f) * 0.03f;

        matrices.push();
        matrices.translate(0f, -0.68f + bob, 0f);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(headYaw + time * 1.5f));
        drawQuad(matrices, vc, -0.22f, 0f, -0.22f, 0.22f, 0.04f, 0.22f, r, g, b, a, light);
        matrices.pop();
    }

    private void drawQuad(MatrixStack matrices, VertexConsumer vc, float x1, float y1, float z1,
                          float x2, float y2, float z2, int r, int g, int b, int a, int light) {
        MatrixStack.Entry entry = matrices.peek();
        vc.vertex(entry, x1, y1, z1).color(r, g, b, a).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 0, 1);
        vc.vertex(entry, x2, y1, z2).color(r, g, b, a).texture(1, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 0, 1);
        vc.vertex(entry, x2, y2, z2).color(r, g, b, a).texture(1, 1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 0, 1);
        vc.vertex(entry, x1, y2, z1).color(r, g, b, a).texture(0, 1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(entry, 0, 0, 1);
    }
}
