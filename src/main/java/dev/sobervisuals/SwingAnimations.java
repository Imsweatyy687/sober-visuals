package dev.sobervisuals;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.util.Mth;

/** Ported from SoberClient's Swing Animations module (GPL-3.0, Copyright (C) 2026 Violet). */
public final class SwingAnimations {
    private static Modules.Option option(int i) { return Modules.SWING.options[i]; }

    public static boolean noEquipDip() { return Modules.SWING.on && option(3).value().equals("On"); }

    public static int duration(int vanilla) {
        return Math.max(1, Math.round(vanilla * 100.0F / option(1).number()));
    }

    public static void offset(PoseStack pose) {
        pose.translate(option(5).number() * 0.01F, option(6).number() * 0.01F, option(7).number() * 0.01F);
        float s = option(4).number() / 100.0F;
        if (s != 1.0F) pose.scale(s, s, s);
    }

    public static boolean swing(PoseStack pose, float progress, int side) {
        float k = option(2).number() / 100.0F;
        float root = Mth.sin(Mth.sqrt(progress) * (float) Math.PI);
        float sine = Mth.sin(progress * (float) Math.PI);
        float eased = Mth.sin(progress * progress * (float) Math.PI);
        switch (option(0).value()) {
            case "Smooth" -> {
                pose.translate(side * -0.25F * root * k, 0.12F * Mth.sin(Mth.sqrt(progress) * (float) (Math.PI * 2)) * k, -0.12F * sine * k);
                pose.mulPose(Axis.YP.rotationDegrees(side * (45.0F - 14.0F * eased * k)));
                pose.mulPose(Axis.ZP.rotationDegrees(side * root * -14.0F * k));
                pose.mulPose(Axis.XP.rotationDegrees(root * -58.0F * k));
                pose.mulPose(Axis.YP.rotationDegrees(side * -45.0F));
            }
            case "Slide" -> {
                pose.translate(side * 0.05F, 0.08F * k, -0.04F);
                pose.mulPose(Axis.YP.rotationDegrees(side * 45.0F));
                pose.mulPose(Axis.ZP.rotationDegrees(side * root * -10.0F * k));
                pose.mulPose(Axis.XP.rotationDegrees(root * -35.0F * k));
                pose.mulPose(Axis.YP.rotationDegrees(side * -45.0F));
                pose.translate(0.0F, -0.25F * root * k, 0.0F);
            }
            case "Stab" -> {
                pose.translate(side * -0.08F * root * k, 0.04F * root * k, -0.45F * root * k);
                pose.mulPose(Axis.XP.rotationDegrees(-18.0F * root * k));
            }
            case "Spin" -> {
                pose.translate(side * -0.1F * root * k, 0.05F * root * k, -0.1F * sine * k);
                pose.mulPose(Axis.YP.rotationDegrees(side * -360.0F * progress));
            }
            case "Swirl" -> {
                pose.translate(side * -0.15F * root * k, 0.08F * root * k, -0.1F * sine * k);
                pose.mulPose(Axis.ZP.rotationDegrees(side * -360.0F * progress));
            }
            case "Chop" -> {
                pose.translate(0.0F, 0.18F * root * k, -0.08F * sine * k);
                pose.mulPose(Axis.XP.rotationDegrees(-95.0F * root * k));
            }
            default -> {
                return false;
            }
        }
        return true;
    }
}
