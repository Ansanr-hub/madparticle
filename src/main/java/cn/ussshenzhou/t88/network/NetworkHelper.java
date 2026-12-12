package cn.ussshenzhou.t88.network;

import cn.ussshenzhou.madparticle.network.MadParticleFabricPayload;
import cn.ussshenzhou.madparticle.network.MadParticlePacket;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/** Fabric 网络适配：把 T88 发包调用翻译成 Fabric payload。 */
public final class NetworkHelper {
    private NetworkHelper() {
    }

    public static void sendToPlayer(Player player, Object packet) {
        if (packet instanceof MadParticlePacket mp && player instanceof ServerPlayer sp) {
            ServerPlayNetworking.send(sp, new MadParticleFabricPayload(mp.particleOption()));
        }
    }

    public static void sendToServer(Object packet) {
        // 客户端→服务端包尚未移植。
    }

    public static void sendToPlayersTrackingEntityAndSelf(Entity entity, Object packet) {
        if (packet instanceof MadParticlePacket mp) {
            var payload = new MadParticleFabricPayload(mp.particleOption());
            for (ServerPlayer player : PlayerLookup.tracking(entity)) {
                ServerPlayNetworking.send(player, payload);
            }
            if (entity instanceof ServerPlayer sp) {
                ServerPlayNetworking.send(sp, payload);
            }
        }
    }
}
