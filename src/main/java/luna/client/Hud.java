package luna.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import org.lwjgl.glfw.GLFW;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public final class Hud {
    private static final int BG = 0xA0101018;
    private static final Deque<Long> LEFT = new ArrayDeque<>(), RIGHT = new ArrayDeque<>();
    private static boolean leftDown, rightDown;

    public static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        boolean editing = mc.currentScreen instanceof LunaScreen;
        trackClicks(mc);

        if (Modules.WATERMARK.enabled) label(ctx, Modules.WATERMARK, "☽ LUNA VISUAL CLIENT  v1.0");
        if (Modules.INFO.enabled) {
            PlayerListEntry e = mc.getNetworkHandler() == null ? null : mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            label(ctx, Modules.INFO, "FPS " + mc.getCurrentFps() + "  |  Пинг " + (e == null ? 0 : e.getLatency()));
        }
        if (Modules.COORDS.enabled) label(ctx, Modules.COORDS, String.format("XYZ %d %d %d  %s",
                mc.player.getBlockX(), mc.player.getBlockY(), mc.player.getBlockZ(),
                mc.player.getHorizontalFacing().asString().toUpperCase(Locale.ROOT)));
        if (Modules.SPEED.enabled) {
            double dx = mc.player.getX() - mc.player.prevX, dz = mc.player.getZ() - mc.player.prevZ;
            label(ctx, Modules.SPEED, String.format("%.1f бл/с", Math.sqrt(dx * dx + dz * dz) * 20));
        }
        if (Modules.CLOCK.enabled) label(ctx, Modules.CLOCK, LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
        if (Modules.KEYS.enabled) keys(ctx, mc, Modules.KEYS);
        if (Modules.ARMOR.enabled) armor(ctx, mc, Modules.ARMOR, editing);
        if (Modules.EFFECTS.enabled) effects(ctx, mc, Modules.EFFECTS, editing);
        if (Modules.TARGET.enabled) target(ctx, mc, Modules.TARGET, editing);
        if (Modules.LIST.enabled) list(ctx, mc, Modules.LIST);
    }

    private static void panel(DrawContext ctx, int x, int y, int w, int h) {
        ctx.fill(x + 1, y, x + w - 1, y + h, BG);
        ctx.fill(x, y + 1, x + 1, y + h - 1, BG);
        ctx.fill(x + w - 1, y + 1, x + w, y + h - 1, BG);
        for (int i = 1; i < w - 1; i++) ctx.fill(x + i, y, x + i + 1, y + 1, Modules.color(i * 15));
    }

    private static void text(DrawContext ctx, String s, int x, int y, int color) {
        ctx.drawText(MinecraftClient.getInstance().textRenderer, s, x, y, color, true);
    }

    private static void label(DrawContext ctx, Module m, String s) {
        m.w = MinecraftClient.getInstance().textRenderer.getWidth(s) + 12;
        m.h = 16;
        panel(ctx, m.x, m.y, m.w, m.h);
        text(ctx, s, m.x + 6, m.y + 4, Modules.color(0));
    }

    private static void trackClicks(MinecraftClient mc) {
        long window = mc.getWindow().getHandle(), now = System.currentTimeMillis();
        boolean l = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean r = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        if (l && !leftDown) LEFT.add(now);
        if (r && !rightDown) RIGHT.add(now);
        leftDown = l;
        rightDown = r;
        while (!LEFT.isEmpty() && now - LEFT.peek() > 1000) LEFT.poll();
        while (!RIGHT.isEmpty() && now - RIGHT.peek() > 1000) RIGHT.poll();
    }

    private static void key(DrawContext ctx, String s, int x, int y, int w, boolean down) {
        ctx.fill(x, y, x + w, y + 20, down ? Modules.color(0) : BG);
        int tw = MinecraftClient.getInstance().textRenderer.getWidth(s);
        text(ctx, s, x + (w - tw) / 2, y + 6, down ? 0xFF101018 : 0xFFFFFFFF);
    }

    private static void keys(DrawContext ctx, MinecraftClient mc, Module m) {
        int x = m.x, y = m.y;
        m.w = 64; m.h = 75;
        key(ctx, "W", x + 22, y, 20, mc.options.forwardKey.isPressed());
        key(ctx, "A", x, y + 22, 20, mc.options.leftKey.isPressed());
        key(ctx, "S", x + 22, y + 22, 20, mc.options.backKey.isPressed());
        key(ctx, "D", x + 44, y + 22, 20, mc.options.rightKey.isPressed());
        key(ctx, "ЛКМ " + LEFT.size(), x, y + 44, 31, leftDown);
        key(ctx, "ПКМ " + RIGHT.size(), x + 33, y + 44, 31, rightDown);
        ctx.fill(x, y + 66, x + 64, y + 75, mc.options.jumpKey.isPressed() ? Modules.color(0) : BG);
        ctx.fill(x + 18, y + 70, x + 46, y + 71, 0xFFFFFFFF);
    }

    private static void armor(DrawContext ctx, MinecraftClient mc, Module m, boolean editing) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND};
        m.w = 100; m.h = 22;
        boolean any = false;
        for (EquipmentSlot s : slots) any |= !mc.player.getEquippedStack(s).isEmpty();
        if (!any && !editing) return;
        panel(ctx, m.x, m.y, m.w, m.h);
        for (int i = 0; i < slots.length; i++) {
            ItemStack stack = mc.player.getEquippedStack(slots[i]);
            if (stack.isEmpty()) continue;
            ctx.drawItem(stack, m.x + 3 + i * 19, m.y + 3);
            ctx.drawStackOverlay(mc.textRenderer, stack, m.x + 3 + i * 19, m.y + 3);
        }
    }

    private static void effects(DrawContext ctx, MinecraftClient mc, Module m, boolean editing) {
        List<String> lines = new ArrayList<>();
        for (StatusEffectInstance e : mc.player.getStatusEffects()) {
            int sec = e.getDuration() / 20;
            String time = e.isInfinite() ? "∞" : String.format("%d:%02d", sec / 60, sec % 60);
            lines.add(e.getEffectType().value().getName().getString() + " " + (e.getAmplifier() + 1) + "  " + time);
        }
        if (lines.isEmpty() && editing) lines.add("Эффекты зелий");
        m.w = 40; m.h = lines.size() * 11 + 6;
        if (lines.isEmpty()) return;
        for (String s : lines) m.w = Math.max(m.w, mc.textRenderer.getWidth(s) + 12);
        panel(ctx, m.x, m.y, m.w, m.h);
        for (int i = 0; i < lines.size(); i++) text(ctx, lines.get(i), m.x + 6, m.y + 4 + i * 11, Modules.color(i * 200));
    }

    private static void target(DrawContext ctx, MinecraftClient mc, Module m, boolean editing) {
        m.w = 130; m.h = 34;
        LivingEntity t = mc.targetedEntity instanceof LivingEntity e && !e.isInvisible() ? e : editing ? mc.player : null;
        if (t == null) return;
        panel(ctx, m.x, m.y, m.w, m.h);
        text(ctx, mc.textRenderer.trimToWidth(t.getName().getString(), 118), m.x + 6, m.y + 6, 0xFFFFFFFF);
        float k = Math.min(1f, t.getHealth() / t.getMaxHealth());
        text(ctx, String.format("%.1f ❤", t.getHealth()), m.x + 6, m.y + 17, Modules.color(0));
        ctx.fill(m.x + 6, m.y + 28, m.x + 124, m.y + 31, 0xFF303040);
        ctx.fill(m.x + 6, m.y + 28, m.x + 6 + (int) (118 * k), m.y + 31, Modules.color(500));
    }

    private static void list(DrawContext ctx, MinecraftClient mc, Module m) {
        List<String> names = new ArrayList<>();
        for (Module x : Modules.ALL) if (x.enabled && x != m) names.add(x.name);
        names.sort(Comparator.comparingInt((String s) -> mc.textRenderer.getWidth(s)).reversed());
        m.w = 100; m.h = Math.max(11, names.size() * 11);
        boolean right = m.x > ctx.getScaledWindowWidth() / 2;
        for (int i = 0; i < names.size(); i++) {
            int w = mc.textRenderer.getWidth(names.get(i)) + 8;
            int x = right ? m.x + m.w - w : m.x, y = m.y + i * 11;
            ctx.fill(x, y, x + w, y + 11, BG);
            text(ctx, names.get(i), x + 4, y + 2, Modules.color(i * 180));
        }
    }
}
