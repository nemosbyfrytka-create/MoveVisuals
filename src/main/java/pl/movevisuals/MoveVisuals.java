package pl.movevisuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;

public class MoveVisuals implements ClientModInitializer {
    public static Config config;

    @Override
    public void onInitializeClient() {
        config = Config.load();

        KeyBinding menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.movevisuals.menu", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_GRAVE_ACCENT, "category.movevisuals"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new MenuScreen());
            }
            KillEffects.tick(client);
            JumpCircles.tick(client);
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient()) {
                if (TestNpc.is(entity)) {
                    // FAIL = nic nie jest wysyłane na serwer
                    player.swingHand(hand);
                    KillEffects.spawn((LivingEntity) entity, System.currentTimeMillis());
                    TestNpc.remove();
                    return ActionResult.FAIL;
                }
                KillEffects.onAttack(entity);
            }
            return ActionResult.PASS;
        });

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, ctx) -> {
            if (renderer instanceof PlayerEntityRenderer playerRenderer) {
                helper.register(new CosmeticsFeature(playerRenderer));
                KillEffects.wide = new PlayerEntityModel(ctx.getPart(EntityModelLayers.PLAYER), false);
                KillEffects.slim = new PlayerEntityModel(ctx.getPart(EntityModelLayers.PLAYER_SLIM), true);
            }
        });

        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            KillEffects.render(context);
            JumpCircles.render(context);
        });
    }
}
