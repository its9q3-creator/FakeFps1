package com.fakefps;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class FakeFpsConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("fakefps.json");

    public boolean enabled = true;
    public int min = 400;
    public int max = 600;

    public static FakeFpsConfig load() {
        try {
            if (Files.exists(PATH)) {
                FakeFpsConfig c = GSON.fromJson(Files.readString(PATH), FakeFpsConfig.class);
                if (c != null) return c;
            }
        } catch (Exception ignored) {}
        FakeFpsConfig c = new FakeFpsConfig();
        c.save();
        return c;
    }

    public void save() {
        try {
            Files.writeString(PATH, GSON.toJson(this));
        } catch (IOException ignored) {}
    }
  }
