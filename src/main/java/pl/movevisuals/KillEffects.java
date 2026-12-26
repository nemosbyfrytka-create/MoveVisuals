package pl.movevisuals;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Hologram ze skinem ofiary, który unosi się i powoli znika. */
public final class KillEffects {
    private static final long DURATION = 2500;

    public static PlayerEntityModel wide, slim;

    private record Ghost(Vec3d pos, float yaw, Identifier skin, boolean isSlim, long start) {}

    private static final Map<LivingEntity, Long> attacked = new HashMap<>();
    private static final List<Ghost> ghosts = new ArrayList<>();
    private static Object lastWorld;

    public static void onAttack(Entity entity) {
        if (entity instanceof LivingEntity living && !living.isDead()) {
            attacked.put(living, System.currentTimeMillis());
        }
    }

    public static void tick(MinecraftClient client) {
        if (client.world != lastWorld) {
            attacked.clear();
            ghosts.clear();
            lastWorld = client.world;
        }
        long now = System.currentTimeMillis();
        attacked.entrySet().removeIf(entry -> {
            LivingEntity e = entry.getKey();
            if (e.isDead()) {
                spawn(e, now);
                return true;
            }
            return now - entry.getValue() > 5000 || e.isRemoved();
        });
        ghosts.removeIf(g -> now - g.start > DURATION);
    }

    static void spawn(LivingEntity e, long now) {
        if (!MoveVisuals.config.killHologram) return;
        Identifier skin = Identifier.ofVanilla("textures/entity/player/wide/steve.png");
        boolean isSlim = false;
        if (e instanceof AbstractClientPlayerEntity player) {
            SkinTextures textures = player.getSkinTextures();
            skin = textures.texture();
            isSlim = textures.model() == SkinTextures.Model.SLIM;
        } else if (!MoveVisuals.config.mobHologram) {
            return;
        }
        ghosts.add(new Ghost(e.getPos(), e.getBodyYaw(), skin, isSlim, now));
    }

    public static void render(WorldRenderContext context) {
        if (ghosts.isEmpty() || wide == null || context.consumers() == null) return;
        MatrixStack matrices = context.matrixStack();
        Vec3d camera = context.camera().getPos();
        long now = System.currentTimeMillis();

        for (Ghost g : ghosts) {
            float t = Math.min(1f, (now - g.start) / (float) DURATION);
            int alpha = (int) ((1 - t) * 180);
            if (alpha < 5) continue;

            matrices.push();
            matrices.translate(g.pos.x - camera.x, g.pos.y - camera.y + t * 1.2, g.pos.z - camera.z);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180 - g.yaw + t * 90));
            matrices.scale(-0.9375f, -0.9375f, 0.9375f);
            matrices.translate(0, -1.501f, 0);

            VertexConsumer vc = context.consumers().getBuffer(RenderLayer.getEntityTranslucent(g.skin));
            (g.isSlim ? slim : wide).render(matrices, vc, LightmapTextureManager.MAX_LIGHT_COORDINATE,
                    OverlayTexture.DEFAULT_UV, alpha << 24 | 0x9FFFD0);
            matrices.pop();
        }
    }
}
