package pl.movevisuals;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

public final class JumpCircles {
    private static final long DURATION = 900;

    private record Circle(Vec3d pos, long start) {}

    private static final List<Circle> circles = new ArrayList<>();
    private static boolean wasOnGround;
    private static Vec3d lastPos;

    public static void tick(MinecraftClient client) {
        long now = System.currentTimeMillis();
        circles.removeIf(c -> now - c.start > DURATION);
        if (client.player == null) {
            circles.clear();
            return;
        }
        boolean onGround = client.player.isOnGround();
        if (MoveVisuals.config.jumpCircles && wasOnGround && !onGround
                && client.player.getVelocity().y > 0 && lastPos != null) {
            circles.add(new Circle(lastPos, now));
        }
        wasOnGround = onGround;
        lastPos = client.player.getPos();
    }

    public static void render(WorldRenderContext context) {
        if (circles.isEmpty() || context.consumers() == null) return;
        MatrixStack matrices = context.matrixStack();
        Vec3d camera = context.camera().getPos();
        VertexConsumer vc = context.consumers().getBuffer(RenderLayer.getDebugQuads());
        long now = System.currentTimeMillis();

        for (Circle c : circles) {
            float t = Math.min(1f, (now - c.start) / (float) DURATION);
            float radius = 0.3f + t * 1.1f;
            int color = (int) ((1 - t) * 220) << 24 | 0x2ECC71;
            matrices.push();
            matrices.translate(c.pos.x - camera.x, c.pos.y - camera.y + 0.02, c.pos.z - camera.z);
            Shapes.band(vc, matrices.peek().getPositionMatrix(), color, 0, 0, radius, 0, 0, radius - 0.12f);
            matrices.pop();
        }
    }
}
