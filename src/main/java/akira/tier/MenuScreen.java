package akira.tier;

import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
    private static final String[] SIDES = {"Esquerda", "Direita", "Os dois"};

    public MenuScreen() {
        super(Component.literal("Akira Tier - feito por Akira_yr"));
    }

    @Override
    protected void init() {
        option(0, () -> "Modo: " + Tag.MODES[Config.mode], () -> Config.mode = (Config.mode + 1) % Tag.MODES.length);
        option(1, () -> "Tier: " + Tag.TIERS[Config.tier], () -> Config.tier = (Config.tier + 1) % Tag.TIERS.length);
        option(2, () -> "Lado: " + SIDES[Config.side], () -> Config.side = (Config.side + 1) % 3);
        option(3, () -> "Tag: " + (Config.on ? "ligada" : "desligada"), () -> Config.on = !Config.on);
        option(4, () -> "Fechar", this::onClose);
    }

    private void option(int row, Supplier<String> label, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label.get()), b -> {
            action.run();
            Config.save();
            b.setMessage(Component.literal(label.get()));
        }).bounds(width / 2 - 100, height / 4 + row * 24, 200, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, title, width / 2, height / 4 - 36, 0xFFFFFFFF);
        if (minecraft.player != null) {
            g.drawCenteredString(font, Tag.wrap(minecraft.player.getName()), width / 2, height / 4 - 18, 0xFFFFFFFF);
        }
    }
}
