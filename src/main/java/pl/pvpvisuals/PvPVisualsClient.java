package pl.pvpvisuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class PvPVisualsClient implements ClientModInitializer {
    public static boolean enabled = true;
    private static KeyBinding toggleKey;

    @Override
    public void onInitializeClient() {
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("pvpvisuals", "main"));
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.pvpvisuals.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));

        Config.load();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) enabled = !enabled;
            HudPanels.tick(client);
        });

        HudElementRegistry.addLast(Identifier.of("pvpvisuals", "hud"), (ctx, tickCounter) -> {
            if (enabled) HudPanels.render(ctx, MinecraftClient.getInstance());
        });

        // Cosmetic only: particles spawned locally on your own screen when you hit something.
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (enabled && world.isClient() && entity instanceof LivingEntity) {
                double x = entity.getX(), y = entity.getBodyY(0.5), z = entity.getZ();
                for (int i = 0; i < 18; i++) {
                    world.addParticleClient(ParticleTypes.TOTEM_OF_UNDYING, x, y, z,
                            (world.random.nextDouble() - 0.5) * 0.9,
                            (world.random.nextDouble() - 0.2) * 0.9,
                            (world.random.nextDouble() - 0.5) * 0.9);
                }
                for (int i = 0; i < 6; i++) {
                    world.addParticleClient(ParticleTypes.END_ROD, x, y, z,
                            (world.random.nextDouble() - 0.5) * 0.4,
                            world.random.nextDouble() * 0.4,
                            (world.random.nextDouble() - 0.5) * 0.4);
                }
            }
            return ActionResult.PASS;
        });
    }
}
