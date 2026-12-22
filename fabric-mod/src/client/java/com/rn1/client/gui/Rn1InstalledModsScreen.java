package com.rn1.client.gui;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.metadata.ModMetadata;
import net.fabricmc.loader.api.metadata.Person;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class Rn1InstalledModsScreen extends Screen {
    private final Screen parent;
    private final List<ModContainer> mods = new ArrayList<>();
    private int selectedIndex = 0;
    private int page = 0;
    private static final int PER_PAGE = 6;

    public Rn1InstalledModsScreen(Screen parent) {
        super(Text.literal("Installed Mods"));
        this.parent = parent;
        this.mods.addAll(FabricLoader.getInstance().getAllMods());
        this.mods.sort(Comparator.comparing(m -> m.getMetadata().getName().toLowerCase()));
    }

    @Override
    protected void init() {
        this.clearChildren();
        int leftW = this.width / 2 - 14;
        int startY = 48;
        int itemH = 28;

        int start = page * PER_PAGE;
        int end = Math.min(start + PER_PAGE, mods.size());

        for (int i = start; i < end; i++) {
            final int idx = i;
            ModMetadata meta = mods.get(i).getMetadata();
            String label = (idx == selectedIndex ? "§d▸ " : "§f") + meta.getName();
            this.addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> {
                selectedIndex = idx;
                init();
            }).dimensions(10, startY + (i - start) * (itemH + 4), leftW, itemH).build());
        }

        // Pagination buttons
        int navY = startY + PER_PAGE * (itemH + 4) + 2;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("§7< Prev"), b -> {
            if (page > 0) {
                page--;
                init();
            }
        }).dimensions(10, navY, 64, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("§7Next >"), b -> {
            if ((page + 1) * PER_PAGE < mods.size()) {
                page++;
                init();
            }
        }).dimensions(leftW - 54, navY, 64, 20).build());

        // Bottom Buttons (Open Mods Folder & Done)
        int btnW = (this.width - 30) / 2;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("§fOpen Mods Folder"), b -> {
            Path modsDir = FabricLoader.getInstance().getGameDir().resolve("mods");
            Util.getOperatingSystem().open(modsDir.toFile());
        }).dimensions(10, this.height - 28, btnW, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("§fDone"), b -> {
            if (this.client != null) this.client.setScreen(this.parent);
        }).dimensions(20 + btnW, this.height - 28, btnW, 20).build());
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0xCC0B0813);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int leftW = this.width / 2 - 14;
        int rightX = leftW + 20;
        int rightW = this.width - rightX - 10;

        // Top Header
        context.fill(0, 0, this.width, 40, 0xEE141020);
        context.fill(0, 40, this.width, 41, 0xFFA855F7);
        context.drawCenteredTextWithShadow(this.textRenderer, "§d§lRN1 §f— Installed Mods", this.width / 2, 10, 0xFFFFFFFF);
        context.drawTextWithShadow(this.textRenderer, "§7Showing " + mods.size() + " mods", 12, 26, 0xFFFFFFFF);

        // Right Details Panel
        context.fill(rightX, 48, rightX + rightW, this.height - 36, 0xDD14141F);
        context.fill(rightX, 48, rightX + rightW, 50, 0xFFA855F7);

        if (!mods.isEmpty() && selectedIndex >= 0 && selectedIndex < mods.size()) {
            ModMetadata meta = mods.get(selectedIndex).getMetadata();
            int tx = rightX + 10;
            int ty = 58;

            context.drawTextWithShadow(this.textRenderer, "§d§l" + meta.getName(), tx, ty, 0xFFFFFFFF);
            context.drawTextWithShadow(this.textRenderer, "§7v" + meta.getVersion().getFriendlyString(), tx, ty + 14, 0xFFFFFFFF);

            String authors = meta.getAuthors().stream()
                    .map(Person::getName)
                    .collect(Collectors.joining(", "));
            if (!authors.isEmpty()) {
                context.drawTextWithShadow(this.textRenderer, "§7By: §f" + authors, tx, ty + 28, 0xFFFFFFFF);
            }

            context.drawTextWithShadow(this.textRenderer, "§7ID: §f" + meta.getId(), tx, ty + 42, 0xFFFFFFFF);

            String desc = meta.getDescription();
            if (desc == null || desc.isBlank()) desc = "No description provided.";
            context.drawWrappedTextWithShadow(this.textRenderer, Text.literal("§f" + desc), tx, ty + 62, rightW - 20, 0xFFFFFFFF);
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
