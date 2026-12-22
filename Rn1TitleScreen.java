package com.rn1.client.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class Rn1TitleScreen extends Screen {
    public Rn1TitleScreen() {
        super(Text.literal("RN1 Client"));
    }

    @Override
    protected void init() {
        this.clearChildren();
        int cx = this.width / 2;
        int cy = this.height / 2;

        // Top Left Profile Badge (info drawn in render)
        // Top Right Close Button (X)
        this.addDrawableChild(ButtonWidget.builder(Text.literal("§c§l✕"), b -> {
            if (this.client != null) this.client.scheduleStop();
        }).dimensions(this.width - 30, 10, 20, 20).build());

        // Main Center Buttons (Lunar style: wide dark stacked buttons)
        int btnW = 220;
        int btnH = 24;

        this.addDrawableChild(ButtonWidget.builder(Text.literal("§f§lSingleplayer"), b -> {
            if (this.client != null) this.client.setScreen(new SelectWorldScreen(this));
        }).dimensions(cx - btnW / 2, cy - 8, btnW, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("§f§lMultiplayer"), b -> {
            if (this.client != null) this.client.setScreen(new MultiplayerScreen(this));
        }).dimensions(cx - btnW / 2, cy + 22, btnW, btnH).build());

        // Bottom Row Split Buttons (RN1 Mods & Settings)
        int halfW = (btnW - 8) / 2;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("§d§lRN1 Mods"), b -> {
            if (this.client != null) this.client.setScreen(new Rn1ModMenuScreen(this));
        }).dimensions(cx - btnW / 2, cy + 52, halfW, 22).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("§7Options"), b -> {
            if (this.client != null) this.client.setScreen(new OptionsScreen(this, this.client.options));
        }).dimensions(cx - btnW / 2 + halfW + 8, cy + 52, halfW, 22).build());
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // Dark cinematic gradient backdrop (matches Lunar style without double-blur crash)
        context.fill(0, 0, this.width, this.height, 0xFF0D0B16);
        // Subtle top-to-bottom purple/midnight vignette bars
        context.fillGradient(0, 0, this.width, this.height, 0x661E1038, 0xDD05050A);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int cx = this.width / 2;
        int cy = this.height / 2;

        // Top Bar Background
        context.fill(0, 0, this.width, 38, 0xAA0B0813);
        context.fill(0, 38, this.width, 39, 0xFF2B2042);

        // Top Left Account Name
        String username = (this.client != null && this.client.getSession() != null)
                ? this.client.getSession().getUsername()
                : "RN1";
        context.fill(10, 10, 26, 26, 0xFFA855F7);
        context.drawCenteredTextWithShadow(this.textRenderer, "§f§lR", 18, 14, 0xFFFFFFFF);
        context.drawTextWithShadow(this.textRenderer, "§f" + username, 32, 14, 0xFFFFFFFF);

        // Center Brand Logo Box (like the Lunar crest in your screenshot)
        context.fill(cx - 28, cy - 82, cx + 28, cy - 26, 0xFF1A1429);
        context.fill(cx - 28, cy - 82, cx + 28, cy - 80, 0xFFA855F7);
        context.fill(cx - 28, cy - 28, cx + 28, cy - 26, 0xFFA855F7);
        context.drawCenteredTextWithShadow(this.textRenderer, "§d§lRN1", cx, cy - 62, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, "§fCLIENT", cx, cy - 48, 0xFFFFFFFF);

        // Bottom Footer Bar (like Lunar bottom strip)
        context.fill(0, this.height - 22, this.width, this.height, 0xAA0B0813);
        context.drawTextWithShadow(this.textRenderer, "§7RN1 Client 1.21.11", 10, this.height - 15, 0xFFFFFFFF);
        String rightNote = "§7Right Shift: Mod Menu";
        int rw = this.textRenderer.getWidth(rightNote);
        context.drawTextWithShadow(this.textRenderer, rightNote, this.width - rw - 10, this.height - 15, 0xFFFFFFFF);

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
