package akira.tier;

import java.io.InputStream;
import java.nio.file.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class AkiraTier implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Config.load();
        KeyMapping menu = KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.akiratier.menu", GLFW.GLFW_KEY_K, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.consumeClick()) mc.setScreen(new MenuScreen());
        });
        ClientLifecycleEvents.CLIENT_STARTED.register(AkiraTier::createIconFolder);
    }

    // Cria resourcepacks/icones com o PNG de cada modo (pode trocar os desenhos)
    private static void createIconFolder(Minecraft mc) {
        try {
            Path root = mc.gameDirectory.toPath().resolve("resourcepacks").resolve("icones");
            Path icons = root.resolve("assets/akiratier/textures/font");
            Path fonts = root.resolve("assets/minecraft/font");
            Files.createDirectories(icons);
            Files.createDirectories(fonts);
            StringBuilder json = new StringBuilder("{\"providers\":[");
            for (int i = 0; i < Tag.MODES.length; i++) {
                String file = Tag.MODES[i].toLowerCase(java.util.Locale.ROOT) + ".png";
                Path target = icons.resolve(file);
                if (!Files.exists(target)) {
                    try (InputStream in = mc.getResourceManager().open(Identifier.parse(Tag.TEXTURES[i]))) {
                        Files.copy(in, target);
                    }
                }
                if (i > 0) json.append(',');
                json.append("{\"type\":\"bitmap\",\"file\":\"akiratier:font/").append(file)
                        .append("\",\"height\":9,\"ascent\":8,\"chars\":[\"").append((char) (0xE700 + i)).append("\"]}");
            }
            Files.writeString(fonts.resolve("default.json"), json.append("]}").toString());
            Files.writeString(root.resolve("pack.mcmeta"),
                    "{\"pack\":{\"description\":\"Icones - Akira_yr\",\"min_format\":75,\"max_format\":75}}");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
