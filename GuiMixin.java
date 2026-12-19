package dev.sobervisuals.mixin;

import dev.sobervisuals.Modules;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.DeltaTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class GuiMixin {
    @Inject(method = "extractCrosshair", at = @At("HEAD"), cancellable = true, require = 0)
    private void sober$hideVanilla(GuiGraphicsExtractor g, DeltaTracker delta, CallbackInfo ci) {
        if (Modules.CROSSHAIR.on) ci.cancel();
    }
}
