package cn.ussshenzhou.madparticle;

import cn.ussshenzhou.madparticle.designer.input.ModKeyMappingRegistry;
import cn.ussshenzhou.madparticle.fabric.FabricEventBridge;
import cn.ussshenzhou.madparticle.item.TadaCopyCommandListener;
import cn.ussshenzhou.madparticle.network.MadParticleFabricPayload;
import cn.ussshenzhou.madparticle.network.MadParticlePacket;
import cn.ussshenzhou.madparticle.particle.CustomParticleRegistry;
import cn.ussshenzhou.madparticle.particle.ModParticleProviderRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class MadParticleFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        FabricEventBridge.registerClient();
        ClientPlayNetworking.registerGlobalReceiver(MadParticleFabricPayload.TYPE,
                (payload, context) -> context.client().execute(() ->
                        new MadParticlePacket(payload.option()).clientHandler(null)));
        ModParticleProviderRegistry.init();
        CustomParticleRegistry.onParticleProviderRegistry();
        TadaCopyCommandListener.register();
        ModKeyMappingRegistry.register();
        ClientTickEvents.END_CLIENT_TICK.register(minecraft -> ModKeyMappingRegistry.onKeyInput());
        MadParticleFabric.LOG.info("MadParticle Fabric client initialized");
    }
}
