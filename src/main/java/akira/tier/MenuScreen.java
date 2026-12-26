package akira.tier;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
    private static final int W = 300, H = 214;
    private long opened = 0;
    private final int[] editing = {-1, -1};
    private final int[] pick = {8, 5};
    private int left, top;

    public MenuScreen() {
        super(Component.literal("AKIRA TIER"));
    }

    @Override
    protected void init() {
        if (opened == 0) opened = System.currentTimeMillis();
        left = (width - W) / 2;
        top = (height - H) / 2;
        for (int side = 0; side < 2; side++) card(side, left + 10 + side * 144);
        int y = top + H - 22;
        add(left + 10, y, 112, 16, () -> "Compartilhar: " + (Config.share ? "ON" : "OFF"), () -> Config.share, () -> Config.share = !Config.share);
        add(left + 126, y, 100, 16, () -> "Ver outros: " + (Config.others ? "ON" : "OFF"), () -> Config.others, () -> Config.others = !Config.others);
        add(left + 230, y, 60, 16, () -> "Fechar", () -> false, this::onClose);
        add(left + W - 70, top + 4, 62, 13, () -> "Jogadores", () -> false, () -> minecraft.setScreen(new PlayersScreen(this)));
    }

    private Integer find(int side, int mode) {
        for (int i = 0; i < Config.sides[side].size(); i++) {
            if (Config.sides[side].get(i) / 10 == mode) return i;
        }
        return null;
    }

    private void card(int side, int x) {
        String title = side == 0 ? "Esquerda" : "Direita";
        add(x + 4, top + 40, 128, 16, () -> title + " " + Config.sides[side].size() + "/" + Config.MAX + " (limpar)",
                () -> !Config.sides[side].isEmpty(), () -> {
                    Config.sides[side].clear();
                    editing[side] = -1;
                });
        for (int i = 0; i < Tag.MODES.length; i++) {
            int m = i;
            // clique: adiciona; clique em outro ja adicionado: edita; clique de novo: remove
            FancyButton b = new FancyButton(x + 3 + (i % 6) * 22, top + 60 + (i / 6) * 24, 20, 21,
                    () -> Tag.icon(m), () -> find(side, m) != null, () -> {
                        Integer at = find(side, m);
                        if (at == null) {
                            if (Config.sides[side].size() < Config.MAX) {
                                Config.sides[side].add(m * 10 + pick[side]);
                                editing[side] = m;
                            }
                        } else if (editing[side] == m) {
                            Config.sides[side].remove((int) at);
                            editing[side] = -1;
                        } else {
                            editing[side] = m;
                        }
                    });
            b.setTooltip(Tooltip.create(Component.literal(Tag.MODES[m])));
            addRenderableWidget(b);
        }
        for (int i = 0; i < Tag.TIERS.length; i++) {
            int t = i;
            addRenderableWidget(new FancyButton(x + 4 + (i % 5) * 26, top + 122 + (i / 5) * 18, 24, 15,
                    () -> Component.literal(Tag.TIERS[t]).withColor(Tag.COLORS[t]), () -> pick[side] == t, () -> {
                        pick[side] = t;
                        Integer at = editing[side] < 0 ? null : find(side, editing[side]);
                        if (at != null) Config.sides[side].set(at, editing[side] * 10 + t);
                    }));
        }
    }

    private void add(int x, int y, int w, int h, Supplier<String> text, BooleanSupplier selected, Runnable action) {
        addRenderableWidget(new FancyButton(x, y, w, h, () -> Component.literal(text.get()), selected, action));
    }

    private float progress() {
        float t = Math.min(1f, (System.currentTimeMillis() - opened) / 320f);
        return 1 - (1 - t) * (1 - t) * (1 - t);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, (int) (progress() * 170) << 24);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        int slide = Math.round((1 - progress()) * 40);
        g.pose().pushMatrix();
        g.pose().translate(0, slide);

        g.fill(left - 3, top - 3, left + W + 3, top + H + 3, 0x55FF2440);
        g.fillGradient(left, top, left + W, top + H, 0xF5121117, 0xF50A090D);
        long now = System.currentTimeMillis();
        for (int x = 0; x < W; x += 4) {
            float wave = (float) (Math.sin(now / 350.0 + x / 30.0) + 1) / 2;
            g.fill(left + x, top, left + x + 4, top + 2, FancyButton.mix(0xFF5A0A14, 0xFFFF3B55, wave));
        }
        g.drawCenteredString(font, Component.literal("AKIRA TIER").withColor(0xFF4A60), width / 2, top + 7, 0xFFFFFFFF);
        g.drawString(font, Component.literal("Akira_yr").withColor(0x55505F), left + 6, top + 7, 0xFFFFFFFF);
        if (minecraft.player != null) {
            g.fill(left + 10, top + 19, left + W - 10, top + 33, 0x66000000);
            g.drawCenteredString(font, Tag.own(minecraft.player.getName()), width / 2, top + 22, 0xFFFFFFFF);
        }
        for (int side = 0; side < 2; side++) {
            int x = left + 10 + side * 144;
            g.fill(x, top + 38, x + 136, top + 160, 0x18FFFFFF);
            String name = editing[side] < 0 ? "clique num modo" : "editando: " + Tag.MODES[editing[side]];
            g.drawCenteredString(font, Component.literal(name).withColor(0xC9C5D3), x + 68, top + 165, 0xFFFFFFFF);
        }
        g.drawCenteredString(font, Component.literal(Net.status).withColor(0x8A8496), width / 2, top + 177, 0xFFFFFFFF);
        super.render(g, mouseX, mouseY, delta);
        g.pose().popMatrix();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
