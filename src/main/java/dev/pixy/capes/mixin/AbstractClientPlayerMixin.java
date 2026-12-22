package dev.pixy.capes.mixin;

import dev.pixy.capes.client.CapeManager;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Supplies the Pixy cape at the skin source, the same place cape-provider mods hook. Anything that reads the
 * player's skin (vanilla's cape layer, WaveyCapes, Flashback's replay player) then sees the Pixy cape.
 * require = 0: if this target ever changes the mod still loads and the renderer hook keeps working.
 */
@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerMixin {
    @Inject(method = "getSkin", at = @At("RETURN"), cancellable = true, require = 0)
    private void pixycapes$skin(CallbackInfoReturnable<PlayerSkin> cir) {
        AbstractClientPlayer self = (AbstractClientPlayer) (Object) this;
        PlayerSkin in = cir.getReturnValue();
        PlayerSkin out = CapeManager.skinFor(self.getUUID(), in);
        if (out != in) cir.setReturnValue(out);
    }
}
