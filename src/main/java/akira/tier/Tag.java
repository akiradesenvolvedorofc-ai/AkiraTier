package akira.tier;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class Tag {
    public static final String[] MODES = {"Cart", "Sword", "Axe", "UHC", "Pot", "NethOP", "SMP", "Crystal", "Mace", "Bow"};
    public static final String[] TEXTURES = {"akiratier:textures/font/cart.png", "minecraft:textures/item/diamond_sword.png", "minecraft:textures/item/diamond_axe.png", "minecraft:textures/item/lava_bucket.png", "minecraft:textures/item/splash_potion.png", "minecraft:textures/item/netherite_helmet.png", "minecraft:textures/item/ender_pearl.png", "minecraft:textures/item/end_crystal.png", "minecraft:textures/item/mace.png", "minecraft:textures/item/bow.png"};
    public static final String[] TIERS = {"HT1", "LT1", "HT2", "LT2", "HT3", "LT3", "HT4", "LT4", "HT5", "LT5"};
    private static final int[] COLORS = {0xE8BA3A, 0xD5B355, 0xC4D3E7, 0xA0A7B2, 0xF89F5A, 0xC67B42, 0x81749A, 0x655B79, 0x8F82A8, 0x655B79};

    private static MutableComponent icon() {
        return Component.literal(String.valueOf((char) (0xE700 + Config.mode))).withColor(0xFFFFFF);
    }

    private static MutableComponent tier() {
        return Component.literal(TIERS[Config.tier]).withColor(COLORS[Config.tier]);
    }

    private static MutableComponent bar() {
        return Component.literal(" | ").withColor(0xAAAAAA);
    }

    public static Component wrap(Component name) {
        if (!Config.on) return name;
        MutableComponent out = Component.empty();
        if (Config.side != 1) out.append(icon()).append(" ").append(tier()).append(bar());
        out.append(name);
        if (Config.side != 0) out.append(bar()).append(tier()).append(" ").append(icon());
        return out;
    }
}
