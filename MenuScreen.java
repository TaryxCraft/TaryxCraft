package taryx;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Column menu. Left click toggles, right click opens settings. */
public class MenuScreen extends Screen {
    private static final String[] COLS = {"On Screen", "Movement", "Visuals"};
    private final int[] scroll = new int[3];
    private String query = "";
    private Module open, dragging;
    private boolean editing, adding;
    private Module coloring;
    private double offX, offY;
    private final java.util.Map<Module, Float> anim = new java.util.HashMap<>();
    private final long opened = System.currentTimeMillis();
    private long lastFrame = System.currentTimeMillis();

    MenuScreen() { super(Component.literal("TaryxClient")); }

    @Override
    protected void init() {
        EditBox search = new EditBox(font, width / 2 - 80, 6, 160, 16, Component.literal("Search"));
        search.setValue(query);
        search.setHint(Component.literal("Search..."));
        search.setResponder(s -> { query = s.toLowerCase(); java.util.Arrays.fill(scroll, 0); });
        addRenderableWidget(search);
    }

    private int colW() { return Math.min(110, (width - 30) / 3); }
    private int colX(int i) { return width / 2 - (colW() * 3 + 12) / 2 + i * (colW() + 6); }
    private int bottom() { return height - 38; }
    private int rowH(Module m) { return m == open && m.onHud() ? 47 : 17; }

    private static boolean in(double px, double py, int x, int y, int w, int h) {
        return px >= x && px < x + w && py >= y && py < y + h;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        Draw.round(g, 4, height - 20, 80, 16, Draw.HEAD);
        g.text(font, editing ? "Back to menu" : "Edit Screen", 10, height - 16, Draw.accent(), false);
        if (editing) {
            editor(g);
            return;
        }
        long now = System.currentTimeMillis();
        float step = Math.min(1f, (now - lastFrame) / 90f);
        lastFrame = now;
        float open01 = Math.min(1f, (now - opened) / 220f);
        float slide = (1 - open01) * (1 - open01) * (1 - open01) * 24;
        String tip = null;
        if (colX(0) + 80 < width / 2 - 80) {
            g.text(font, "TARYX", 10, 10, Draw.accent(), true);
            g.text(font, "CLIENT", 12 + font.width("TARYX"), 10, Draw.WHITE, true);
        }
        g.pose().pushMatrix();
        g.pose().translate(0f, slide);
        for (int i = 0; i < 3; i++) {
            int x = colX(i), w = colW(), y = 50;
            Draw.shadow(g, x, 26, w, bottom() - 26);
            Draw.round(g, x, 26, w, bottom() - 26, Draw.PANEL);
            Draw.round(g, x, 26, w, 20, Draw.HEAD);
            g.text(font, COLS[i], x + (w - font.width(COLS[i])) / 2, 32, Draw.accent(), false);
            int skip = scroll[i];
            for (Module m : TaryxClient.MODULES) {
                if (!m.cat.equals(COLS[i]) || !m.id.toLowerCase().contains(query)) continue;
                if (skip-- > 0) continue;
                int h = rowH(m);
                if (y + h > bottom() - 2) break;
                boolean hover = in(mouseX, mouseY, x + 4, y, w - 8, h);
                float on = anim.getOrDefault(m, m.enabled ? 1f : 0f);
                on += ((m.enabled ? 1f : 0f) - on) * step;
                anim.put(m, on);
                Draw.round(g, x + 4, y, w - 8, h, hover ? 0xFF241B31 : Draw.ROW);
                if (hover) {
                    g.fill(x + 4, y + 5, x + 5, y + 12, Draw.accent());
                    tip = describe(m.id);
                }
                g.text(font, font.plainSubstrByWidth(m.id, w - 36), x + 9, y + 5, Draw.mix(Draw.GREY, Draw.WHITE, on), false);
                Draw.round(g, x + w - 24, y + 5, 16, 8, Draw.mix(0xFF3A3146, Draw.accent(), on));
                Draw.round(g, x + w - 23 + Math.round(on * 8), y + 6, 6, 6, on > 0.5f && Draw.accent() == Draw.WHITE ? Draw.BLACK : Draw.WHITE);
                if (h > 17) {
                    slider(g, x, y + 18, w, "Size", (m.scale - 0.5f) / 2.5f);
                    g.text(font, (m.noBg ? "✘" : "✔") + " Background", x + 9, y + 36, Draw.WHITE, false);
                }
                y += h + 3;
            }
        }
        g.pose().popMatrix();
        if (tip != null) g.text(font, tip, width / 2 - font.width(tip) / 2, height - 34, Draw.WHITE, true);
        for (int i = 0; i < Draw.THEMES.length; i++) {
            int x = width - 250 + i * 50;
            Draw.round(g, x, height - 20, 46, 16, Draw.HEAD);
            g.text(font, Draw.THEMES[i], x + 8, height - 16, Draw.COLORS[i], false);
        }
    }

