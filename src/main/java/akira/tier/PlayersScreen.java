package akira.tier;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

// Lista dos jogadores do servidor com a skin e os tiers de cada um
public class PlayersScreen extends Screen {
    private static final int W = 300, H = 204, ROWS = 6;
    private static final Identifier BANNER = Identifier.fromNamespaceAndPath("akiratier", "textures/gui/banner.png");
    private final Screen parent;
    private final List<PlayerInfo> players = new ArrayList<>();
    private int left, top, page = 0, chosen = 0;

    public PlayersScreen(Screen parent) {
        super(Component.literal("Jogadores"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
        players.clear();
        if (minecraft.getConnection() != null) players.addAll(minecraft.getConnection().getOnlinePlayers());
        players.sort((a, b) -> a.getProfile().name().compareToIgnoreCase(b.getProfile().name()));
        for (int row = 0; row < ROWS; row++) {
            int r = row;
            addRenderableWidget(new FancyButton(left + 8, top + 24 + row * 25, 176, 22, Component::empty,
                    () -> chosen == page * ROWS + r, () -> {
                        if (page * ROWS + r < players.size()) chosen = page * ROWS + r;
                    }));
        }
        button(left + 8, top + H - 22, 40, "<", () -> page = Math.max(0, page - 1));
        button(left + 144, top + H - 22, 40, ">", () -> page = Math.min(Math.max(0, players.size() - 1) / ROWS, page + 1));
        button(left + 192, top + H - 22, 100, "Voltar", this::onClose);
    }

    private void button(int x, int y, int w, String text, Runnable action) {
        addRenderableWidget(new FancyButton(x, y, w, 16, () -> Component.literal(text), () -> false, action));
    }

    @Override
    public void tick() {
        List<String> names = new ArrayList<>();
        for (int i = page * ROWS; i < Math.min(players.size(), page * ROWS + ROWS); i++) {
            names.add(players.get(i).getProfile().name());
        }
        Net.request(names);
    }

    private List<List<Integer>> tags(PlayerInfo info) {
        String name = info.getProfile().name();
        if (minecraft.player != null && name.equals(minecraft.player.getGameProfile().name())) {
            return List.of(Config.sides[0], Config.sides[1]);
        }
        return Net.get(name.toLowerCase(Locale.ROOT));
    }

    private Component line(PlayerInfo info) {
        var tag = tags(info);
        if (tag == null || (tag.get(0).isEmpty() && tag.get(1).isEmpty())) {
            return Component.literal("sem tier").withColor(0x6E697A);
        }
        List<Integer> all = new ArrayList<>(tag.get(0));
        all.addAll(tag.get(1));
        return Tag.group(all);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0xB0000000);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(left - 3, top - 3, left + W + 3, top + H + 3, 0x55FF2440);
        g.fillGradient(left, top, left + W, top + H, 0xF5121117, 0xF50A090D);
        g.drawCenteredString(font, Component.literal("JOGADORES").withColor(0xFF4A60), left + 96, top + 9, 0xFFFFFFFF);
        g.blit(RenderPipelines.GUI_TEXTURED, BANNER, left + 192, top + 8, 0, 0, 100, 75, 100, 75);
        super.render(g, mouseX, mouseY, delta);
        for (int row = 0; row < ROWS && page * ROWS + row < players.size(); row++) {
            PlayerInfo info = players.get(page * ROWS + row);
            int y = top + 24 + row * 25;
            PlayerFaceRenderer.draw(g, info.getSkin(), left + 12, y + 3, 16);
            g.drawString(font, info.getProfile().name(), left + 32, y + 3, 0xFFFFFFFF);
            g.drawString(font, line(info), left + 32, y + 13, 0xFFFFFFFF);
        }
        g.drawCenteredString(font, (page + 1) + "/" + (Math.max(0, players.size() - 1) / ROWS + 1), left + 96, top + H - 18, 0xFF8A8496);
        if (chosen < players.size()) details(g, players.get(chosen), mouseX, mouseY);
    }

    private void details(GuiGraphics g, PlayerInfo info, int mouseX, int mouseY) {
        int x = left + 192;
        AbstractClientPlayer body = null;
        if (minecraft.level != null) {
            for (AbstractClientPlayer p : minecraft.level.players()) {
                if (p.getGameProfile().name().equals(info.getProfile().name())) body = p;
            }
        }
        // perto de voce: boneco 3D com a skin; longe: rosto grande
        if (body != null) {
            InventoryScreen.renderEntityInInventoryFollowsMouse(g, x, top + 86, x + 44, top + 176, 36, 0.0625F, mouseX, mouseY, body);
        } else {
            PlayerFaceRenderer.draw(g, info.getSkin(), x + 6, top + 112, 32);
        }
        var tag = tags(info);
        if (tag == null) return;
        int y = top + 90;
        for (int side = 0; side < 2; side++) {
            for (int code : tag.get(side)) {
                if (code < 0 || code >= Tag.MODES.length * 10 || y > top + 168) continue;
                g.drawString(font, Tag.one(code), x + 52, y, 0xFFFFFFFF);
                y += 13;
            }
        }
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
