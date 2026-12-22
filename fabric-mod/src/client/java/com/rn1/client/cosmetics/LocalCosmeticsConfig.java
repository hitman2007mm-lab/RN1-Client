package com.rn1.client.cosmetics;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;

public class LocalCosmeticsConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File FILE = new File(FabricLoader.getInstance().getGameDir().toFile(), "rn1-cosmetics/cosmetics.json");
    private static LocalCosmeticsConfig INSTANCE = new LocalCosmeticsConfig();

    public boolean capeEnabled = true;
    public String capeStyle = "rn1_dark";
    public boolean wingsEnabled = true;
    public String wingsStyle = "dragon_purple";
    public boolean scarfEnabled = true;
    public String scarfColor = "#a855f7";
    public boolean haloEnabled = false;
    public String haloColor = "#a855f7";

    // HUD Core
    public boolean showFps = true;
    public boolean showKeystrokes = true;
    public boolean showSprint = true;
    public boolean showPing = true;
    public boolean showArmor = true;
    public boolean showTotem = true;

    // Lunar-style Extra Mods
    public boolean showCoords = false;
    public boolean showDayCounter = false;
    public boolean showCrosshair = true;
    public boolean showCps = false;
    public boolean showPotions = false;
    public boolean showCompass = false;
    public boolean freelook = false;

    // Utility & Streamer
    public boolean fullbright = false;
    public boolean lowFire = true;
    public boolean zoomEnabled = true;
    public boolean streamerMode = false;

    // HUD Styling & Size
    public String hudTextColor = "#A855F7";
    public boolean hudTextShadow = true;
    public boolean hudShowBackground = true;
    public float hudScale = 1.0f;

    public static LocalCosmeticsConfig get() {
        return INSTANCE;
    }

    public static void load() {
        try {
            if (FILE.exists()) {
                try (FileReader reader = new FileReader(FILE)) {
                    LocalCosmeticsConfig loaded = GSON.fromJson(reader, LocalCosmeticsConfig.class);
                    if (loaded != null) INSTANCE = loaded;
                }
            } else {
                INSTANCE.save();
            }
        } catch (Exception ignored) {}
    }

    public void save() {
        try {
            File parent = FILE.getParentFile();
            if (parent != null && !parent.exists()) parent.mkdirs();
            try (FileWriter writer = new FileWriter(FILE)) {
                GSON.toJson(this, writer);
            }
        } catch (Exception ignored) {}
    }

    public int parseColor(String hex, int fallback) {
        if (hex == null || hex.isBlank()) {
            return fallback;
        }
        try {
            String clean = hex.trim();
            if (clean.startsWith("#")) {
                clean = clean.substring(1);
            }
            if (clean.length() == 6) {
                return 0xFF000000 | Integer.parseInt(clean, 16);
            }
            if (clean.length() == 8) {
                return (int) Long.parseLong(clean, 16);
            }
        } catch (NumberFormatException ignored) {
        }
        return fallback;
    }
}
