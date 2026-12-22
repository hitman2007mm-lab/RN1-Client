package com.rn1.client;

import com.rn1.client.cosmetics.LocalCosmeticsConfig;
import com.rn1.client.gui.Rn1ModMenuScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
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

    @Override
    public void onInitializeClient() {
        LocalCosmeticsConfig.load();

        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.rn1client.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, RN1_CATEGORY));
        fullbrightKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.rn1client.fullbright", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, RN1_CATEGORY));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (openMenuKey.wasPressed() && mc.player != null) {
                mc.setScreen(new Rn1ModMenuScreen(mc.currentScreen));
            }
            if (fullbrightKey.wasPressed()) {
                LocalCosmeticsConfig cfg = LocalCosmeticsConfig.get();
                cfg.fullbright = !cfg.fullbright;
                cfg.save();
            }
        });

        HudRenderCallback.EVENT.register(this::renderHud);
    }

    private void renderHud(DrawContext ctx, RenderTickCounter tickCounter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        LocalCosmeticsConfig cfg = LocalCosmeticsConfig.get();

        int y = 6;
        if (cfg.showFps) {
            ctx.fill(6, y, 86, y + 14, 0xAA0B0813);
            ctx.drawTextWithShadow(mc.textRenderer, "§dRN1 §f" + mc.getCurrentFps() + " FPS", 10, y + 3, 0xFFFFFF);
            y += 16;
        }
        if (cfg.showPing && !cfg.streamerMode && mc.getNetworkHandler() != null) {
            PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            int ping = entry != null ? entry.getLatency() : 0;
            ctx.fill(6, y, 86, y + 14, 0xAA0B0813);
            ctx.drawTextWithShadow(mc.textRenderer, "§aPing: §f" + ping + "ms", 10, y + 3, 0xFFFFFF);
            y += 16;
        }
        if (cfg.showSprint && mc.player.isSprinting()) {
            ctx.fill(6, y, 86, y + 14, 0xAA0B0813);
            ctx.drawTextWithShadow(mc.textRenderer, "§d[Sprinting]", 10, y + 3, 0xFFFFFF);
            y += 16;
        }
        if (cfg.showTotem) {
            int totems = mc.player.getInventory().count(Items.TOTEM_OF_UNDYING);
            ctx.fill(6, y, 86, y + 14, 0xAA0B0813);
            ctx.drawTextWithShadow(mc.textRenderer, "§eTotems: §f" + totems, 10, y + 3, 0xFFFFFF);
        }
    }
}
