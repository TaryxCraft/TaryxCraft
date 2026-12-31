package taryx;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class Module {
    public String id;
    public boolean enabled;
    public int x, y;
    public float scale = 1f;
    public boolean noBg;
    public int a, b;   // crosshair gap and thickness
    public transient int w = 60, h = 16;
    transient String cat;
    transient Supplier<String> text;   // set for HUD text modules
    transient Consumer<Boolean> toggle; // set for setting modules

    Module(String cat, String id) { this.cat = cat; this.id = id; }

    boolean onHud() { return text != null || id.equals("Keystrokes"); }
}
