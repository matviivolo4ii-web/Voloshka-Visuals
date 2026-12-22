package com.voloshka.visuals.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.stream.Stream;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.voloshka.visuals.modules.Module;
import com.voloshka.visuals.modules.ModuleManager;
import com.voloshka.visuals.modules.Setting;
import com.voloshka.visuals.modules.hud.HudModule;
import com.voloshka.visuals.notification.Notifications;

public final class ConfigManager {
    private static final Logger LOG = LoggerFactory.getLogger("voloshka");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("voloshka");
    private static final Path PROFILES = DIR.resolve("profiles");
    private static String current = "default";
    private static long dirtySince = -1;

    public static String current() { return current; }

    private static Path file(String name) { return PROFILES.resolve(name + ".json"); }

    public static boolean validName(String n) { return n.matches("[A-Za-z0-9_\\- ]{1,24}") && !n.isBlank(); }

    public static void init() {
        try {
            Files.createDirectories(PROFILES);
            Path active = DIR.resolve("active.txt");
            if (Files.exists(active)) {
                String n = Files.readString(active).trim();
                if (validName(n)) current = n;
            }
        } catch (IOException e) {
            LOG.error("Cannot prepare config folder", e);
        }
        if (Files.exists(file(current))) load(current); else save();
    }

    public static List<String> list() {
        try (Stream<Path> s = Files.list(PROFILES)) {
            return s.map(p -> p.getFileName().toString()).filter(n -> n.endsWith(".json"))
                    .map(n -> n.substring(0, n.length() - 5)).sorted().toList();
        } catch (IOException e) {
            LOG.error("Cannot list profiles", e);
            return List.of(current);
        }
    }

    public static void markDirty() { if (dirtySince < 0) dirtySince = System.currentTimeMillis(); }

    public static void tick() {
        if (dirtySince >= 0 && System.currentTimeMillis() - dirtySince > 1500) save();
    }

    public static void save() {
        dirtySince = -1;
        JsonObject root = new JsonObject();
        for (Module m : ModuleManager.ALL) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.isEnabled());
            o.addProperty("key", m.key);
            JsonObject s = new JsonObject();
            for (Setting st : m.settings) s.add(st.name, st.save());
            o.add("settings", s);
            if (m instanceof HudModule h) {
                o.addProperty("x", h.x);
                o.addProperty("y", h.y);
            }
            root.add(m.name, o);
        }
        try {
            Files.writeString(file(current), GSON.toJson(root), StandardCharsets.UTF_8);
            Files.writeString(DIR.resolve("active.txt"), current);
        } catch (IOException e) {
            LOG.error("Cannot save config", e);
        }
    }

    public static void load(String name) {
        try {
            JsonObject root = JsonParser.parseString(Files.readString(file(name))).getAsJsonObject();
            resetModules();
            current = name;
            for (Module m : ModuleManager.ALL) {
                if (!root.has(m.name)) continue;
                JsonObject o = root.getAsJsonObject(m.name);
                if (o.has("enabled")) m.setEnabled(o.get("enabled").getAsBoolean());
                if (o.has("key")) m.key = o.get("key").getAsInt();
                JsonObject s = o.has("settings") ? o.getAsJsonObject("settings") : new JsonObject();
                for (Setting st : m.settings) if (s.has(st.name)) st.load(s.get(st.name));
                if (m instanceof HudModule h && o.has("x") && o.has("y")) {
                    h.x = o.get("x").getAsFloat();
                    h.y = o.get("y").getAsFloat();
                }
            }
            Files.writeString(DIR.resolve("active.txt"), current);
            Notifications.push("Configuration Loaded", current, true);
        } catch (IOException | RuntimeException e) {
            LOG.error("Cannot load profile {}", name, e);
            Notifications.push("Load failed", name, false);
        }
    }

    private static void resetModules() {
        for (Module m : ModuleManager.ALL) {
            m.reset();
            if (m instanceof HudModule h) h.resetPosition();
        }
    }

    public static void resetAll() {
        resetModules();
        save();
        Notifications.push("Configuration Saved", "Defaults restored", true);
    }

    public static void create(String name) {
        if (!validName(name) || Files.exists(file(name))) return;
        save();
        current = name;
        save();
        Notifications.push("Configuration Saved", name, true);
    }

    public static void rename(String name) {
        if (!validName(name) || Files.exists(file(name))) return;
        save();
        try {
            Files.move(file(current), file(name), StandardCopyOption.ATOMIC_MOVE);
            current = name;
            save();
        } catch (IOException e) {
            LOG.error("Cannot rename profile", e);
        }
    }

    public static void delete(String name) {
        if (list().size() <= 1) return;
        try {
            Files.deleteIfExists(file(name));
            if (name.equals(current)) load(list().get(0));
        } catch (IOException e) {
            LOG.error("Cannot delete profile", e);
        }
    }
}
