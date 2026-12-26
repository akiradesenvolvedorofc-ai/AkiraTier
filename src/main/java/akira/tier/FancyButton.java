package akira.tier;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

// Botao com brilho no hover, contorno quando selecionado e animacoes suaves
public class FancyButton extends AbstractWidget {
    private final Supplier<Component> label;
    private final BooleanSupplier selected;
    private final Runnable action;
    private float hover = 0, pick = 0, click = 0;
    private long last = System.currentTimeMillis();

    public FancyButton(int x, int y, int w, int h, Supplier<Component> label, BooleanSupplier selected, Runnable action) {
        super(x, y, w, h, label.get());
        this.label = label;
        this.selected = selected;
        this.action = action;
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
        long now = System.currentTimeMillis();
        float step = Math.min(1f, (now - last) / 120f);
        last = now;
        hover += ((isHovered() ? 1 : 0) - hover) * step;
        pick += ((selected.getAsBoolean() ? 1 : 0) - pick) * step;
        click = Math.max(0, click - step / 2);

        int x = getX(), y = getY() - Math.round(hover), w = getWidth(), h = getHeight();
        int top = mix(mix(0xFF1C1B22, 0xFF2C2934, hover), 0xFF5A1220, pick);
        int bottom = mix(mix(0xFF141319, 0xFF1F1C26, hover), 0xFF2E0912, pick);
        g.fill(x + 1, y + h, x + w - 1, y + h + 2, 0x66000000);
        g.fillGradient(x, y, x + w, y + h, top, bottom);
        int border = mix(mix(0xFF34313D, 0xFF8A8496, hover), 0xFFFF3B55, pick);
        g.fill(x, y, x + w, y + 1, border);
        g.fill(x, y + h - 1, x + w, y + h, border);
        g.fill(x, y, x + 1, y + h, border);
        g.fill(x + w - 1, y, x + w, y + h, border);
        int glow = Math.round(w / 2f * Math.max(hover, pick));
        g.fill(x + w / 2 - glow, y + h - 2, x + w / 2 + glow, y + h - 1, 0xFFFF6B7D);
        if (click > 0) g.fill(x, y, x + w, y + h, ((int) (click * 110) << 24) | 0xFFFFFF);
        g.drawCenteredString(Minecraft.getInstance().font, label.get(), x + w / 2, y + (h - 8) / 2, 0xFFFFFFFF);
    }

    static int mix(int a, int b, float t) {
        int out = 0;
        for (int shift = 0; shift < 32; shift += 8) {
            int from = (a >>> shift) & 255, to = (b >>> shift) & 255;
            out |= (Math.round(from + (to - from) * t) & 255) << shift;
        }
        return out;
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        click = 1;
        action.run();
        Config.save();
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput out) {
        defaultButtonNarrationText(out);
    }
}
