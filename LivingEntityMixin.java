package dev.sobervisuals.mixin;

import dev.sobervisuals.Modules;
import dev.sobervisuals.SwingAnimations;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Inject(method = "getCurrentSwingDuration", at = @At("RETURN"), cancellable = true, require = 0)
    private void sober$duration(CallbackInfoReturnable<Integer> cir) {
        if ((Object) this == Minecraft.getInstance().player && Modules.SWING.on) {
            cir.setReturnValue(SwingAnimations.duration(cir.getReturnValueI()));
        }
    }
}
