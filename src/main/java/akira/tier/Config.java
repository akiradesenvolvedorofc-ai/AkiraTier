package akira.tier;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public class Config {
    public static int mode = 0, tier = 8, side = 0;
    public static boolean on = true;
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("akiratier.properties");

    public static void load() {
        if (!Files.exists(FILE)) return;
        try (InputStream in = Files.newInputStream(FILE)) {
            Properties p = new Properties();
            p.load(in);
            mode = Math.floorMod(Integer.parseInt(p.getProperty("mode", "0")), Tag.MODES.length);
            tier = Math.floorMod(Integer.parseInt(p.getProperty("tier", "8")), Tag.TIERS.length);
            side = Math.floorMod(Integer.parseInt(p.getProperty("side", "0")), 3);
            on = Boolean.parseBoolean(p.getProperty("on", "true"));
        } catch (IOException | NumberFormatException e) {
            e.printStackTrace();
        }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("mode", String.valueOf(mode));
        p.setProperty("tier", String.valueOf(tier));
        p.setProperty("side", String.valueOf(side));
        p.setProperty("on", String.valueOf(on));
        try (OutputStream out = Files.newOutputStream(FILE)) {
            p.store(out, "Akira Tier");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
