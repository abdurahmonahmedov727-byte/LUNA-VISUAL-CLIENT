package luna.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;

public class Luna implements ClientModInitializer {
    public static KeyBinding menuKey, zoomKey;

    @Override
    public void onInitializeClient() {
        Modules.load();
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("Меню Луны", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "Луна"));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("Зум", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, "Луна"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) client.setScreen(new LunaScreen());
            if (Modules.SPRINT.enabled && client.player != null && client.currentScreen == null
                    && client.options.forwardKey.isPressed()) {
                client.options.sprintKey.setPressed(true);
            }
        });

        HudRenderCallback.EVENT.register((ctx, tick) -> Hud.render(ctx));

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient && Modules.PARTICLES.enabled) {
                MinecraftClient mc = MinecraftClient.getInstance();
                mc.particleManager.addEmitter(entity, ParticleTypes.END_ROD);
                mc.particleManager.addEmitter(entity, ParticleTypes.ENCHANTED_HIT);
            }
            return ActionResult.PASS;
        });
    }
}
