package pl.movevisuals;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;

import java.util.UUID;

/** Sztuczny gracz istniejący tylko po stronie klienta - do testowania efektów. */
public final class TestNpc {
    private static final int ID = -133700;
    private static OtherClientPlayerEntity npc;

    public static void spawn(MinecraftClient client) {
        if (client.world == null || client.player == null) return;
        remove();

        SkinTextures mySkin = client.player.getSkinTextures();
        npc = new OtherClientPlayerEntity(client.world, new GameProfile(UUID.randomUUID(), "TestNPC")) {
            @Override
            public SkinTextures getSkinTextures() {
                return mySkin;
            }
        };

        // 2.5 bloku przed graczem, twarzą do niego
        Vec3d look = Vec3d.fromPolar(0, client.player.getYaw());
        Vec3d pos = client.player.getPos().add(look.multiply(2.5));
        float yaw = client.player.getYaw() + 180;
        npc.setId(ID);
        npc.refreshPositionAndAngles(pos.x, pos.y, pos.z, yaw, 0);
        npc.setBodyYaw(yaw);
        npc.setHeadYaw(yaw);
        client.world.addEntity(npc);
    }

    public static boolean is(Entity entity) {
        return npc != null && entity == npc;
    }

    public static void remove() {
        if (npc != null && !npc.isRemoved()) {
            npc.discard();
        }
        npc = null;
    }
}
