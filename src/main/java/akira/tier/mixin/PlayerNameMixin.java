package akira.tier.mixin;

import akira.tier.Config;
import akira.tier.Net;
import akira.tier.Tag;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public class PlayerNameMixin {
    @Inject(method = "getDisplayName", at = @At("RETURN"), cancellable = true)
    private void akira$tag(CallbackInfoReturnable<Component> cir) {
        if (!((Object) this instanceof AbstractClientPlayer player)) return;
        if (player == Minecraft.getInstance().player) {
            cir.setReturnValue(Tag.own(cir.getReturnValue()));
        } else if (Config.others) {
            var tag = Net.get(player.getGameProfile().name());
            if (tag != null) cir.setReturnValue(Tag.wrap(cir.getReturnValue(), tag.get(0), tag.get(1)));
        }
    }
}
