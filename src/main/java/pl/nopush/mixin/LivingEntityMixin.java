package pl.nopush.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.nopush.Config;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    @Inject(method = "isPushable", at = @At("HEAD"), cancellable = true)
    private void nopush$entities(CallbackInfoReturnable<Boolean> cir) {
        if (Config.get.enabled && Config.get.entities
                && (Object) this == Minecraft.getInstance().player) {
            cir.setReturnValue(false);
        }
    }
}
