package dev.sobervisuals;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class VisualsScreen extends Screen {
    private static final int X = 20, Y = 20, W = 130, H = 15;

    public VisualsScreen() {
        super(Component.literal("Sober Glint"));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        row(g, Y, 0xFF12121C, "Sober Glint", 6);
        int y = Y + H;
        for (Modules.Module m : Modules.ALL) {
            row(g, y, m.on ? 0xFF3B2F8F : 0xFF1A1A26, m.name, 6);
            y += H;
            if (!m.open) continue;
            for (Modules.Option o : m.options) {
                row(g, y, 0xFF101018, o.name + ": " + o.value(), 14);
                y += H;
            }
        }
        g.text(font, "Right click a visual for settings", X, y + 4, 0xFFAAAAAA, true);
    }

    private void row(GuiGraphicsExtractor g, int y, int color, String label, int indent) {
        g.fill(X, y, X + W, y + H, color);
        g.text(font, label, X + indent, y + 4, 0xFFE0E0F0, false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.x() < X || event.x() >= X + W) return super.mouseClicked(event, doubleClick);
        boolean right = event.button() == 1;
        int y = Y + H;
        for (Modules.Module m : Modules.ALL) {
            if (event.y() >= y && event.y() < y + H) {
                if (right) m.open = !m.open;
                else m.on = !m.on;
                Modules.save();
                return true;
            }
            y += H;
            if (!m.open) continue;
            for (Modules.Option o : m.options) {
                if (event.y() >= y && event.y() < y + H) {
                    o.cycle(right ? -1 : 1);
                    Modules.save();
                    return true;
                }
                y += H;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void removed() {
        Knife.apply(minecraft);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
