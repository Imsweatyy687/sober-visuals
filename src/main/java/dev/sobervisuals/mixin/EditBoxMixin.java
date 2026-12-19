package dev.sobervisuals.mixin;

import dev.sobervisuals.AnimatedTyping;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EditBox.class)
public abstract class EditBoxMixin {
    @Unique private String sober$last;
    @Unique private long[] sober$times;

    @Inject(method = "extractWidgetRenderState", at = @At("HEAD"), require = 0)
    private void sober$track(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        String now = ((EditBox) (Object) this).getValue();
        sober$times = AnimatedTyping.track(sober$last, now, sober$times);
        sober$last = now;
    }

    @Redirect(method = "extractWidgetRenderState", require = 0,
            at = @At(value = "INVOKE", ordinal = 0,
                    target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;IIIZ)V"))
    private void sober$before(GuiGraphicsExtractor g, Font font, FormattedCharSequence text, int x, int y, int color, boolean shadow) {
        if (sober$times != null && AnimatedTyping.applies()) {
            int cursor = ((EditBox) (Object) this).getCursorPosition();
            AnimatedTyping.draw(g, font, text, x, y, color, shadow, sober$times, cursor - AnimatedTyping.length(text));
        } else {
            g.text(font, text, x, y, color, shadow);
        }
    }

    @Redirect(method = "extractWidgetRenderState", require = 0,
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)V"))
    private void sober$text(GuiGraphicsExtractor g, Font font, String text, int x, int y, int color, boolean shadow) {
        if (text.equals("_") && AnimatedTyping.applies() && dev.sobervisuals.Modules.TYPING.options[2].value().equals("On")) return;
        g.text(font, text, x, y, color, shadow);
    }

    @Redirect(method = "extractWidgetRenderState", require = 0,
            at = @At(value = "INVOKE", ordinal = 1,
                    target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;IIIZ)V"))
    private void sober$after(GuiGraphicsExtractor g, Font font, FormattedCharSequence text, int x, int y, int color, boolean shadow) {
        if (sober$times != null && AnimatedTyping.applies()) {
            AnimatedTyping.draw(g, font, text, x, y, color, shadow, sober$times, ((EditBox) (Object) this).getCursorPosition());
        } else {
            g.text(font, text, x, y, color, shadow);
        }
    }
}
