package pl.movevisuals;

import net.minecraft.client.render.VertexConsumer;
import org.joml.Matrix4f;

/** Proste bryły z czworokątów. Kolor w formacie ARGB. */
public final class Shapes {
    private static final int SIDES = 32;

    public static void quad(VertexConsumer vc, Matrix4f m, int color,
                            float x1, float y1, float z1, float x2, float y2, float z2,
                            float x3, float y3, float z3, float x4, float y4, float z4) {
        vc.vertex(m, x1, y1, z1).color(color);
        vc.vertex(m, x2, y2, z2).color(color);
        vc.vertex(m, x3, y3, z3).color(color);
        vc.vertex(m, x4, y4, z4).color(color);
    }

    /** Pas między dwoma okręgami: stożek, walec albo płaski pierścień. */
    public static void band(VertexConsumer vc, Matrix4f m, int color,
                            float x1, float y1, float r1, float x2, float y2, float r2) {
        for (int i = 0; i < SIDES; i++) {
            double a = Math.PI * 2 * i / SIDES, b = Math.PI * 2 * (i + 1) / SIDES;
            float ca = (float) Math.cos(a), sa = (float) Math.sin(a);
            float cb = (float) Math.cos(b), sb = (float) Math.sin(b);
            // co drugi segment trochę ciemniejszy, żeby było widać kształt
            int shade = i % 2 == 0 ? color : darker(color);
            quad(vc, m, shade,
                    x1 + ca * r1, y1, sa * r1, x1 + cb * r1, y1, sb * r1,
                    x2 + cb * r2, y2, sb * r2, x2 + ca * r2, y2, sa * r2);
        }
    }

    private static int darker(int c) {
        int r = (c >> 16 & 255) * 9 / 10, g = (c >> 8 & 255) * 9 / 10, b = (c & 255) * 9 / 10;
        return (c & 0xFF000000) | r << 16 | g << 8 | b;
    }
}
