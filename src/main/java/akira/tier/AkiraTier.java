package akira.tier;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class AkiraTier implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Config.load();
        KeyMapping menu = KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.akiratier.menu", GLFW.GLFW_KEY_K, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.consumeClick()) mc.setScreen(new MenuScreen());
            Net.tick(mc);
        });
    }
}
