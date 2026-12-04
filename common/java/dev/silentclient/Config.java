package dev.silentclient;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;

public final class Config {
    private Config() {}
    public static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("silentclient");
    public static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static <T> T read(String file, Type type) {
        Path p = DIR.resolve(file);
        if (!Files.exists(p)) return null;
        try (Reader r = Files.newBufferedReader(p)) { return GSON.fromJson(r, type); }
        catch (Throwable t) { SilentClient.LOG.warn("Could not read {}", file, t); return null; }
    }

    public static void write(String file, Object o) {
        try {
            Files.createDirectories(DIR);
            try (Writer w = Files.newBufferedWriter(DIR.resolve(file))) { GSON.toJson(o, w); }
        } catch (Throwable t) { SilentClient.LOG.warn("Could not write {}", file, t); }
    }

    public static void load() {
        Type t = new TypeToken<Map<String, Map<String, Object>>>() {}.getType();
        Map<String, Map<String, Object>> root = read("config.json", t);
        if (root == null) return;
        for (Feature f : ModuleManager.ALL) {
            Map<String, Object> m = root.get(f.name);
            if (m == null) continue;
            if (Boolean.TRUE.equals(m.get("enabled"))) f.enabled = true; // onEnable runs on first tick
            if (m.get("settings") instanceof Map<?, ?> sm)
                for (Settings.Setting s : f.settings) if (sm.containsKey(s.name)) s.load(sm.get(s.name));
        }
    }

    public static void save() {
        Map<String, Object> root = new LinkedHashMap<>();
        for (Feature f : ModuleManager.ALL) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("enabled", f.enabled);
            Map<String, Object> sm = new LinkedHashMap<>();
            for (Settings.Setting s : f.settings) { Object v = s.save(); if (v != null) sm.put(s.name, v); }
            m.put("settings", sm);
            root.put(f.name, m);
        }
        write("config.json", root);
    }
}
