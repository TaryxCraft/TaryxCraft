package taryx;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Module toggles plus HUD editor: drag to move, scroll to resize, double-click to reset size. */
public class MenuScreen extends Screen {
    private Module dragging, selected;
    private double offX, offY;

    MenuScreen() { super(Component.literal("TaryxClient")); }

    private int left() { return width / 2 - 80; }
    private int top() { return height / 2 - 70; }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        int x = left(), y = top();
        Draw.round(g, x, y, 160, 140, Draw.PANEL);
        g.text(font, "TARYX CLIENT", x + 10, y + 10, Draw.WHITE, false);
        int row = y + 28;
        for (Module m : TaryxClient.MODULES) {
            boolean hover = mouseX >= x + 8 && mouseX < x + 152 && mouseY >= row && mouseY < row + 20;
            Draw.round(g, x + 8, row, 144, 20, hover ? 0xFF2C2C2C : 0xFF1E1E1E);
            g.text(font, m.id, x + 14, row + 6, Draw.WHITE, false);
            Draw.round(g, x + 120, row + 4, 26, 12, m.enabled ? Draw.WHITE : 0xFF444444);
            Draw.round(g, x + (m.enabled ? 136 : 122), row + 6, 8, 8, m.enabled ? Draw.BLACK : Draw.GREY);
            row += 24;
        }
        g.text(font, "Drag HUD, scroll = size", x + 6, y + 126, Draw.GREY, false);
        for (Module m : TaryxClient.MODULES) if (m.enabled) {
            if (m == selected) Draw.round(g, m.x - 2, m.y - 2, (int) (m.w * m.scale) + 4, (int) (m.h * m.scale) + 4, 0x80FFFFFF);
            Hud.draw(g, m);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean doubleClick) {
        for (Module m : TaryxClient.MODULES) {
            if (m.enabled && e.x() >= m.x && e.x() < m.x + m.w * m.scale && e.y() >= m.y && e.y() < m.y + m.h * m.scale) {
                dragging = selected = m;
                if (doubleClick) m.scale = 1f;
                offX = e.x() - m.x; offY = e.y() - m.y;
                return true;
            }
        }
        int row = top() + 28;
        for (Module m : TaryxClient.MODULES) {
            if (e.x() >= left() + 8 && e.x() < left() + 152 && e.y() >= row && e.y() < row + 20) {
                m.enabled = !m.enabled;
                Config.save();
                return true;
            }
            row += 24;
        }
        return super.mouseClicked(e, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
        if (dragging == null) return super.mouseDragged(e, dx, dy);
        dragging.x = (int) (e.x() - offX);
        dragging.y = (int) (e.y() - offY);
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent e) {
        if (dragging != null) { dragging = null; Config.save(); }
        return super.mouseReleased(e);
    }

    @Override
    public boolean keyPressed(KeyEvent e) {
        if (TaryxClient.OPEN.matches(e)) { onClose(); return true; }
        return super.keyPressed(e);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (selected == null) return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
        selected.scale = Math.max(0.5f, Math.min(3f, selected.scale + (float) Math.signum(scrollY) * 0.1f));
        Config.save();
        return true;
    }

    @Override
    public void onClose() { Config.save(); super.onClose(); }

    @Override
    public boolean isPauseScreen() { return false; }
}
