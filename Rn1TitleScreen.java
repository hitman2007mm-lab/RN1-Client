package com.rn1.client.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.Random;

public class Rn1TitleScreen extends Screen {
    private static final int PARTICLE_COUNT = 55;
    private float[] px = new float[PARTICLE_COUNT];
    private float[] py = new float[PARTICLE_COUNT];
    private float[] speed = new float[PARTICLE_COUNT];
    private int[] size = new int[PARTICLE_COUNT];
    private boolean initializedParticles = false;

    public Rn1TitleScreen() {
        super(Text.literal("RN1 Client"));
    }

    private void initParticles() {
        if (initializedParticles) return;
        Random rng = new Random(1337L);
        for (int i = 0; i < PARTICLE_COUNT; i++) {
            px[i] = rng.nextFloat();
            py[i] = rng.nextFloat();
            speed[i] = 0.0004f + rng.nextFloat() * 0.0012f;
            size[i] = rng.nextInt(2) + 1;
        }
        initializedParticles = true;
    }

    @Override
    protected void init() {
        initParticles();
        this.clearChildren();
        int cx = this.width / 2;
        int cy = this.height / 2;

        // Top Right Close Button (X)
        this.addDrawableChild(ButtonWidget.builder(Text.literal("§c§l✕"), b -> {
            if (this.client != null) this.client.scheduleStop();
        }).dimensions(this.width - 30, 9, 20, 20).build());

        // Main Center Buttons (Lunar / Modern stacked style)
        int btnW = 224;
        int btnH = 24;

        this.addDrawableChild(ButtonWidget.builder(Text.literal("§f§lSingleplayer"), b -> {
            if (this.client != null) this.client.setScreen(new SelectWorldScreen(this));
        }).dimensions(cx - btnW / 2, cy - 10, btnW, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("§f§lMultiplayer"), b -> {
            if (this.client != null) this.client.setScreen(new MultiplayerScreen(this));
        }).dimensions(cx - btnW / 2, cy + 20, btnW, btnH).build());

        // Split Row (RN1 Mods & Options)
        int halfW = (btnW - 8) / 2;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("§d§lRN1 Mods"), b -> {
            if (this.client != null) this.client.setScreen(new Rn1ModMenuScreen(this));
        }).dimensions(cx - btnW / 2, cy + 50, halfW, 22).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("§7Options"), b -> {
            if (this.client != null) this.client.setScreen(new OptionsScreen(this, this.client.options));
        }).dimensions(cx - btnW / 2 + halfW + 8, cy + 50, halfW, 22).build());

        // Installed Mods Button
        this.addDrawableChild(ButtonWidget.builder(Text.literal("§b§lInstalled Mods"), b -> {
            if (this.client != null) this.client.setScreen(new Rn1InstalledModsScreen(this));
        }).dimensions(cx - btnW / 2, cy + 78, btnW, 22).build());
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // Deep cyber-midnight base gradient
        context.fill(0, 0, this.width, this.height, 0xFF07050F);
        context.fillGradient(0, 0, this.width, this.height, 0xCC1B0F36, 0xFF05040A);

        // Soft pulsing purple ambient glow bands
        long now = System.currentTimeMillis();
        float pulse = (float) (0.5 + 0.5 * Math.sin(now * 0.0012));
        int glowAlpha = (int) (24 + pulse * 26);
        int glowColor = (glowAlpha << 24) | 0xA855F7;
        context.fillGradient(0, 0, this.width, this.height / 2, glowColor, 0x00000000);
        context.fillGradient(0, this.height / 2, this.width, this.height, 0x00000000, glowColor);

        // Subtle futuristic perspective grid in the lower third
        int horizonY = (int) (this.height * 0.62);
        int gridColor = 0x1FA855F7;
        for (int y = horizonY; y < this.height; y += 16) {
            context.fill(0, y, this.width, y + 1, gridColor);
        }
        int step = 48;
        int shift = (int) ((now / 45L) % step);
        for (int x = -step; x < this.width + step; x += step) {
            context.fill(x + shift, horizonY, x + shift + 1, this.height, 0x14FFFFFF);
        }

        // Animated floating neon particles / stars
        for (int i = 0; i < PARTICLE_COUNT; i++) {
            py[i] -= speed[i] * Math.max(0.5f, delta);
            if (py[i] < 0f) {
                py[i] = 1f;
            }
            int x = (int) (px[i] * this.width);
            int y = (int) (py[i] * this.height);
            int s = size[i];
            int color = (i % 3 == 0) ? 0xAAFFFFFF : 0x99A855F7;
            context.fill(x, y, x + s, y + s, color);
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int cx = this.width / 2;
        int cy = this.height / 2;

        // Glassy Top Bar
        context.fill(0, 0, this.width, 38, 0xB8090612);
        context.fill(0, 38, this.width, 39, 0xFF7E22CE);

        // Top Left Profile Badge
        String username = (this.client != null && this.client.getSession() != null)
                ? this.client.getSession().getUsername()
                : "RN1";
        context.fill(10, 9, 28, 27, 0xFFA855F7);
        context.fill(11, 10, 27, 26, 0xFF1A102E);
        context.drawCenteredTextWithShadow(this.textRenderer, "§d§lR", 19, 14, 0xFFFFFFFF);
        context.drawTextWithShadow(this.textRenderer, "§f§l" + username, 34, 14, 0xFFFFFFFF);

        // Center Glass Panel Behind Buttons
        context.fill(cx - 126, cy - 96, cx + 126, cy + 112, 0x990D0919);
        context.fill(cx - 126, cy - 96, cx + 126, cy - 94, 0xFFA855F7);
        context.fill(cx - 126, cy + 110, cx + 126, cy + 112, 0xFF581C87);

        // Center Brand Crest (RN1 CLIENT)
        context.fill(cx - 38, cy - 82, cx + 38, cy - 26, 0xFF150E26);
        context.fill(cx - 38, cy - 82, cx + 38, cy - 80, 0xFFA855F7);
        context.fill(cx - 38, cy - 28, cx + 38, cy - 26, 0xFFA855F7);
        context.fill(cx - 38, cy - 82, cx - 36, cy - 26, 0x66A855F7);
        context.fill(cx + 36, cy - 82, cx + 38, cy - 26, 0x66A855F7);
        context.drawCenteredTextWithShadow(this.textRenderer, "§d§lRN1", cx, cy - 64, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, "§f§lCLIENT", cx, cy - 48, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, "§71.21.11 • FABRIC", cx, cy - 36, 0xFFFFFFFF);

        // Bottom Footer Bar
        context.fill(0, this.height - 22, this.width, this.height, 0xCC080610);
        context.fill(0, this.height - 22, this.width, this.height - 21, 0xFF2B1C47);
        context.drawTextWithShadow(this.textRenderer, "§dRN1 §7Client 1.21.11", 10, this.height - 15, 0xFFFFFFFF);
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
