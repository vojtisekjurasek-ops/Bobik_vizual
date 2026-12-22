package dev.visual;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class Config {
    public static final String[] MODULES = {"Info", "Coords", "Keystrokes", "Armor", "Effects", "Spotify", "Zoom"};
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("donutvisual.properties");
    private static final Properties P = new Properties();

    public static void load() {
        if (!Files.exists(FILE)) return;
        try (Reader r = Files.newBufferedReader(FILE)) { P.load(r); }
        catch (IOException e) { System.err.println("[DonutVisual] config: " + e); }
    }

    public static boolean on(String module) {
        return Boolean.parseBoolean(P.getProperty(module, "true"));
    }

    public static void toggle(String module) {
        P.setProperty(module, String.valueOf(!on(module)));
        try (Writer w = Files.newBufferedWriter(FILE)) { P.store(w, "Donut Visual"); }
        catch (IOException e) { System.err.println("[DonutVisual] config: " + e); }
    }
}
