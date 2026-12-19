package dev.sobervisuals.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.sobervisuals.Knife;
import dev.sobervisuals.Modules;
import dev.sobervisuals.SwingAnimations;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {
    @Inject(method = "swingArm", at = @At("HEAD"), cancellable = true, require = 0)
    private void sober$swing(float progress, PoseStack pose, int side, HumanoidArm arm, CallbackInfo ci) {
        if (Modules.SWING.on && SwingAnimations.swing(pose, progress, side)) ci.cancel();
    }

    @ModifyVariable(method = "applyItemArmTransform", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private float sober$equip(float equipProgress) {
        return SwingAnimations.noEquipDip() || Knife.holding(Minecraft.getInstance()) ? 0.0F : equipProgress;
    }

    @Inject(method = "applyItemArmTransform", at = @At("TAIL"), require = 0)
    private void sober$offset(PoseStack pose, HumanoidArm arm, float equipProgress, CallbackInfo ci) {
        if (Modules.SWING.on) SwingAnimations.offset(pose);
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && arm == mc.player.getMainArm() && Knife.holding(mc)) Knife.animate(pose);
    }
}
