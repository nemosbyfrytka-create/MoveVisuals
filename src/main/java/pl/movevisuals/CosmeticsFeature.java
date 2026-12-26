package pl.movevisuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;

/** Kosmetyki na własnej postaci (widać je w F5 i tylko u Ciebie). */
public class CosmeticsFeature extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
    public CosmeticsFeature(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context) {
        super(context);
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider consumers, int light,
                       PlayerEntityRenderState state, float limbAngle, float limbDistance) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || state.id != client.player.getId() || state.invisible) return;

        Config c = MoveVisuals.config;
        VertexConsumer vc = consumers.getBuffer(RenderLayer.getDebugQuads());

        // Układ modelu: oś Y w dół, czubek głowy na y = -0.5
        matrices.push();
        getContextModel().head.rotate(matrices);
        Matrix4f m = matrices.peek().getPositionMatrix();
        if (c.santaHat) {
            Shapes.band(vc, m, 0xFFFFFFFF, 0, -0.44f, 0.37f, 0, -0.54f, 0.36f);
            Shapes.band(vc, m, 0xFFD11F2A, 0, -0.54f, 0.34f, 0.08f, -0.80f, 0.18f);
            Shapes.band(vc, m, 0xFFD11F2A, 0.08f, -0.80f, 0.18f, 0.34f, -0.88f, 0.04f);
            // pompon
            Shapes.band(vc, m, 0xFFFFFFFF, 0.36f, -0.95f, 0.0f, 0.36f, -0.89f, 0.08f);
            Shapes.band(vc, m, 0xFFFFFFFF, 0.36f, -0.89f, 0.08f, 0.36f, -0.82f, 0.0f);
        }
        if (c.chinaHat) {
            float lift = c.santaHat ? -0.45f : 0;
            Shapes.band(vc, m, 0xAA2ECC71, 0, -0.48f + lift, 0.65f, 0, -0.78f + lift, 0.0f);
        }
        if (c.halo) {
            float y = c.santaHat || c.chinaHat ? -1.10f : -0.75f;
            if (c.santaHat && c.chinaHat) y = -1.40f;
            Shapes.band(vc, m, 0xFFFFD83D, 0, y, 0.34f, 0, y, 0.24f);
        }
        matrices.pop();

        if (c.wings) {
            matrices.push();
            getContextModel().body.rotate(matrices);
            Matrix4f body = matrices.peek().getPositionMatrix();
            double flap = Math.sin(System.currentTimeMillis() / 300.0) * 0.25 + 0.55;
            for (int side = -1; side <= 1; side += 2) {
                float dx = (float) Math.cos(flap) * side, dz = (float) Math.sin(flap);
                for (int i = 0; i < 4; i++) {
                    float len = 1.0f - i * 0.17f, y = 0.05f + i * 0.14f;
                    Shapes.quad(vc, body, i % 2 == 0 ? 0xDDFFFFFF : 0xDDB8F5CF,
                            0.05f * side, y, 0.15f,
                            dx * len, y - 0.30f, 0.15f + dz * len,
                            dx * len * 0.9f, y - 0.10f, 0.15f + dz * len * 0.9f,
                            0.05f * side, y + 0.16f, 0.15f);
                }
            }
            matrices.pop();
        }
    }
}
