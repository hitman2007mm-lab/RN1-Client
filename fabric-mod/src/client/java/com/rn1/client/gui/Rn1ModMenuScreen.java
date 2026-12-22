package com.rn1.client.gui;

import com.rn1.client.cosmetics.LocalCosmeticsConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.function.Consumer;

public class Rn1ModMenuScreen extends Screen {
    private final Screen parent;
    private String activeTab = "HUD";

    public Rn1ModMenuScreen(Screen parent) {
        super(Text.literal("RN1 Client — Mod Menu"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.clearChildren();
        LocalCosmeticsConfig cfg = LocalCosmeticsConfig.get();
        int cx = this.width / 2;
        int top = this.height / 2 - 115;

        String[] tabs = {"HUD", "PvP", "Cosmetics", "Streamer"};
        int tabW = 72;
        int totalW = tabs.length * (tabW + 6) - 6;
        int startTabX = cx - totalW / 2;
        for (int i = 0; i < tabs.length; i++) {
            final String t = tabs[i];
            String label = t.equals(activeTab) ? "§d§l" + t : "§7" + t;
            this.addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> {
                activeTab = t;
                init();
            }).dimensions(startTabX + i * (tabW + 6), top + 28, tabW, 20).build());
        }

        int y = top + 60;
        int w = 260;
        int h = 22;
        int gap = 27;

        if (activeTab.equals("HUD")) {
            addToggle(cx - w/2, y, w, h, "FPS Counter", cfg.showFps, v -> cfg.showFps = v);
            addToggle(cx - w/2, y + gap, w, h, "Keystrokes + CPS", cfg.showKeystrokes, v -> cfg.showKeystrokes = v);
            addToggle(cx - w/2, y + gap*2, w, h, "Sprint Indicator", cfg.showSprint, v -> cfg.showSprint = v);
            addToggle(cx - w/2, y + gap*3, w, h, "Ping Counter", cfg.showPing, v -> cfg.showPing = v);
            addToggle(cx - w/2, y + gap*4, w, h, "Armor & Totem Counter", cfg.showArmor, v -> { cfg.showArmor = v; cfg.showTotem = v; });
        } else if (activeTab.equals("PvP")) {
            addToggle(cx - w/2, y, w, h, "Fullbright (G Key)", cfg.fullbright, v -> cfg.fullbright = v);
            addToggle(cx - w/2, y + gap, w, h, "Low Fire", cfg.lowFire, v -> cfg.lowFire = v);
            addToggle(cx - w/2, y + gap*2, w, h, "Smooth Zoom (C Key)", cfg.zoomEnabled, v -> cfg.zoomEnabled = v);
        } else if (activeTab.equals("Cosmetics")) {
            addToggle(cx - w/2, y, w, h, "Local Cape", cfg.capeEnabled, v -> cfg.capeEnabled = v);
            addToggle(cx - w/2, y + gap, w, h, "Wings", cfg.wingsEnabled, v -> cfg.wingsEnabled = v);
            addToggle(cx - w/2, y + gap*2, w, h, "Scarf", cfg.scarfEnabled, v -> cfg.scarfEnabled = v);
            addToggle(cx - w/2, y + gap*3, w, h, "Halo", cfg.haloEnabled, v -> cfg.haloEnabled = v);
        } else if (activeTab.equals("Streamer")) {
            addToggle(cx - w/2, y, w, h, "Streamer Mode (Hide IP/Ping)", cfg.streamerMode, v -> cfg.streamerMode = v);
        }

        this.addDrawableChild(ButtonWidget.builder(Text.literal("§a✔ Save & Close"), btn -> {
            cfg.save();
            if (this.client != null) this.client.setScreen(this.parent);
        }).dimensions(cx - 80, top + 206, 160, 24).build());
    }

    private void addToggle(int x, int y, int w, int h, String label, boolean init, Consumer<Boolean> setter) {
        final boolean[] st = { init };
        this.addDrawableChild(ButtonWidget.builder(fmt(label, st[0]), btn -> {
            st[0] = !st[0];
            setter.accept(st[0]);
            LocalCosmeticsConfig.get().save();
            btn.setMessage(fmt(label, st[0]));
        }).dimensions(x, y, w, h).build());
    }

    private Text fmt(String label, boolean on) {
        return Text.literal(label + ": " + (on ? "§d[ON]" : "§8[OFF]"));
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0xCC0B0813);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int cx = this.width / 2;
        int top = this.height / 2 - 115;

        context.fill(cx - 160, top, cx + 160, top + 245, 0xDD0B0813);
        context.fill(cx - 160, top, cx + 160, top + 3, 0xFFA855F7);
        context.fill(cx - 160, top + 243, cx + 160, top + 245, 0xFF7E22CE);
        context.drawCenteredTextWithShadow(this.textRenderer, "§d§lRN1 CLIENT §f— Mod Menu (Right Shift)", cx, top + 11, 0xFFFFFFFF);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() { return false; }
}
