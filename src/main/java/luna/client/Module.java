package luna.client;

public class Module {
    public final String id, name;
    public boolean enabled;
    public final boolean hud;
    public int x, y, w, h;

    Module(String id, String name, boolean enabled) { this(id, name, enabled, false, 0, 0); }

    Module(String id, String name, boolean enabled, int x, int y) { this(id, name, enabled, true, x, y); }

    private Module(String id, String name, boolean enabled, boolean hud, int x, int y) {
        this.id = id; this.name = name; this.enabled = enabled; this.hud = hud; this.x = x; this.y = y;
    }
}
