package pl.nopush.mixin;

import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.nopush.Config;

@Mixin(LocalPlayer.class)
public class LocalPlayerMixin {
    @Inject(method = "moveTowardsClosestSpace", at = @At("HEAD"), cancellable = true)
    private void nopush$blocks(double x, double z, CallbackInfo ci) {
        if (Config.get.enabled && Config.get.blocks) ci.cancel();
    }
}
