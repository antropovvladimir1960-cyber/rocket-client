package com.rocket.client;

import net.minecraft.client.Minecraft;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;

public final class RocketConfig {
    private static final Properties DATA = new Properties();
    private static Path path() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("config/rocket-client.properties");
    }

    public static void load() {
        Path p = path();
        try {
            if (Files.exists(p)) {
                try (InputStream in = Files.newInputStream(p)) { DATA.load(in); }
            }
            for (RocketModule m : RocketRegistry.all()) {
                m.enabled = Boolean.parseBoolean(DATA.getProperty(m.id + ".enabled", "false"));
                m.intensity = parseDouble(DATA.getProperty(m.id + ".intensity", "1.0"), 1.0);
                m.color = parseInt(DATA.getProperty(m.id + ".color", "A78BFA"), 0xA78BFA);
                m.keybind = DATA.getProperty(m.id + ".keybind", "NONE");
            }
        } catch (Exception e) {
            System.err.println("[ROCKET] Config load failed: " + e.getMessage());
        }
    }

    public static void save() {
        try {
            for (RocketModule m : RocketRegistry.all()) {
                DATA.setProperty(m.id + ".enabled", Boolean.toString(m.enabled));
                DATA.setProperty(m.id + ".intensity", Double.toString(m.intensity));
                DATA.setProperty(m.id + ".color", String.format("%06X", m.color & 0xFFFFFF));
                DATA.setProperty(m.id + ".keybind", m.keybind);
            }
            Files.createDirectories(path().getParent());
            try (OutputStream out = Files.newOutputStream(path())) {
                DATA.store(out, "ROCKET CLIENT settings");
            }
        } catch (Exception e) {
            System.err.println("[ROCKET] Config save failed: " + e.getMessage());
        }
    }

    private static double parseDouble(String s, double fallback) {
        try { return Math.max(0, Math.min(5, Double.parseDouble(s))); }
        catch (Exception e) { return fallback; }
    }
    private static int parseInt(String s, int fallback) {
        try { return Integer.parseInt(s, 16) & 0xFFFFFF; }
        catch (Exception e) { return fallback; }
    }
}
