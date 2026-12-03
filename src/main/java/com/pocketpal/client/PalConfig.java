package com.pocketpal.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;

/** Settings in .minecraft/config/pocketpal.json (saved when you press a Pocket Pal key). */
public final class PalConfig {
    /** Which pet (see PetType for the list). */
    public String pet = "ALLAY";
    /** Your pet's name tag. Leave empty for no name. */
    public String name = "Buddy";
    /** Baby version when the pet has one. */
    public boolean baby = true;
    public boolean visible = true;
    /** Pet makes its normal mob sounds (only you hear them). */
    public boolean sounds = false;
    /** Little hearts and sparkles. */
    public boolean particles = true;
    /** Chosen look for each pet, e.g. "CAT": "siamese". */
    public Map<String, String> skins = new HashMap<>();

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static PalConfig instance = new PalConfig();

    public static PalConfig get() {
        return instance;
    }

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("pocketpal.json");
    }

    public static void load() {
        Path path = path();
        if (Files.exists(path)) {
            try (Reader reader = Files.newBufferedReader(path)) {
                PalConfig loaded = GSON.fromJson(reader, PalConfig.class);
                if (loaded != null) instance = loaded;
            } catch (Exception e) {
                PocketPalClient.LOGGER.warn("Could not read pocketpal.json, using defaults", e);
            }
        }
        if (instance.name == null) instance.name = "";
        if (instance.skins == null) instance.skins = new HashMap<>();
        save();
    }

    public static void save() {
        Path path = path();
        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path)) {
                GSON.toJson(instance, writer);
            }
        } catch (IOException e) {
            PocketPalClient.LOGGER.warn("Could not write pocketpal.json", e);
        }
    }
}
