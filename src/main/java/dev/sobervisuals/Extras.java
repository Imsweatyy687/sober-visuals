package dev.sobervisuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/** Small client-side visuals: hit effects, jump circles, trails, fireflies, weather notice and target HUD. */
public final class Extras {
    private static boolean wasSwinging, wasOnGround = true, wasRaining, wasThundering;

    private static ParticleOptions particle(String name) {
        return switch (name) {
            case "Hearts" -> ParticleTypes.HEART;
            case "Flame" -> ParticleTypes.FLAME;
            case "Notes" -> ParticleTypes.NOTE;
            case "Cloud" -> ParticleTypes.CLOUD;
            case "Crit" -> ParticleTypes.CRIT;
            default -> ParticleTypes.ELECTRIC_SPARK;
        };
    }

    public static void tick(Minecraft mc) {
        var p = mc.player;
        if (p == null || mc.level == null) return;
        var level = mc.level;

        if (Modules.HIT.on && p.swinging && !wasSwinging && mc.hitResult instanceof EntityHitResult hit) {
            ParticleOptions type = particle(Modules.HIT.options[0].value());
            int count = Modules.HIT.options[1].number();
            Vec3 at = hit.getEntity().position().add(0, hit.getEntity().getBbHeight() * 0.6, 0);
            for (int i = 0; i < count; i++) {
                level.addParticle(type, at.x, at.y, at.z,
                        (level.getRandom().nextDouble() - 0.5) * 0.4, level.getRandom().nextDouble() * 0.3, (level.getRandom().nextDouble() - 0.5) * 0.4);
            }
        }
        wasSwinging = p.swinging;

        boolean ground = p.onGround();
        if (Modules.JUMP.on && wasOnGround && !ground && p.getDeltaMovement().y > 0.2) {
            ParticleOptions type = particle(Modules.JUMP.options[0].value());
            double radius = Modules.JUMP.options[1].number() / 10.0;
            for (int i = 0; i < 32; i++) {
                double a = i * Math.PI * 2 / 32;
                level.addParticle(type, p.getX() + Math.cos(a) * radius, p.getY() + 0.1, p.getZ() + Math.sin(a) * radius, 0, 0.01, 0);
            }
        }
        wasOnGround = ground;

        if (Modules.TRAILS.on && p.getDeltaMovement().horizontalDistanceSqr() > 0.002) {
            ParticleOptions type = particle(Modules.TRAILS.options[0].value());
            for (int i = 0; i < Modules.TRAILS.options[1].number(); i++) {
                level.addParticle(type, p.getX() + (level.getRandom().nextDouble() - 0.5) * 0.4, p.getY() + 0.15 + level.getRandom().nextDouble() * 0.2,
                        p.getZ() + (level.getRandom().nextDouble() - 0.5) * 0.4, 0, 0.01, 0);
            }
        }

        if (Modules.FIREFLIES.on && level.getGameTime() % 4 == 0) {
            int count = Modules.FIREFLIES.options[0].number() / 8;
            for (int i = 0; i < count; i++) {
                double x = p.getX() + (level.getRandom().nextDouble() - 0.5) * 24;
                double y = p.getY() + level.getRandom().nextDouble() * 4 - 1;
                double z = p.getZ() + (level.getRandom().nextDouble() - 0.5) * 24;
                level.addParticle(ParticleTypes.END_ROD, x, y, z, (level.getRandom().nextDouble() - 0.5) * 0.01, 0.005, (level.getRandom().nextDouble() - 0.5) * 0.01);
            }
        }

        boolean raining = level.isRaining(), thunder = level.isThundering();
        if (Modules.WEATHER.on) {
            if (thunder && !wasThundering) p.sendSystemMessage(Component.literal("[Weather] Thunderstorm started"));
            else if (raining && !wasRaining && !thunder) p.sendSystemMessage(Component.literal("[Weather] Rain started"));
            else if (!raining && wasRaining) p.sendSystemMessage(Component.literal("[Weather] Weather cleared"));
        }
        wasRaining = raining;
        wasThundering = thunder;
    }

    public static void hud(Minecraft mc, GuiGraphicsExtractor g) {
        if (!Modules.TARGET.on || !(mc.hitResult instanceof EntityHitResult hit) || !(hit.getEntity() instanceof LivingEntity e)) return;
        int w = 110, x = g.guiWidth() / 2 + 14, y = g.guiHeight() / 2 + 14;
        float frac = Math.max(0.0F, Math.min(1.0F, e.getHealth() / e.getMaxHealth()));
        g.fill(x, y, x + w, y + 24, 0xCC12121C);
        g.text(mc.font, e.getName().getString(), x + 4, y + 3, 0xFFFFFFFF, false);
        g.fill(x + 4, y + 15, x + w - 4, y + 19, 0xFF2A2A3A);
        g.fill(x + 4, y + 15, x + 4 + (int) ((w - 8) * frac), y + 19, frac > 0.5F ? 0xFF55E08A : frac > 0.25F ? 0xFFFFC04A : 0xFFFF4A5A);
        if (Modules.TARGET.options[0].value().equals("On")) {
            g.text(mc.font, String.format("%.1f / %.1f", e.getHealth(), e.getMaxHealth()), x + 4, y + 26, 0xFFCCCCDD, true);
        }
    }
}
