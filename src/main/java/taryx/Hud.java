package taryx;

import java.util.ArrayDeque;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class Hud {
    private static final ArrayDeque<Long> LEFT = new ArrayDeque<>(), RIGHT = new ArrayDeque<>();
    private static boolean wasL, wasR;

    private static boolean count(ArrayDeque<Long> q, boolean down, boolean was) {
        long now = System.currentTimeMillis();
        if (down && !was) q.add(now);
        while (!q.isEmpty() && now - q.peek() > 1000) q.poll();
        return down;
    }

    static void render(GuiGraphicsExtractor g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        wasL = count(LEFT, mc.options.keyAttack.isDown(), wasL);
        wasR = count(RIGHT, mc.options.keyUse.isDown(), wasR);
        for (Module m : TaryxClient.MODULES) if (m.enabled) draw(g, m);
    }

    static void draw(GuiGraphicsExtractor g, Module m) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (m.id.equals("Keystrokes")) { m.w = 64; m.h = 80; }
        else {
            String s = text(mc, m.id);
            m.w = mc.font.width(s) + 10; m.h = 16;
        }
        // keep the element on screen
        m.x = Math.max(0, Math.min(m.x, g.guiWidth() - (int) (m.w * m.scale)));
        m.y = Math.max(0, Math.min(m.y, g.guiHeight() - (int) (m.h * m.scale)));
        g.pose().pushMatrix();
        g.pose().translate((float) m.x, (float) m.y);
        g.pose().scale(m.scale);
        if (m.id.equals("Keystrokes")) {
            key(g, mc.options.keyUp, "W", 22, 0, 20);
            key(g, mc.options.keyLeft, "A", 0, 22, 20);
            key(g, mc.options.keyDown, "S", 22, 22, 20);
            key(g, mc.options.keyRight, "D", 44, 22, 20);
            key(g, mc.options.keyAttack, "LMB", 0, 44, 31);
            key(g, mc.options.keyUse, "RMB", 33, 44, 31);
            key(g, mc.options.keyJump, "SPACE", 0, 66, 64);
        } else {
            Draw.round(g, 0, 0, m.w, m.h, Draw.BG);
            g.text(mc.font, text(mc, m.id), 5, 4, Draw.WHITE, true);
        }
        g.pose().popMatrix();
    }

    private static String text(Minecraft mc, String id) {
        return switch (id) {
            case "FPS" -> mc.getFps() + " FPS";
            case "CPS" -> LEFT.size() + " | " + RIGHT.size() + " CPS";
            default -> "XYZ " + mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ();
        };
    }

    private static void key(GuiGraphicsExtractor g, KeyMapping k, String label, int x, int y, int w) {
        Minecraft mc = Minecraft.getInstance();
        boolean down = k.isDown();
        int h = y == 66 ? 14 : 20;
        Draw.round(g, x, y, w, h, down ? Draw.WHITE : Draw.BG);
        g.text(mc.font, label, x + (w - mc.font.width(label)) / 2, y + (h - 8) / 2, down ? Draw.BLACK : Draw.WHITE, false);
    }
}
