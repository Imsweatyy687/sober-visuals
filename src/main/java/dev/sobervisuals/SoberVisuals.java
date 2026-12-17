package dev.sobervisuals;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public class SoberVisuals implements ClientModInitializer {
    public static final String[] NAMES = {"Fullbright", "Zoom", "Custom Crosshair"};
    public static final boolean[] ON = new boolean[NAMES.length];

    private boolean wasBright;
    private Integer oldFov;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("sobervisuals", "main"));
        KeyMapping menu = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.sobervisuals.menu", InputConstants.Type.KEYSYM, InputConstants.KEY_RSHIFT, category));
        KeyMapping zoom = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.sobervisuals.zoom", InputConstants.Type.KEYSYM, InputConstants.KEY_C, category));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.consumeClick()) mc.gui.setScreen(new VisualsScreen());
            fullbright(mc);
            zoom(mc, ON[1] && zoom.isDown());
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("sobervisuals", "crosshair"), (g, delta) -> {
            if (!ON[2]) return;
            int x = g.guiWidth() / 2, y = g.guiHeight() / 2;
            g.fill(x - 2, y - 2, x + 2, y + 2, 0xFF8B6CFF);
        });
    }

    private void fullbright(Minecraft mc) {
        if (mc.player == null) return;
        if (ON[0]) {
            mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, false, false));
        } else if (wasBright) {
            mc.player.removeEffect(MobEffects.NIGHT_VISION);
        }
        wasBright = ON[0];
    }

    private void zoom(Minecraft mc, boolean zooming) {
        if (zooming && oldFov == null) {
            oldFov = mc.options.fov().get();
            mc.options.fov().set(30);
        } else if (!zooming && oldFov != null) {
            mc.options.fov().set(oldFov);
            oldFov = null;
        }
    }
}
