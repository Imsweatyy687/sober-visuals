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
import net.minecraft.world.phys.Vec3;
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
            Extras.tick(mc);
            fullbright(mc);
            zoom(mc, Modules.ZOOM.on && zoom.isDown());
        });

        LevelRenderEvents.END_EXTRACTION.register(context -> blockOverlay(Minecraft.getInstance()));

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("sobervisuals", "crosshair"), (g, delta) -> {
            Extras.hud(Minecraft.getInstance(), g);
            if (Modules.CROSSHAIR.on) Crosshair.draw(g);
        });
    }

    private void blockOverlay(Minecraft mc) {
        Modules.Module m = Modules.BLOCK_OVERLAY;
        if (!m.on || mc.level == null || !(mc.hitResult instanceof BlockHitResult hit)
                || hit.getType() != HitResult.Type.BLOCK) return;
        var shape = mc.level.getBlockState(hit.getBlockPos()).getShape(mc.level, hit.getBlockPos());
        if (shape.isEmpty()) return;

        String style = m.options[0].value();
        double seconds = System.currentTimeMillis() % 1_000_000L / 1000.0;
        int rgb;
        float fillPct = m.options[4].number();
        double speed = m.options[5].number() / 100.0;
        double wave = speed == 0 ? 1.0 : 0.75 + 0.25 * Math.sin(seconds * 3.0 * speed);
        switch (style) {
            case "Galaxy" -> { rgb = 0x9B50E8; fillPct = Math.max(fillPct, 18); }
            case "Palm" -> { rgb = 0x5FF2E4; fillPct = Math.max(fillPct, 14); }
            case "Target" -> { rgb = 0xB08CF0; fillPct = Math.max(fillPct, 10); wave = 0.6 + 0.4 * Math.abs(Math.sin(seconds * 4.0 * Math.max(speed, 0.3))); }
            case "Hologram" -> { rgb = 0x4FE6FF; fillPct = Math.max(fillPct, 14); wave = 0.8 + 0.2 * Math.sin(seconds * 25.0); }
            case "Opal" -> rgb = java.awt.Color.HSBtoRGB((float) (seconds * 0.08 % 1.0), 0.35F, 1.0F) & 0xFFFFFF;
            case "Molten" -> { rgb = 0xFF7A1F; fillPct = Math.max(fillPct, 18); wave = 0.65 + 0.35 * Math.abs(Math.sin(seconds * 7.0) * Math.sin(seconds * 3.1)); }
            case "Grid", "Lattice", "Stripes" -> rgb = 0xF0F0F5;
            default -> rgb = m.options[2].value().equals("On")
                    ? java.awt.Color.HSBtoRGB((float) (seconds * 0.12 % 1.0), 0.8F, 1.0F) & 0xFFFFFF
                    : Modules.rgb(m.options[1]);
        }
        if (m.options[2].value().equals("On") && !style.equals("Classic")) {
            rgb = java.awt.Color.HSBtoRGB((float) (seconds * 0.12 % 1.0), 0.8F, 1.0F) & 0xFFFFFF;
        }
        int stroke = (int) (255 * wave) << 24 | rgb;
        int fill = (int) (255 * fillPct / 100.0 * wave) << 24 | rgb;
        float width = m.options[3].number();

        var box = shape.bounds().move(hit.getBlockPos()).inflate(0.002);
        Gizmos.cuboid(box, GizmoStyle.strokeAndFill(stroke, width, fill));
        if (style.equals("Grid") || style.equals("Lattice") || style.equals("Stripes")) {
            faceLines(box, style, (int) (200 * wave) << 24 | rgb, Math.max(1, width - 1));
        } else if (style.equals("Hologram")) {
            double y = box.minY + (box.maxY - box.minY) * (seconds * 0.8 % 1.0);
            Gizmos.line(new Vec3(box.minX, y, box.minZ), new Vec3(box.maxX, y, box.minZ), stroke, width);
            Gizmos.line(new Vec3(box.minX, y, box.maxZ), new Vec3(box.maxX, y, box.maxZ), stroke, width);
        }
    }

    private static Vec3 point(int c, double cv, int a, double av, int b, double bv) {
        double[] p = new double[3];
        p[c] = cv; p[a] = av; p[b] = bv;
        return new Vec3(p[0], p[1], p[2]);
    }

    private static void faceLines(net.minecraft.world.phys.AABB box, String style, int color, float width) {
        double[] lo = {box.minX, box.minY, box.minZ}, hi = {box.maxX, box.maxY, box.maxZ};
        int n = style.equals("Stripes") ? 6 : 4;
        for (int c = 0; c < 3; c++) {
            int a = (c + 1) % 3, b = (c + 2) % 3;
            for (double side : new double[] {lo[c], hi[c]}) {
                for (int i = 1; i < n; i++) {
                    double t = i / (double) n;
                    double av = lo[a] + (hi[a] - lo[a]) * t, bv = lo[b] + (hi[b] - lo[b]) * t;
                    if (style.equals("Grid")) {
                        Gizmos.line(point(c, side, a, av, b, lo[b]), point(c, side, a, av, b, hi[b]), color, width);
                        Gizmos.line(point(c, side, a, lo[a], b, bv), point(c, side, a, hi[a], b, bv), color, width);
                    } else {
                        Gizmos.line(point(c, side, a, av, b, lo[b]), point(c, side, a, lo[a], b, bv), color, width);
                        Gizmos.line(point(c, side, a, av, b, hi[b]), point(c, side, a, hi[a], b, bv), color, width);
                        if (style.equals("Lattice")) {
                            Gizmos.line(point(c, side, a, av, b, lo[b]), point(c, side, a, hi[a], b, hi[b] - (hi[b] - lo[b]) * (1 - t)), color, width);
                            Gizmos.line(point(c, side, a, lo[a], b, bv), point(c, side, a, lo[a] + (hi[a] - lo[a]) * (1 - t), b, hi[b]), color, width);
                        }
                    }
                }
            }
        }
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
