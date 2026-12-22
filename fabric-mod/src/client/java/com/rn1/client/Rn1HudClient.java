package com.rn1.client;

import com.rn1.client.cosmetics.LocalCosmeticsConfig;
import com.rn1.client.gui.Rn1ModMenuScreen;
import com.rn1.client.gui.Rn1TitleScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class Rn1HudClient implements ClientModInitializer {
    private static final KeyBinding.Category RN1_CATEGORY =
            KeyBinding.Category.create(Identifier.of("rn1client", "main"));

    private static KeyBinding openMenuKey;
    private static KeyBinding fullbrightKey;
    private static KeyBinding freelookKey;

    @Override
    public void onInitializeClient() {
        LocalCosmeticsConfig.load();

        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.rn1client.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, RN1_CATEGORY));
        fullbrightKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.rn1client.fullbright", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, RN1_CATEGORY));
        freelookKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.rn1client.freelook", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_ALT, RN1_CATEGORY));

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof TitleScreen) {
                client.setScreen(new Rn1TitleScreen());
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (openMenuKey.wasPressed() && mc.player != null) {
                mc.setScreen(new Rn1ModMenuScreen(mc.currentScreen));
            }
            if (fullbrightKey.wasPressed()) {
                LocalCosmeticsConfig cfg = LocalCosmeticsConfig.get();
                cfg.fullbright = !cfg.fullbright;
                cfg.save();
            }
            if (freelookKey.wasPressed()) {
                LocalCosmeticsConfig cfg = LocalCosmeticsConfig.get();
                cfg.freelook = !cfg.freelook;
                cfg.save();
            }
        });

        HudRenderCallback.EVENT.register(this::renderHud);
    }

    private void renderHud(DrawContext ctx, RenderTickCounter tickCounter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        LocalCosmeticsConfig cfg = LocalCosmeticsConfig.get();

        int textColor = cfg.parseColor(cfg.hudTextColor, 0xFFA855F7);
        int bgColor = 0xAA0B0813;
        float scale = Math.max(0.5f, Math.min(2.5f, cfg.hudScale));

        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().scale(scale, scale);

        int y = 6;
        if (cfg.showFps) {
            drawHudBox(ctx, mc, "RN1 " + mc.getCurrentFps() + " FPS", 6, y, textColor, bgColor, cfg.hudShowBackground, cfg.hudTextShadow);
            y += 16;
        }
        if (cfg.showPing && !cfg.streamerMode && mc.getNetworkHandler() != null) {
            PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            int ping = entry != null ? entry.getLatency() : 0;
            drawHudBox(ctx, mc, "Ping: " + ping + "ms", 6, y, textColor, bgColor, cfg.hudShowBackground, cfg.hudTextShadow);
            y += 16;
        }
        if (cfg.showCoords && !cfg.streamerMode) {
            String coords = String.format("XYZ: %d / %d / %d",
                    mc.player.getBlockX(), mc.player.getBlockY(), mc.player.getBlockZ());
            drawHudBox(ctx, mc, coords, 6, y, textColor, bgColor, cfg.hudShowBackground, cfg.hudTextShadow);
            y += 16;
        }
        if (cfg.showDayCounter && mc.world != null) {
            long day = mc.world.getTimeOfDay() / 24000L;
            drawHudBox(ctx, mc, "Day: " + day, 6, y, textColor, bgColor, cfg.hudShowBackground, cfg.hudTextShadow);
            y += 16;
        }
        if (cfg.showCompass) {
            drawHudBox(ctx, mc, "Facing: " + mc.player.getHorizontalFacing().asString().toUpperCase(), 6, y, textColor, bgColor, cfg.hudShowBackground, cfg.hudTextShadow);
            y += 16;
        }
        if (cfg.showSprint && mc.player.isSprinting()) {
            drawHudBox(ctx, mc, "[Sprinting]", 6, y, textColor, bgColor, cfg.hudShowBackground, cfg.hudTextShadow);
            y += 16;
        }
        if (cfg.freelook) {
            drawHudBox(ctx, mc, "[Freelook ON]", 6, y, textColor, bgColor, cfg.hudShowBackground, cfg.hudTextShadow);
            y += 16;
        }
        if (cfg.showTotem) {
            int totems = mc.player.getInventory().count(Items.TOTEM_OF_UNDYING);
            drawHudBox(ctx, mc, "Totems: " + totems, 6, y, textColor, bgColor, cfg.hudShowBackground, cfg.hudTextShadow);
        }

        ctx.getMatrices().popMatrix();
    }

    private void drawHudBox(DrawContext ctx, MinecraftClient mc, String text, int x, int y,
                            int textColor, int bgColor, boolean showBg, boolean shadow) {
        int w = mc.textRenderer.getWidth(text) + 8;
        if (showBg) {
            ctx.fill(x, y, x + w, y + 14, bgColor);
        }
        ctx.drawText(mc.textRenderer, text, x + 4, y + 3, textColor, shadow);
    }
}
