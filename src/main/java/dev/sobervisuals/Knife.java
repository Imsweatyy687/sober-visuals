package dev.sobervisuals;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.ArrayList;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;

/** Knife shapes and deploy timing ported from SoberClient (GPL-3.0, Copyright (C) 2026 Violet). */
public final class Knife {
    private static final String[] GLINTS = {"palm", "galaxy", "rainbow", "ice", "summer", "lagoon", "inferno", "velvet", "aurum"};
    private static final String[] NAMES = {"Karambit", "Butterfly", "Katana"};

    // time, x, y, z, pitch, yaw, roll, spin (from the original keyframes)
    private static final float[][] KARAMBIT = {
        {0.0F, 0.02F, -0.14F, 0.02F, 0, -30, -20, -540}, {0.55F, 0, 0, 0, 0, 4, 4, -60},
        {0.78F, 0, 0, 0, 0, -2, -2, 12}, {1.0F, 0, 0, 0, 0, 0, 0, 0}};
    private static final float[][] BUTTERFLY = {
        {0.0F, 0.02F, -0.14F, 0.02F, 0, -30, -20, 180}, {0.3F, 0.01F, -0.04F, 0.01F, 0, -10, -10, 220},
        {0.62F, 0, 0.01F, 0, 0, 4, 6, 350}, {0.8F, 0, 0, 0, 0, -2, -2, 365}, {1.0F, 0, 0, 0, 0, 0, 0, 360}};
    private static final float[][] KATANA = {
        {0.0F, 0.06F, 0, 0.02F, -10, 0, 45, 0}, {0.3F, 0.3F, -0.02F, 0.1F, -8, 0, 43, 0},
        {0.47F, -0.02F, 0.1F, 0.02F, 5, 8, -100, 0}, {0.71F, 0.04F, -0.04F, 0, 0, -6, -520, 0},
        {1.0F, 0, 0, 0, 0, 0, -360, 0}};

    private static long deployedAt;
    private static boolean wasHolding;
    private static int lastSlot = -1;

    public static void register() {
        var mod = FabricLoader.getInstance().getModContainer("sobervisuals").orElseThrow();
        for (String name : NAMES) {
            ResourceLoader.registerBuiltinPack(id(name), mod, Component.literal("Sober " + name), PackActivationType.NORMAL);
        }
        ResourceLoader.registerBuiltinPack(id("fnpack"), mod, Component.literal("Sober item pack"), PackActivationType.NORMAL);
        for (String name : GLINTS) {
            ResourceLoader.registerBuiltinPack(id("glint_" + name), mod, Component.literal("Sober glint " + name), PackActivationType.NORMAL);
        }
    }

    private static Identifier id(String name) {
        return Identifier.fromNamespaceAndPath("sobervisuals", name.toLowerCase(java.util.Locale.ROOT));
    }

    /** Turns on the chosen knife pack and turns the others off. Reloads only if something changed. */
    public static void apply(Minecraft mc) {
        var repo = mc.getResourcePackRepository();
        var selected = new ArrayList<>(repo.getSelectedIds());
        boolean changed = false;
        for (String name : NAMES) {
            String pack = id(name).toString();
            boolean want = Modules.KNIFE.on && Modules.KNIFE.options[0].value().equals(name);
            if (want && !selected.contains(pack)) changed |= selected.add(pack);
            if (!want) changed |= selected.remove(pack);
        }
        for (String name : GLINTS) {
            String pack = id("glint_" + name).toString();
            boolean want = Modules.GLINT.on && Modules.GLINT.options[0].value().equalsIgnoreCase(name);
            if (want && !selected.contains(pack)) changed |= selected.add(pack);
            if (!want) changed |= selected.remove(pack);
        }
        String items = id("fnpack").toString();
        if (Modules.ITEM_PACK.on && !selected.contains(items)) changed |= selected.add(items);
        if (!Modules.ITEM_PACK.on) changed |= selected.remove(items);
        if (Modules.GLINT.on) {
            mc.options.glintSpeed().set(Modules.GLINT.options[1].number() / 100.0);
            mc.options.glintStrength().set(Modules.GLINT.options[2].number() / 100.0);
        }
        if (!changed) return;
        repo.setSelected(selected);
        mc.options.updateResourcePacks(repo);
    }

    public static boolean holding(Minecraft mc) {
        if (!Modules.KNIFE.on || mc.player == null) return false;
        ItemStack stack = mc.player.getMainHandItem();
        return stack.is(ItemTags.SWORDS);
    }

    public static void tick(Minecraft mc) {
        boolean holding = holding(mc);
        int slot = mc.player == null ? -1 : mc.player.getInventory().getSelectedSlot();
        if (holding && (!wasHolding || slot != lastSlot)) deployedAt = System.nanoTime();
        if (holding) effects(mc);
        wasHolding = holding;
        lastSlot = slot;
    }

    /** Approximate effects: client-side particles near where the blade is, not drawn on the blade itself. */
    private static void effects(Minecraft mc) {
        var p = mc.player;
        if (mc.level == null || mc.options.getCameraType().isFirstPerson() == false && !p.swinging) return;
        Vec3 look = p.getLookAngle();
        Vec3 right = look.cross(new Vec3(0, 1, 0)).normalize();
        Vec3 eye = p.getEyePosition();
        if (Modules.KNIFE.options[4].value().equals("On") && p.swinging) {
            float progress = p.getAttackAnim(1.0F);
            for (int i = 0; i < 2; i++) {
                float q = Math.max(0.0F, progress - i * 0.08F);
                Vec3 at = eye.add(look.scale(0.9)).add(right.scale(0.55 - q * 1.1)).add(0, -0.1 + 0.2 * Math.sin(q * Math.PI), 0);
                mc.level.addParticle(ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, 0, 0, 0);
            }
        }
        if (Modules.KNIFE.options[3].value().equals("On") && !p.swinging && mc.level.getGameTime() % 12 == 0) {
            Vec3 at = eye.add(look.scale(0.75)).add(right.scale(0.3 + mc.level.getRandom().nextFloat() * 0.25)).add(0, -0.35 + mc.level.getRandom().nextFloat() * 0.2, 0);
            mc.level.addParticle(ParticleTypes.END_ROD, at.x, at.y, at.z, 0, 0.01, 0);
        }
    }

    public static void animate(PoseStack pose) {
        if (!Modules.KNIFE.options[1].value().equals("On")) return;
        float length = 0.8F * 100.0F / Modules.KNIFE.options[2].number();
        float t = (System.nanoTime() - deployedAt) / 1.0E9F / length;
        if (t >= 1.0F) return;
        String name = Modules.KNIFE.options[0].value();
        float[][] keys = name.equals("Karambit") ? KARAMBIT : name.equals("Butterfly") ? BUTTERFLY : KATANA;
        int i = 1;
        while (i < keys.length - 1 && keys[i][0] < t) i++;
        float[] a = keys[i - 1], b = keys[i];
        float f = Math.max(0.0F, Math.min(1.0F, (t - a[0]) / (b[0] - a[0])));
        f = f * f * (3 - 2 * f);
        float[] v = new float[8];
        for (int j = 1; j < 8; j++) v[j] = a[j] + (b[j] - a[j]) * f;
        pose.translate(v[1], v[2], v[3]);
        pose.mulPose(Axis.XP.rotationDegrees(v[4] + v[7]));
        pose.mulPose(Axis.YP.rotationDegrees(v[5]));
        pose.mulPose(Axis.ZP.rotationDegrees(v[6]));
    }
}
