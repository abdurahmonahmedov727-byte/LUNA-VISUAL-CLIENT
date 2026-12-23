package luna.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class LunaScreen extends Screen {
    private static final int W = 270, ROW = 22;
    private Module dragged;
    private int offX, offY;

    public LunaScreen() { super(Text.literal("LUNA VISUAL CLIENT")); }

    private int left() { return (width - W) / 2; }
    private int top() { return (height - panelH()) / 2; }
    private int panelH() { return 58 + (Modules.ALL.size() + 1) / 2 * ROW; }
    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        ctx.fill(0, 0, width, height, 0x60000010);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        int x = left(), y = top();
        ctx.fill(x, y, x + W, y + panelH(), 0xE812121C);
        for (int i = 0; i < W; i++) ctx.fill(x + i, y, x + i + 1, y + 2, Modules.color(i * 12));
        ctx.drawCenteredTextWithShadow(textRenderer, "☽  LUNA VISUAL CLIENT", width / 2, y + 10, Modules.color(0));
        for (int i = 0; i < Modules.ALL.size(); i++) {
            Module m = Modules.ALL.get(i);
            int bx = x + 8 + (i % 2) * 129, by = y + 26 + (i / 2) * ROW;
            boolean hover = in(mx, my, bx, by, 125, 19);
            ctx.fill(bx, by, bx + 125, by + 19, hover ? 0xFF2C2C40 : 0xFF1E1E2C);
            if (m.enabled) ctx.fill(bx, by, bx + 3, by + 19, Modules.color(i * 150));
            ctx.drawTextWithShadow(textRenderer, m.name, bx + 8, by + 6, m.enabled ? 0xFFFFFFFF : 0xFF777788);
        }
        int ty = y + panelH() - 28;
        ctx.fill(x + 8, ty, x + W - 8, ty + 18, 0xFF1E1E2C);
        ctx.drawCenteredTextWithShadow(textRenderer, "Тема: " + Modules.THEME_NAMES[Modules.theme], width / 2, ty + 5, Modules.color(0));
        ctx.drawCenteredTextWithShadow(textRenderer, "Элементы HUD можно перетаскивать мышью", width / 2, y + panelH() + 6, 0xFFAAAAAA);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return false;
        int x = left(), y = top();
        if (in(mx, my, x, y, W, panelH())) {
            for (int i = 0; i < Modules.ALL.size(); i++) {
                if (in(mx, my, x + 8 + (i % 2) * 129, y + 26 + (i / 2) * ROW, 125, 19)) {
                    Modules.ALL.get(i).enabled ^= true;
                    return true;
                }
            }
            if (in(mx, my, x + 8, y + panelH() - 28, W - 16, 18))
                Modules.theme = (Modules.theme + 1) % Modules.THEME_NAMES.length;
            return true;
        }
        for (Module m : Modules.ALL) {
            if (m.hud && m.enabled && in(mx, my, m.x, m.y, m.w, m.h)) {
                dragged = m;
                offX = (int) mx - m.x;
                offY = (int) my - m.y;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragged == null) return false;
        dragged.x = Math.max(0, Math.min(width - dragged.w, (int) mx - offX));
        dragged.y = Math.max(0, Math.min(height - dragged.h, (int) my - offY));
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragged = null;
        return true;
    }

    @Override
    public void removed() { Modules.save(); }

    @Override
    public boolean shouldPause() { return false; }
}