    private static String describe(String id) {
        return switch (id) {
            case "Keystrokes" -> "Shows the keys and mouse buttons you press";
            case "CPS" -> "Your clicks per second";
            case "FPS" -> "Frames per second";
            case "Coordinates" -> "Your X, Y and Z position";
            case "Ping" -> "Delay to the server";
            case "Direction" -> "The way you are facing";
            case "Speedometer" -> "Horizontal speed in blocks per second";
            case "Toggle Sprint" -> "Keeps sprint held for you";
            case "Auto Jump" -> "Minecraft's own auto jump";
            case "Trails" -> "Particles behind you as you move";
            case "China Hat" -> "Particle ring above your head";
            case "Jump Effects" -> "Particle ring when you jump";
            case "Clear Weather" -> "Hides rain and thunder for you";
            case "No Damage Tilt" -> "Stops the screen tilting when hurt";
            default -> id;
        };
    }

    private List<Module> addable() {
        List<Module> list = new ArrayList<>();
        for (Module m : TaryxClient.MODULES) if (m.onHud() && !m.enabled && m.id.toLowerCase().contains(query)) list.add(m);
        return list;
    }

    private void editor(GuiGraphicsExtractor g) {
        for (Module m : TaryxClient.MODULES) if (m.enabled && m.onHud()) {
            Hud.draw(g, m);
            int bx = buttonX(m);
            Draw.round(g, bx, m.y, 12, 12, 0xFFE05050);
            g.text(font, "x", bx + 4, m.y + 2, Draw.WHITE, false);
            Draw.round(g, bx + 14, m.y, 12, 12, Draw.HEAD);
            Draw.round(g, bx + 17, m.y + 3, 6, 6, Draw.TEXT[Math.floorMod(m.color, Draw.TEXT.length)]);
        }
        if (coloring != null) {
            int x = width / 2 - 80, y = height / 2 + 20;
            Draw.round(g, x - 6, y - 16, 172, 36, Draw.PANEL);
            g.text(font, "Color: " + coloring.id, x, y - 12, Draw.WHITE, false);
            for (int i = 0; i < Draw.TEXT.length; i++) Draw.round(g, x + i * 16, y, 14, 14, Draw.TEXT[i]);
        }
        Draw.round(g, width / 2 - 30, height / 2 - 10, 60, 20, Draw.accent());
        g.text(font, adding ? "Close" : "+ Add", width / 2 - font.width(adding ? "Close" : "+ Add") / 2, height / 2 - 4, Draw.BLACK, false);
        if (adding) {
            int n = 0;
            for (Module m : addable()) {
                int x = width / 2 - 102 + (n % 2) * 104, y = 28 + (n / 2) * 14;
                Draw.round(g, x, y, 100, 12, Draw.HEAD);
                g.text(font, m.id, x + 6, y + 2, Draw.WHITE, false);
                n++;
            }
        }
    }

    private int buttonX(Module m) {
        int right = m.x + (int) (m.w * m.scale) + 3;
        return right + 26 > width ? m.x - 29 : right;
    }

    private boolean editorClick(MouseButtonEvent e, boolean doubleClick) {
        if (in(e.x(), e.y(), width / 2 - 30, height / 2 - 10, 60, 20)) {
            adding = !adding;
            coloring = null;
            return true;
        }
        if (adding) {
            int n = 0;
            for (Module m : addable()) {
                if (in(e.x(), e.y(), width / 2 - 102 + (n % 2) * 104, 28 + (n / 2) * 14, 100, 12)) {
                    m.enabled = true;
                    adding = false;
                    Config.save();
                    return true;
                }
                n++;
            }
        }
        if (coloring != null) for (int i = 0; i < Draw.TEXT.length; i++) if (in(e.x(), e.y(), width / 2 - 80 + i * 16, height / 2 + 20, 14, 14)) {
            coloring.color = i;
            coloring = null;
            Config.save();
            return true;
        }
        for (Module m : TaryxClient.MODULES) if (m.enabled && m.onHud()) {
            int bx = buttonX(m);
            if (in(e.x(), e.y(), bx, m.y, 12, 12)) {
                m.enabled = false;
                coloring = null;
                Config.save();
                return true;
            }
            if (in(e.x(), e.y(), bx + 14, m.y, 12, 12)) {
                coloring = m;
                adding = false;
                return true;
            }
            if (in(e.x(), e.y(), m.x, m.y, (int) (m.w * m.scale), (int) (m.h * m.scale))) {
                dragging = m;
                offX = e.x() - m.x; offY = e.y() - m.y;
                return true;
            }
        }
        return super.mouseClicked(e, doubleClick);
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
        if (editing) return editorClick(e, doubleClick);
        for (int i = 0; i < Draw.THEMES.length; i++) if (in(e.x(), e.y(), width - 250 + i * 50, height - 20, 46, 16)) {
            TaryxClient.get("Theme").x = i;
            Config.save();
            return true;
        }
        for (int i = 0; i < 3; i++) {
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
        } else for (int i = 0; i < 3; i++) if (in(mouseX, mouseY, colX(i), 26, colW(), bottom() - 26)) {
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
