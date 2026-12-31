package taryx;

public class Module {
    public String id;
    public boolean enabled = true;
    public int x, y;
    public float scale = 1f;
    public transient int w = 60, h = 16;

    Module(String id, int x, int y) { this.id = id; this.x = x; this.y = y; }
}
