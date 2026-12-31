package taryx;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Column menu. Left click toggles, right click opens settings. */
public class MenuScreen extends Screen {
    private static final String[] COLS = {"Combat", "Movement", "Player", "Misc"};
    private final int[] scroll = new int[4];
    private String query = "";
    private Module open, dragging;
    private boolean editing;
    private double offX, offY;

    MenuScreen() { super(Component.literal("TaryxClient")); }

    @Override
    protected void init() {
        EditBox search = new EditBox(font, width / 2 - 80, 6, 160, 16, Component.literal("Search"));
        search.setValue(query);
        search.setHint(Component.literal("Search..."));
        search.setResponder(s -> { query = s.toLowerCase(); java.util.Arrays.fill(scroll, 0); });
        addRenderableWidget(search);
    }

    private int colW() { return Math.min(110, (width - 30) / 4); }
    private int colX(int i) { return width / 2 - (colW() * 4 + 18) / 2 + i * (colW() + 6); }
    private int bottom() { return height - 26; }
    private int rowH(Module m) { return m != open ? 17 : m.id.equals("Crosshair") ? 57 : m.onHud() ? 47 : 17; }

    private static boolean in(double px, double py, int x, int y, int w, int h) {
        return px >= x && px < x + w && py >= y && py < y + h;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        Draw.round(g, 4, height - 20, 80, 16, Draw.HEAD);
        g.text(font, editing ? "Back to menu" : "HUD Editor", 10, height - 16, Draw.accent(), false);
        if (editing) {
            for (Module m : TaryxClient.MODULES) if (m.enabled && m.onHud()) Hud.draw(g, m);
            g.text(font, "Drag to move, scroll to resize", width / 2 - 75, 28, Draw.WHITE, true);
            return;
        }
        for (int i = 0; i < 4; i++) {
            int x = colX(i), w = colW(), y = 50 - 0;
            Draw.round(g, x, 26, w, bottom() - 26, Draw.PANEL);
            Draw.round(g, x, 26, w, 20, Draw.HEAD);
            g.text(font, COLS[i], x + (w - font.width(COLS[i])) / 2, 32, Draw.accent(), false);
            int skip = scroll[i];
            for (Module m : TaryxClient.MODULES) {
                if (!m.cat.equals(COLS[i]) || !m.id.toLowerCase().contains(query)) continue;
                if (skip-- > 0) continue;
                int h = rowH(m);
                if (y + h > bottom() - 2) break;
                Draw.round(g, x + 4, y, w - 8, h, Draw.ROW);
                g.text(font, font.plainSubstrByWidth(m.id, w - 24), x + 9, y + 5, m.enabled ? Draw.accent() : Draw.GREY, false);
                Draw.round(g, x + w - 12, y + 7, 4, 4, m.enabled ? 0xFF60E070 : 0xFFE05050);
                if (h > 17) {
                    if (m.id.equals("Crosshair")) {
                        slider(g, x, y + 18, w, "Gap", m.a / 8f);
                        slider(g, x, y + 37, w, "Thickness", m.b / 3f);
                    } else {
                        slider(g, x, y + 18, w, "Size", (m.scale - 0.5f) / 2.5f);
                        g.text(font, (m.noBg ? "✘" : "✔") + " Background", x + 9, y + 36, Draw.WHITE, false);
                    }
                }
                y += h + 3;
            }
        }
        for (int i = 0; i < Draw.THEMES.length; i++) {
            int x = width - 150 + i * 50;
            Draw.round(g, x, height - 20, 46, 16, Draw.HEAD);
            g.text(font, Draw.THEMES[i], x + 8, height - 16, Draw.COLORS[i], false);
        }
    }

    private void slider(GuiGraphicsExtractor g, int x, int y, int w, String name, float value) {
        g.text(font, name, x + 9, y, Draw.WHITE, false);
        g.fill(x + 9, y + 11, x + w - 9, y + 14, 0xFF332A3D);
        int end = x + 9 + (int) ((w - 18) * Math.max(0, Math.min(1, value)));
        g.fill(x + 9, y + 11, end, y + 14, Draw.accent());
        Draw.round(g, end - 3, y + 9, 6, 6, Draw.WHITE);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean doubleClick) {
        if (in(e.x(), e.y(), 4, height - 20, 80, 16)) { editing = !editing; return true; }
        if (editing) {
            for (Module m : TaryxClient.MODULES) {
                if (m.enabled && m.onHud() && in(e.x(), e.y(), m.x, m.y, (int) (m.w * m.scale), (int) (m.h * m.scale))) {
                    dragging = m;
                    offX = e.x() - m.x; offY = e.y() - m.y;
                    return true;
                }
            }
            return super.mouseClicked(e, doubleClick);
        }
        for (int i = 0; i < Draw.THEMES.length; i++) if (in(e.x(), e.y(), width - 150 + i * 50, height - 20, 46, 16)) {
            TaryxClient.get("Theme").x = i;
            Config.save();
            return true;
        }
        for (int i = 0; i < 4; i++) {
            int x = colX(i), w = colW(), y = 50, skip = scroll[i];
            for (Module m : TaryxClient.MODULES) {
                if (!m.cat.equals(COLS[i]) || !m.id.toLowerCase().contains(query)) continue;
                if (skip-- > 0) continue;
                int h = rowH(m);
                if (y + h > bottom() - 2) break;
                if (in(e.x(), e.y(), x + 4, y, w - 8, h)) {
                    double part = Math.max(0, Math.min(1, (e.x() - x - 9) / (w - 18)));
                    if (e.y() < y + 17) {
                        if (e.button() == InputConstants.MOUSE_BUTTON_RIGHT) open = open == m ? null : m;
                        else {
                            m.enabled = !m.enabled;
                            if (m.toggle != null) m.toggle.accept(m.enabled);
                        }
                    } else if (m.id.equals("Crosshair")) {
                        if (e.y() < y + 35) m.a = (int) Math.round(part * 8);
                        else m.b = (int) Math.round(part * 3);
                    } else if (e.y() < y + 34) m.scale = 0.5f + (float) part * 2.5f;
                    else m.noBg = !m.noBg;
                    Config.save();
                    return true;
                }
                y += h + 3;
            }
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
    public boolean mouseScrolled(double mouseX, double mouseY, double sx, double sy) {
        int step = (int) Math.signum(sy);
        if (editing) {
            for (Module m : TaryxClient.MODULES) if (m.enabled && m.onHud() && in(mouseX, mouseY, m.x, m.y, (int) (m.w * m.scale), (int) (m.h * m.scale))) {
                m.scale = Math.max(0.5f, Math.min(3f, m.scale + step * 0.1f));
                Config.save();
            }
        } else for (int i = 0; i < 4; i++) if (in(mouseX, mouseY, colX(i), 26, colW(), bottom() - 26)) {
            scroll[i] = Math.max(0, Math.min(40, scroll[i] - step));
        }
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent e) {
        if (TaryxClient.OPEN.matches(e)) { onClose(); return true; }
        return super.keyPressed(e);
    }

    @Override
    public void onClose() { Config.save(); super.onClose(); }

    @Override
    public boolean isPauseScreen() { return false; }
}
