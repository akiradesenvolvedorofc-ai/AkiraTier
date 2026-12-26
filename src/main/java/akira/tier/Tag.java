package akira.tier;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class Tag {
    public static final String[] MODES = {"Cart", "Sword", "Axe", "UHC", "Pot", "NethOP", "SMP", "Crystal", "Mace", "Bow", "Spear"};
    public static final String[] TIERS = {"HT1", "LT1", "HT2", "LT2", "HT3", "LT3", "HT4", "LT4", "HT5", "LT5"};
    public static final int[] COLORS = {0xE8BA3A, 0xD5B355, 0xC4D3E7, 0xA0A7B2, 0xF89F5A, 0xC67B42, 0x81749A, 0x655B79, 0x8F82A8, 0x655B79};

    public static MutableComponent icon(int mode) {
        return Component.literal(String.valueOf((char) (0xE700 + mode))).withColor(0xFFFFFF);
    }

    private static MutableComponent tier(int code) {
        return Component.literal(TIERS[code % 10]).withColor(COLORS[code % 10]);
    }

    private static MutableComponent bar() {
        return Component.literal(" | ").withColor(0xAAAAAA);
    }

    private static boolean valid(int code) {
        return code >= 0 && code < MODES.length * TIERS.length;
    }

    public static Component wrap(Component name, int left, int right) {
        if (!valid(left) && !valid(right)) return name;
        MutableComponent out = Component.empty();
        if (valid(left)) out.append(icon(left / 10)).append(" ").append(tier(left)).append(bar());
        out.append(name);
        if (valid(right)) out.append(bar()).append(tier(right)).append(" ").append(icon(right / 10));
        return out;
    }

    public static Component own(Component name) {
        return wrap(name, Config.code(0), Config.code(1));
    }
}
