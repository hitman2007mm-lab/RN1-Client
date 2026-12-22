package com.rn1.client.gui;

import com.rn1.client.cosmetics.LocalCosmeticsConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class Rn1ModMenuScreen extends Screen {
    private final Screen parent;
    private String topTab = "MODS";
    private String filter = "ALL";
    private String optionsModName = null;
    private int page = 0;

    private static final String[] COLOR_PRESETS = {
            "#A855F7", "#FFFFFF", "#22C55E", "#38BDF8", "#FACC15", "#EF4444", "#F97316", "#EC4899"
    };

    private static class ModCard {
        final String name;
        final String category;
        final String badge;
        final BooleanSupplier getter;
        final Consumer<Boolean> setter;

        ModCard(String name, String category, String badge, BooleanSupplier getter, Consumer<Boolean> setter) {
            this.name = name;
            this.category = category;
            this.badge = badge;
            this.getter = getter;
            this.setter = setter;
        }
    }

    public Rn1ModMenuScreen(Screen parent) {
        super(Text.literal("RN1 Client"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.clearChildren();
        LocalCosmeticsConfig cfg = LocalCosmeticsConfig.get();

        int winW = Math.min(540, this.width - 24);
        int winH = Math.min(310, this.height - 24);
        int x0 = (this.width - winW) / 2;
        int y0 = (this.height - winH) / 2;
        int sideW = 95;

        // Top Navigation Tabs
        String[] topTabs = {"MODS", "SETTINGS", "INSTALLED"};
        int topTabW = 68;
        int topTabStartX = x0 + 145;
        for (int i = 0; i < topTabs.length; i++) {
            final String t = topTabs[i];
            String label = t.equals(topTab) ? "§f§l" + t : "§7" + t;
            this.addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> {
                if (t.equals("INSTALLED") && this.client != null) {
                    this.client.setScreen(new Rn1InstalledModsScreen(this));
                    return;
                }
                topTab = t;
                optionsModName = null;
                init();
            }).dimensions(topTabStartX + i * (topTabW + 6), y0 + 8, topTabW, 18).build());
        }

        // Close Button (X)
        this.addDrawableChild(ButtonWidget.builder(Text.literal("§c§l✕"), b -> {
            cfg.save();
            if (this.client != null) this.client.setScreen(this.parent);
        }).dimensions(x0 + winW - 26, y0 + 8, 18, 18).build());

        // Left Sidebar Profiles
        String[] profiles = {"Default", "BoxPvP", "Crystal", "OneBlock"};
        for (int i = 0; i < profiles.length; i++) {
            this.addDrawableChild(ButtonWidget.builder(Text.literal("§7" + profiles[i]), b -> {
                cfg.save();
            }).dimensions(x0 + 8, y0 + 40 + i * 22, sideW - 12, 18).build());
        }

        // Bottom Left Save Button
        this.addDrawableChild(ButtonWidget.builder(Text.literal("§d§lSAVE & CLOSE"), b -> {
            cfg.save();
            if (this.client != null) this.client.setScreen(this.parent);
        }).dimensions(x0 + 8, y0 + winH - 28, sideW - 12, 20).build());

        int contentX = x0 + sideW + 10;

        // OPTIONS Page (Colors, Shadow, Background & Size Scale)
        if (optionsModName != null) {
            this.addDrawableChild(ButtonWidget.builder(Text.literal("§f←"), b -> {
                optionsModName = null;
                init();
            }).dimensions(contentX, y0 + 40, 22, 18).build());

            this.addDrawableChild(ButtonWidget.builder(
                    Text.literal("Text Shadow: " + (cfg.hudTextShadow ? "§a§lON" : "§c§lOFF")), b -> {
                        cfg.hudTextShadow = !cfg.hudTextShadow;
                        cfg.save();
                        b.setMessage(Text.literal("Text Shadow: " + (cfg.hudTextShadow ? "§a§lON" : "§c§lOFF")));
                    }).dimensions(contentX, y0 + 84, 195, 22).build());

            this.addDrawableChild(ButtonWidget.builder(
                    Text.literal("Show Background: " + (cfg.hudShowBackground ? "§a§lON" : "§c§lOFF")), b -> {
                        cfg.hudShowBackground = !cfg.hudShowBackground;
                        cfg.save();
                        b.setMessage(Text.literal("Show Background: " + (cfg.hudShowBackground ? "§a§lON" : "§c§lOFF")));
                    }).dimensions(contentX + 205, y0 + 84, 195, 22).build());

            // HUD Scale Controls (- / Reset / +)
            this.addDrawableChild(ButtonWidget.builder(Text.literal("§c§l-"), b -> {
                cfg.hudScale = Math.max(0.5f, Math.round((cfg.hudScale - 0.1f) * 10f) / 10f);
                cfg.save();
            }).dimensions(contentX, y0 + 132, 32, 20).build());

            this.addDrawableChild(ButtonWidget.builder(Text.literal("§f1.0x"), b -> {
                cfg.hudScale = 1.0f;
                cfg.save();
            }).dimensions(contentX + 38, y0 + 132, 52, 20).build());

            this.addDrawableChild(ButtonWidget.builder(Text.literal("§a§l+"), b -> {
                cfg.hudScale = Math.min(2.5f, Math.round((cfg.hudScale + 0.1f) * 10f) / 10f);
                cfg.save();
            }).dimensions(contentX + 96, y0 + 132, 32, 20).build());

            // Color Presets
            int cx = contentX;
            int cy = y0 + 184;
            for (String hex : COLOR_PRESETS) {
                final String chosen = hex;
                boolean selected = hex.equalsIgnoreCase(cfg.hudTextColor);
                this.addDrawableChild(ButtonWidget.builder(
                        Text.literal(selected ? "§f●" : " "), b -> {
                            cfg.hudTextColor = chosen;
                            cfg.save();
                            init();
                        }).dimensions(cx, cy, 24, 24).build());
                cx += 28;
            }
            return;
        }

        // Category Filter Pills
        String[] filters = {"ALL", "HUD", "PVP", "MECHANIC", "COSMETICS"};
        int fx = contentX;
        for (String f : filters) {
            final String cat = f;
            int fw = Math.max(38, f.length() * 6 + 12);
            String label = f.equals(filter) ? "§d§l" + f : "§7" + f;
            this.addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> {
                filter = cat;
                page = 0;
                init();
            }).dimensions(fx, y0 + 40, fw, 18).build());
            fx += fw + 4;
        }

        List<ModCard> visible = getVisibleCards(cfg);
        int perPage = 6;
        int totalPages = Math.max(1, (int) Math.ceil(visible.size() / (double) perPage));
        if (page >= totalPages) page = totalPages - 1;
        int startIdx = page * perPage;
        int endIdx = Math.min(startIdx + perPage, visible.size());

        // Pagination buttons (< >)
        this.addDrawableChild(ButtonWidget.builder(Text.literal("§7<"), b -> {
            if (page > 0) {
                page--;
                init();
            }
        }).dimensions(x0 + winW - 56, y0 + 40, 20, 18).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("§7>"), b -> {
            if (page < totalPages - 1) {
                page++;
                init();
            }
        }).dimensions(x0 + winW - 32, y0 + 40, 20, 18).build());

        int gridX = contentX;
        int gridY = y0 + 66;
        int gridW = winW - sideW - 18;
        int cols = 3;
        int gap = 8;
        int cardW = (gridW - gap * (cols - 1)) / cols;
        int cardH = 98;

        for (int i = startIdx; i < endIdx; i++) {
            ModCard card = visible.get(i);
            int slot = i - startIdx;
            int col = slot % cols;
            int row = slot / cols;
            int cx = gridX + col * (cardW + gap);
            int cy = gridY + row * (cardH + gap);

            // OPTIONS button
            this.addDrawableChild(ButtonWidget.builder(Text.literal("§7OPTIONS"), b -> {
                optionsModName = card.name;
                init();
            }).dimensions(cx + 6, cy + cardH - 46, cardW - 12, 17).build());

            // ENABLED / DISABLED toggle
            boolean enabled = card.getter.getAsBoolean();
            String btnText = enabled ? "§a§lENABLED" : "§c§lDISABLED";
            this.addDrawableChild(ButtonWidget.builder(Text.literal(btnText), b -> {
                boolean next = !card.getter.getAsBoolean();
                card.setter.accept(next);
                cfg.save();
                b.setMessage(Text.literal(next ? "§a§lENABLED" : "§c§lDISABLED"));
            }).dimensions(cx + 6, cy + cardH - 25, cardW - 12, 19).build());
        }
    }

    private List<ModCard> getVisibleCards(LocalCosmeticsConfig cfg) {
        List<ModCard> allCards = new ArrayList<>();
        // HUD Mods
        allCards.add(new ModCard("FPS Counter", "HUD", "FPS", () -> cfg.showFps, v -> cfg.showFps = v));
        allCards.add(new ModCard("Ping Counter", "HUD", "PING", () -> cfg.showPing, v -> cfg.showPing = v));
        allCards.add(new ModCard("Coordinates", "HUD", "XYZ", () -> cfg.showCoords, v -> cfg.showCoords = v));
        allCards.add(new ModCard("Day Counter", "HUD", "DAY", () -> cfg.showDayCounter, v -> cfg.showDayCounter = v));
        allCards.add(new ModCard("Armor Status", "HUD", "ARMOR", () -> cfg.showArmor, v -> cfg.showArmor = v));
        allCards.add(new ModCard("Keystrokes", "HUD", "KEYS", () -> cfg.showKeystrokes, v -> cfg.showKeystrokes = v));
        allCards.add(new ModCard("Toggle Sprint", "HUD", "SPRINT", () -> cfg.showSprint, v -> cfg.showSprint = v));
        allCards.add(new ModCard("Totem Counter", "HUD", "TOTEM", () -> cfg.showTotem, v -> cfg.showTotem = v));
        allCards.add(new ModCard("CPS Counter", "HUD", "CPS", () -> cfg.showCps, v -> cfg.showCps = v));
        allCards.add(new ModCard("Direction HUD", "HUD", "DIR", () -> cfg.showCompass, v -> cfg.showCompass = v));
        allCards.add(new ModCard("Potion Effects", "HUD", "POT", () -> cfg.showPotions, v -> cfg.showPotions = v));
        allCards.add(new ModCard("Crosshair", "HUD", "+", () -> cfg.showCrosshair, v -> cfg.showCrosshair = v));

        // Mechanic / PvP Mods
        allCards.add(new ModCard("Freelook (Alt)", "MECHANIC", "LOOK", () -> cfg.freelook, v -> cfg.freelook = v));
        allCards.add(new ModCard("Fullbright (G)", "PVP", "LIGHT", () -> cfg.fullbright, v -> cfg.fullbright = v));
        allCards.add(new ModCard("Low Fire", "PVP", "FIRE", () -> cfg.lowFire, v -> cfg.lowFire = v));
        allCards.add(new ModCard("Smooth Zoom", "MECHANIC", "ZOOM", () -> cfg.zoomEnabled, v -> cfg.zoomEnabled = v));
        allCards.add(new ModCard("Streamer Mode", "MECHANIC", "LIVE", () -> cfg.streamerMode, v -> cfg.streamerMode = v));

        // Cosmetics
        allCards.add(new ModCard("Local Cape", "COSMETICS", "CAPE", () -> cfg.capeEnabled, v -> cfg.capeEnabled = v));
        allCards.add(new ModCard("Wings", "COSMETICS", "WING", () -> cfg.wingsEnabled, v -> cfg.wingsEnabled = v));
        allCards.add(new ModCard("Scarf", "COSMETICS", "SCARF", () -> cfg.scarfEnabled, v -> cfg.scarfEnabled = v));
        allCards.add(new ModCard("Halo", "COSMETICS", "HALO", () -> cfg.haloEnabled, v -> cfg.haloEnabled = v));

        List<ModCard> visible = new ArrayList<>();
        for (ModCard c : allCards) {
            if (filter.equals("ALL") || c.category.equals(filter)) {
                visible.add(c);
            }
        }
        return visible;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x9905050A);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        LocalCosmeticsConfig cfg = LocalCosmeticsConfig.get();
        int winW = Math.min(540, this.width - 24);
        int winH = Math.min(310, this.height - 24);
        int x0 = (this.width - winW) / 2;
        int y0 = (this.height - winH) / 2;
        int sideW = 95;
        int contentX = x0 + sideW + 10;

        context.fill(x0, y0, x0 + winW, y0 + winH, 0xE6111119);
        context.fill(x0, y0, x0 + winW, y0 + 2, 0xFFA855F7);
        context.fill(x0, y0 + 2, x0 + winW, y0 + 33, 0xFF181824);
        context.drawTextWithShadow(this.textRenderer, "§d§lRN1 §f§lCLIENT", x0 + 12, y0 + 13, 0xFFFFFFFF);
        context.fill(x0, y0 + 33, x0 + sideW, y0 + winH, 0xFF14141F);
        context.fill(x0 + sideW, y0 + 33, x0 + sideW + 1, y0 + winH, 0xFF2B2B3D);

        if (optionsModName != null) {
            context.drawTextWithShadow(this.textRenderer, "§f§l" + optionsModName, contentX + 28, y0 + 45, 0xFFFFFFFF);
            context.drawTextWithShadow(this.textRenderer, "§7Customize HUD size, style, and color.", contentX, y0 + 66, 0xFFFFFFFF);

            context.drawTextWithShadow(this.textRenderer, "§7HUD SIZE (SCALE): §d§l" + String.format("%.1fx", cfg.hudScale), contentX, y0 + 118, 0xFFFFFFFF);
            context.drawTextWithShadow(this.textRenderer, "§7TEXT COLOR:", contentX, y0 + 170, 0xFFFFFFFF);

            int currentColor = cfg.parseColor(cfg.hudTextColor, 0xFFA855F7);
            context.fill(contentX + 240, y0 + 184, contentX + 264, y0 + 208, 0xFFFFFFFF);
            context.fill(contentX + 241, y0 + 185, contentX + 263, y0 + 207, currentColor);
            context.drawTextWithShadow(this.textRenderer, "§f" + cfg.hudTextColor, contentX + 270, y0 + 192, 0xFFFFFFFF);

            int cx = contentX;
            int cy = y0 + 184;
            for (String hex : COLOR_PRESETS) {
                int col = cfg.parseColor(hex, 0xFFA855F7);
                context.fill(cx + 1, cy + 1, cx + 23, cy + 23, col);
                cx += 28;
            }
            super.render(context, mouseX, mouseY, delta);
            return;
        }

        List<ModCard> visible = getVisibleCards(cfg);
        int perPage = 6;
        int totalPages = Math.max(1, (int) Math.ceil(visible.size() / (double) perPage));
        int startIdx = page * perPage;
        int endIdx = Math.min(startIdx + perPage, visible.size());

        // Page indicator
        context.drawTextWithShadow(this.textRenderer, "§7" + (page + 1) + "/" + totalPages, x0 + winW - 84, y0 + 45, 0xFFFFFFFF);

        int gridX = contentX;
        int gridY = y0 + 66;
        int gridW = winW - sideW - 18;
        int cols = 3;
        int gap = 8;
        int cardW = (gridW - gap * (cols - 1)) / cols;
        int cardH = 98;

        for (int i = startIdx; i < endIdx; i++) {
            ModCard card = visible.get(i);
            int slot = i - startIdx;
            int col = slot % cols;
            int row = slot / cols;
            int cx = gridX + col * (cardW + gap);
            int cy = gridY + row * (cardH + gap);

            boolean enabled = card.getter.getAsBoolean();
            int accent = enabled ? 0xFF10B981 : 0xFFE11D48;

            context.fill(cx, cy, cx + cardW, cy + cardH, 0xFF1A1A28);
            context.fill(cx, cy + cardH - 2, cx + cardW, cy + cardH, accent);

            int bx = cx + cardW / 2 - 22;
            int by = cy + 10;
            context.fill(bx, by, bx + 44, by + 20, 0xFF26263A);
            context.drawCenteredTextWithShadow(this.textRenderer, "§d§l" + card.badge, cx + cardW / 2, by + 6, 0xFFFFFFFF);
            context.drawCenteredTextWithShadow(this.textRenderer, "§f" + card.name, cx + cardW / 2, cy + 36, 0xFFFFFFFF);
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
