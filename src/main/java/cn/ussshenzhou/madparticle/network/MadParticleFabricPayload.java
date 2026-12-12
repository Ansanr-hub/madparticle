package cn.ussshenzhou.madparticle.network;

import cn.ussshenzhou.madparticle.MadParticle;
import cn.ussshenzhou.madparticle.particle.MadParticleOption;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Fabric 网络封装：对应原版的 MadParticlePacket。 */
public record MadParticleFabricPayload(MadParticleOption option) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<MadParticleFabricPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(MadParticle.MOD_ID, "mad_particle"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MadParticleFabricPayload> CODEC =
            StreamCodec.of(MadParticleFabricPayload::encode, MadParticleFabricPayload::decode);

    private static void encode(RegistryFriendlyByteBuf buf, MadParticleFabricPayload payload) {
        payload.option.writeToNetwork(buf);
    }

    private static MadParticleFabricPayload decode(RegistryFriendlyByteBuf buf) {
        return new MadParticleFabricPayload(MadParticleOption.fromNetwork(buf));
    }

    @Override
    public CustomPacketPayload.Type<MadParticleFabricPayload> type() {
        return TYPE;
    }
}
