package akira.tier;

import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public class Config {
    // lado 0 = esquerdo, lado 1 = direito; cada item e modo * 10 + tier
    public static final int MAX = 3;
    @SuppressWarnings("unchecked")
    public static final List<Integer>[] sides = new List[] {new ArrayList<Integer>(), new ArrayList<Integer>()};
    public static boolean share = true, others = true;
    public static String key = "";
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("akiratier.properties");

    public static void load() {
        Properties p = new Properties();
        if (Files.exists(FILE)) {
            try (InputStream in = Files.newInputStream(FILE)) {
                p.load(in);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        for (int s = 0; s < 2; s++) {
            sides[s].clear();
            String saved = p.getProperty("tags" + s);
            if (saved == null) {
                // formato antigo (1.3)
                if (Boolean.parseBoolean(p.getProperty("on" + s, String.valueOf(s == 0)))) {
                    saved = String.valueOf(number(p, "mode" + s, s) * 10 + number(p, "tier" + s, s == 0 ? 8 : 5));
                } else {
                    saved = "";
                }
            }
            for (String part : saved.split(",")) {
                try {
                    int code = Integer.parseInt(part.trim());
                    if (code >= 0 && code < Tag.MODES.length * 10 && sides[s].size() < MAX) sides[s].add(code);
                } catch (NumberFormatException ignored) {
                }
            }
        }
        share = Boolean.parseBoolean(p.getProperty("share", "true"));
        others = Boolean.parseBoolean(p.getProperty("others", "true"));
        key = p.getProperty("key", "");
        if (!key.matches("[0-9a-f]{64}")) {
            byte[] bytes = new byte[32];
            new java.security.SecureRandom().nextBytes(bytes);
            key = java.util.HexFormat.of().formatHex(bytes);
            save();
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
        for (int s = 0; s < 2; s++) p.setProperty("tags" + s, join(sides[s]));
        p.setProperty("share", String.valueOf(share));
        p.setProperty("others", String.valueOf(others));
        p.setProperty("key", key);
        try (OutputStream out = Files.newOutputStream(FILE)) {
            p.store(out, "Akira Tier");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static String join(List<Integer> list) {
        StringBuilder out = new StringBuilder();
        for (int code : list) out.append(out.length() == 0 ? "" : ",").append(code);
        return out.toString();
    }
}
