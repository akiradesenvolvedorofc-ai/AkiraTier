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

    private static MutableComponent tier(int side) {
        return Component.literal(TIERS[Config.tier[side]]).withColor(COLORS[Config.tier[side]]);
    }

    private static MutableComponent bar() {
        return Component.literal(" | ").withColor(0xAAAAAA);
    }

    public static Component own(Component name) {
        if (!Config.on[0] && !Config.on[1]) return name;
        MutableComponent out = Component.empty();
        if (Config.on[0]) out.append(icon(Config.mode[0])).append(" ").append(tier(0)).append(bar());
        out.append(name);
        if (Config.on[1]) out.append(bar()).append(tier(1)).append(" ").append(icon(Config.mode[1]));
        return out;
    }
}
