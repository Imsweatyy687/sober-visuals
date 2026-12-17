package dev.sobervisuals;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public class SoberVisuals implements ClientModInitializer {
    private boolean wasBright;
    private Integer oldFov;

    @Override
    public void onInitializeClient() {
        Modules.load();
        Knife.register();
        ClientLifecycleEvents.CLIENT_STARTED.register(Knife::apply);
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("sobervisuals", "main"));
        KeyMapping menu = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.sobervisuals.menu", InputConstants.Type.KEYSYM, InputConstants.KEY_RSHIFT, category));
        KeyMapping zoom = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.sobervisuals.zoom", InputConstants.Type.KEYSYM, InputConstants.KEY_C, category));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.consumeClick()) mc.gui.setScreen(new VisualsScreen());
            Knife.tick(mc);
            fullbright(mc);
            zoom(mc, Modules.ZOOM.on && zoom.isDown());
        });

        LevelRenderEvents.END_EXTRACTION.register(context -> blockOverlay(Minecraft.getInstance()));

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("sobervisuals", "crosshair"), (g, delta) -> {
            Modules.Module c = Modules.CROSSHAIR;
            if (!c.on) return;
            int x = g.guiWidth() / 2, y = g.guiHeight() / 2;
            String shape = c.options[0].value();
            int size = c.options[1].number(), gap = c.options[2].number();
            int color = 0xFF000000 | Modules.rgb(c.options[3]);
            if (shape.equals("Plus")) {
                g.fill(x - gap - size, y, x - gap, y + 1, color);
                g.fill(x + gap + 1, y, x + gap + 1 + size, y + 1, color);
                g.fill(x, y - gap - size, x + 1, y - gap, color);
                g.fill(x, y + gap + 1, x + 1, y + gap + 1 + size, color);
            } else if (shape.equals("Square")) {
                int r = size + gap;
                g.fill(x - r, y - r, x + r + 1, y - r + 1, color);
                g.fill(x - r, y + r, x + r + 1, y + r + 1, color);
                g.fill(x - r, y - r, x - r + 1, y + r + 1, color);
                g.fill(x + r, y - r, x + r + 1, y + r + 1, color);
            } else {
                g.fill(x - size, y - size, x + size, y + size, color);
            }
        });
    }

    private void blockOverlay(Minecraft mc) {
        Modules.Module m = Modules.BLOCK_OVERLAY;
        if (!m.on || mc.level == null || !(mc.hitResult instanceof BlockHitResult hit)
                || hit.getType() != HitResult.Type.BLOCK) return;
        var shape = mc.level.getBlockState(hit.getBlockPos()).getShape(mc.level, hit.getBlockPos());
        if (shape.isEmpty()) return;

        double seconds = System.currentTimeMillis() % 1_000_000L / 1000.0;
        int rgb = m.options[1].value().equals("On")
                ? java.awt.Color.HSBtoRGB((float) (seconds * 0.12 % 1.0), 0.8F, 1.0F) & 0xFFFFFF
                : Modules.rgb(m.options[0]);
        double speed = m.options[4].number() / 100.0;
        double wave = speed == 0 ? 1.0 : 0.75 + 0.25 * Math.sin(seconds * 3.0 * speed);
        int stroke = (int) (255 * wave) << 24 | rgb;
        int fill = (int) (255 * m.options[3].number() / 100.0 * wave) << 24 | rgb;

        Gizmos.cuboid(shape.bounds().move(hit.getBlockPos()).inflate(0.002),
                GizmoStyle.strokeAndFill(stroke, m.options[2].number(), fill));
    }

    private void fullbright(Minecraft mc) {
        if (mc.player == null) return;
        if (Modules.FULLBRIGHT.on) {
            mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, false, false));
        } else if (wasBright) {
            mc.player.removeEffect(MobEffects.NIGHT_VISION);
        }
        wasBright = Modules.FULLBRIGHT.on;
    }

    private void zoom(Minecraft mc, boolean zooming) {
        if (zooming && oldFov == null) {
            oldFov = mc.options.fov().get();
            mc.options.fov().set(Modules.ZOOM.options[0].number());
        } else if (!zooming && oldFov != null) {
            mc.options.fov().set(oldFov);
            oldFov = null;
        }
    }
}
