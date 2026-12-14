package com.example.smartphone.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

/** Plain Gson POJO in the config dir (Gson is already on Minecraft's classpath). */
public final class PhoneSettings {
    public int caseColor = 0xFFE9548F;   // the pink from the video
    public boolean sounds = true;        // chime on incoming message
    public boolean time24 = false;       // status-bar clock format

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static PhoneSettings instance = new PhoneSettings();

    public static PhoneSettings get() { return instance; }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("smartphone.json");
    }

    public static void load() {
        try {
            if (Files.exists(file())) {
                PhoneSettings s = GSON.fromJson(Files.readString(file()), PhoneSettings.class);
                if (s != null) instance = s;
            }
        } catch (Exception e) {
            System.err.println("[smartphone] could not read settings: " + e);
        }
    }

    public static void save() {
        try { Files.writeString(file(), GSON.toJson(instance)); }
        catch (Exception e) { System.err.println("[smartphone] could not save settings: " + e); }
    }
}
