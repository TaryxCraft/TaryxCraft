package taryx;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public class Draw {
    static final int BG = 0xC0101010, PANEL = 0xE6181220, HEAD = 0xF2120C1A, ROW = 0xFF15101C, WHITE = 0xFFFFFFFF, BLACK = 0xFF000000, GREY = 0xFF807888;
    static final String[] THEMES = {"Pink", "Mono", "Blue", "Red", "Green"};
    static final int[] COLORS = {0xFFE07AD4, 0xFFFFFFFF, 0xFF5AA8FF, 0xFFFF6B6B, 0xFF6BE08A};
    static final int[] TEXT = {0xFFFFFFFF, 0xFFE07AD4, 0xFFB98CFF, 0xFF5AA8FF, 0xFF5AE0E0, 0xFF6BE08A, 0xFFFFE066, 0xFFFFA050, 0xFFFF6B6B, 0xFF909090};

    static int accent() { return COLORS[Math.floorMod(TaryxClient.get("Theme").x, COLORS.length)]; }

    /** Draws at real screen pixels with soft edges, so corners are not blocky. */
    /** Blends two ARGB colors, t from 0 to 1. */
    static int mix(int from, int to, float t) {
        int out = 0;
        for (int shift = 0; shift < 32; shift += 8) {
            int a = (from >>> shift) & 255, b = (to >>> shift) & 255;
            out |= Math.round(a + (b - a) * t) << shift;
        }
        return out;
    }

    static void shadow(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        for (int i = 5; i > 0; i--) round(g, x - i, y - i + 2, w + i * 2, h + i * 2, 0x10000000);
    }

    static void round(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        float s = (float) net.minecraft.client.Minecraft.getInstance().getWindow().getGuiScale();
        int pw = Math.round(w * s), ph = Math.round(h * s);
        int r = Math.round(Math.min(5f, Math.min(w, h) / 2f) * s);
        g.pose().pushMatrix();
        g.pose().translate((float) x, (float) y);
        g.pose().scale(1f / s);
        for (int i = 0; i < r; i++) {
            double d = r - i - 0.5;
            double edge = r - Math.sqrt(r * r - d * d);
            int in = (int) Math.ceil(edge);
            int alpha = (int) ((color >>> 24) * (in - edge));
            int soft = (color & 0xFFFFFF) | (alpha << 24);
            for (int row : new int[] {i, ph - i - 1}) {
                g.fill(in, row, pw - in, row + 1, color);
                if (in > 0) {
                    g.fill(in - 1, row, in, row + 1, soft);
                    g.fill(pw - in, row, pw - in + 1, row + 1, soft);
                }
            }
        }
        g.fill(0, r, pw, ph - r, color);
        g.pose().popMatrix();
    }
}
