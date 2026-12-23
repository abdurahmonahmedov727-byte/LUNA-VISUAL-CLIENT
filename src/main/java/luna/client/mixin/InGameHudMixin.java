package luna.client.mixin;

import luna.client.Modules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class InGameHudMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void luna$crosshair(DrawContext ctx, RenderTickCounter tick, CallbackInfo ci) {
        if (!Modules.CROSSHAIR.enabled || !MinecraftClient.getInstance().options.getPerspective().isFirstPerson()) return;
        int x = ctx.getScaledWindowWidth() / 2, y = ctx.getScaledWindowHeight() / 2, c = Modules.color(0);
        ctx.fill(x - 6, y, x - 2, y + 1, c);
        ctx.fill(x + 3, y, x + 7, y + 1, c);
        ctx.fill(x, y - 6, x + 1, y - 2, c);
        ctx.fill(x, y + 3, x + 1, y + 7, c);
        ctx.fill(x, y, x + 1, y + 1, 0xFFFFFFFF);
        ci.cancel();
    }
}
