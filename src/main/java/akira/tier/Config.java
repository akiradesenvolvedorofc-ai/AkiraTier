package akira.tier;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public class Config {
    // lado 0 = esquerdo, lado 1 = direito
    public static final int[] mode = {0, 1};
    public static final int[] tier = {8, 5};
    public static final boolean[] on = {true, false};
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("akiratier.properties");

    public static int code(int side) {
        return on[side] ? mode[side] * 10 + tier[side] : -1;
    }

    public static void load() {
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(FILE)) {
            p.load(in);
        } catch (IOException e) {
            e.printStackTrace();
        }
        for (int s = 0; s < 2; s++) {
            mode[s] = Math.floorMod(number(p, "mode" + s, mode[s]), Tag.MODES.length);
            tier[s] = Math.floorMod(number(p, "tier" + s, tier[s]), Tag.TIERS.length);
            on[s] = Boolean.parseBoolean(p.getProperty("on" + s, String.valueOf(on[s])));
        }
    }

    private static int number(Properties p, String name, int fallback) {
        try {
            return Integer.parseInt(p.getProperty(name, String.valueOf(fallback)));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    public static void save() {
        Properties p = new Properties();
        for (int s = 0; s < 2; s++) {
            p.setProperty("mode" + s, String.valueOf(mode[s]));
            p.setProperty("tier" + s, String.valueOf(tier[s]));
            p.setProperty("on" + s, String.valueOf(on[s]));
        }
        try (OutputStream out = Files.newOutputStream(FILE)) {
            p.store(out, "Akira Tier");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
