package akira.tier;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import java.util.List;

public class Tag {
    public static final String[] MODES = {"Cart", "Sword", "Axe", "UHC", "Pot", "NethOP", "SMP", "Crystal", "Mace", "Bow", "Spear"};
    public static final String[] TIERS = {"HT1", "LT1", "HT2", "LT2", "HT3", "LT3", "HT4", "LT4", "HT5", "LT5"};
    public static final int[] COLORS = {0xE8BA3A, 0xD5B355, 0xC4D3E7, 0xA0A7B2, 0xF89F5A, 0xC67B42, 0x81749A, 0x655B79, 0x8F82A8, 0x655B79};

    public static MutableComponent icon(int mode) {
        return Component.literal(String.valueOf((char) (0xE700 + mode))).withColor(0xFFFFFF);
    }

    public static MutableComponent one(int code) {
        return Component.empty().append(icon(code / 10)).append(" ")
                .append(Component.literal(TIERS[code % 10]).withColor(COLORS[code % 10]));
    }

    public static MutableComponent group(List<Integer> codes) {
        MutableComponent out = Component.empty();
        boolean first = true;
        for (int code : codes) {
            if (code < 0 || code >= MODES.length * TIERS.length) continue;
            if (!first) out.append(" ");
            out.append(one(code));
            first = false;
        }
        return out;
    }

    public static Component wrap(Component name, List<Integer> left, List<Integer> right) {
        if (left.isEmpty() && right.isEmpty()) return name;
        MutableComponent bar = Component.literal(" | ").withColor(0xAAAAAA);
        MutableComponent out = Component.empty();
        if (!left.isEmpty()) out.append(group(left)).append(bar);
        out.append(name);
        if (!right.isEmpty()) out.append(bar).append(group(right));
        return out;
    }

    public static Component own(Component name) {
        return wrap(name, Config.sides[0], Config.sides[1]);
    }
}
