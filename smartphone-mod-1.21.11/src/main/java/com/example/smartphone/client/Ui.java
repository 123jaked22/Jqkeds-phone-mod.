package com.example.smartphone.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Every call into the 1.21.11 GuiGraphics drawing API lives here. If a name differs in your exact
 * 26.2 jar (check with `javap -cp <mc.jar> net.minecraft.client.gui.GuiGraphics`),
 * this is the one file to fix.
 */
final class Ui {
    final GuiGraphics g;
    final Font font;

    Ui(GuiGraphics g, Font font) { this.g = g; this.font = font; }

    void rect(int x, int y, int w, int h, int argb) { g.fill(x, y, x + w, y + h, argb); }

    /** Rectangle with 2px stepped corners - the closest thing to rounded without textures. */
    void round(int x, int y, int w, int h, int argb) {
        rect(x + 2, y, w - 4, h, argb);
        rect(x, y + 2, w, h - 4, argb);
        rect(x + 1, y + 1, w - 2, h - 2, argb);
    }

    void text(String s, int x, int y, int argb) { g.drawString(font, s, x, y, argb, false); }

    void center(String s, int cx, int y, int argb) { text(s, cx - font.width(s) / 2, y, argb); }

    int width(String s) { return font.width(s); }
}
