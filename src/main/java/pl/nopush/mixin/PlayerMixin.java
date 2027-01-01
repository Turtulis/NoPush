package pl.nopush.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.nopush.Config;

@Mixin(Player.class)
public class PlayerMixin {
    @Inject(method = "isPushedByFluid", at = @At("HEAD"), cancellable = true)
    private void nopush$liquids(CallbackInfoReturnable<Boolean> cir) {
        if (Config.get.enabled && Config.get.liquids
                && (Object) this == Minecraft.getInstance().player) {
            cir.setReturnValue(false);
        }
    }
}
