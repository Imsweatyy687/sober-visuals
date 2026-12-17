package dev.sobervisuals;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class VisualsScreen extends Screen {
    private static final int X = 20, Y = 20, W = 120, H = 16;

    public VisualsScreen() {
        super(Component.literal("Sober Visuals"));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        g.fill(X, Y, X + W, Y + H + 2, 0xFF12121C);
        g.text(font, "Visuals", X + 6, Y + 5, 0xFFFFFFFF, false);
        for (int i = 0; i < SoberVisuals.NAMES.length; i++) {
            int top = Y + H + 2 + i * H;
            boolean hover = mouseX >= X && mouseX < X + W && mouseY >= top && mouseY < top + H;
            int color = SoberVisuals.ON[i] ? 0xFF3B2F8F : hover ? 0xFF262636 : 0xFF1A1A26;
            g.fill(X, top, X + W, top + H, color);
            g.text(font, SoberVisuals.NAMES[i], X + 6, top + 4, 0xFFE0E0F0, false);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double row = Math.floor((event.y() - (Y + H + 2)) / H);
        if (event.button() == 0 && event.x() >= X && event.x() < X + W && row >= 0 && row < SoberVisuals.NAMES.length) {
            SoberVisuals.ON[(int) row] ^= true;
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
