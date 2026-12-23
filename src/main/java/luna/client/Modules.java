package luna.client;

import net.fabricmc.loader.api.FabricLoader;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public final class Modules {
    public static final List<Module> ALL = new ArrayList<>();
    public static final Module WATERMARK = add(new Module("watermark", "Водяной знак", true, 6, 6));
    public static final Module INFO = add(new Module("info", "FPS и пинг", true, 6, 26));
    public static final Module COORDS = add(new Module("coords", "Координаты", true, 6, 46));
    public static final Module SPEED = add(new Module("speed", "Скорость", false, 6, 66));
    public static final Module CLOCK = add(new Module("clock", "Часы", true, 6, 86));
    public static final Module KEYS = add(new Module("keys", "Клавиши и CPS", true, 6, 110));
    public static final Module ARMOR = add(new Module("armor", "Броня", true, 6, 190));
    public static final Module EFFECTS = add(new Module("effects", "Эффекты зелий", true, 6, 220));
    public static final Module TARGET = add(new Module("target", "Target HUD", true, 260, 180));
    public static final Module LIST = add(new Module("list", "Список модулей", true, 360, 6));
    public static final Module CROSSHAIR = add(new Module("crosshair", "Свой прицел", true));
    public static final Module PARTICLES = add(new Module("particles", "Частицы удара", true));
    public static final Module ZOOM = add(new Module("zoom", "Зум (C)", true));
    public static final Module SPRINT = add(new Module("sprint", "Авто-спринт", false));

    public static int theme = 0;
    public static final String[] THEME_NAMES = {"Лунная", "Неон", "Закат", "Радуга"};
    private static final int[][] THEMES = {{0xC9D6FF, 0x8E7CFF}, {0x00F5D4, 0xF15BB5}, {0xFFB347, 0xFF4E88}};

    private static Module add(Module m) { ALL.add(m); return m; }

    /** Плавный перелив цвета; offset сдвигает фазу. */
    public static int color(int offset) {
        double t = (System.currentTimeMillis() + offset) % 4000 / 4000.0;
        if (theme == 3) return 0xFF000000 | java.awt.Color.HSBtoRGB((float) t, 0.55f, 1f);
        double k = (Math.sin(t * Math.PI * 2) + 1) / 2;
        int a = THEMES[theme][0], b = THEMES[theme][1], out = 0xFF000000;
        for (int s = 0; s <= 16; s += 8) {
            int ca = (a >> s) & 255, cb = (b >> s) & 255;
            out |= (int) (ca + (cb - ca) * k) << s;
        }
        return out;
    }

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("luna.properties"); }

    public static void load() {
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(file())) { p.load(r); } catch (IOException e) { return; }
        try {
            theme = Math.floorMod(Integer.parseInt(p.getProperty("theme", "0")), THEME_NAMES.length);
            for (Module m : ALL) {
                String v = p.getProperty(m.id);
                if (v == null) continue;
                String[] s = v.split(",");
                m.enabled = Boolean.parseBoolean(s[0]);
                m.x = Integer.parseInt(s[1]);
                m.y = Integer.parseInt(s[2]);
            }
        } catch (RuntimeException e) { System.err.println("[Luna] конфиг повреждён: " + e); }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("theme", String.valueOf(theme));
        for (Module m : ALL) p.setProperty(m.id, m.enabled + "," + m.x + "," + m.y);
        try (Writer w = Files.newBufferedWriter(file())) { p.store(w, "Luna"); }
        catch (IOException e) { System.err.println("[Luna] не удалось сохранить: " + e); }
    }
}
