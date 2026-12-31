package taryx;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public class Draw {
    static final int BG = 0xC0101010, PANEL = 0xE6181220, HEAD = 0xF2120C1A, ROW = 0xFF15101C, WHITE = 0xFFFFFFFF, BLACK = 0xFF000000, GREY = 0xFF807888;
    static final String[] THEMES = {"Pink", "Mono", "Blue"};
    static final int[] COLORS = {0xFFE07AD4, 0xFFFFFFFF, 0xFF5AA8FF};

    static int accent() { return COLORS[Math.floorMod(TaryxClient.get("Theme").x, COLORS.length)]; }

    static void round(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        int r = Math.min(5, Math.min(w, h) / 2);
        for (int i = 0; i < r; i++) {
            double d = r - i - 0.5;
            int in = r - (int) Math.round(Math.sqrt(r * r - d * d));
            g.fill(x + in, y + i, x + w - in, y + i + 1, color);
            g.fill(x + in, y + h - i - 1, x + w - in, y + h - i, color);
        }
        g.fill(x, y + r, x + w, y + h - r, color);
    }
}
