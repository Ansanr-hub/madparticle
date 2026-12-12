package cn.ussshenzhou.madparticle;

import cn.ussshenzhou.madparticle.command.MadParticleCommand;
import cn.ussshenzhou.madparticle.fabric.FabricEventBridge;
import cn.ussshenzhou.madparticle.command.inheritable.ModCommandArgumentRegistry;
import cn.ussshenzhou.madparticle.item.ModItemsRegistry;
import cn.ussshenzhou.madparticle.item.component.ModDataComponent;
import cn.ussshenzhou.madparticle.particle.CustomParticleRegistry;
import cn.ussshenzhou.madparticle.network.MadParticleFabricPayload;
import cn.ussshenzhou.madparticle.particle.ModParticleTypeRegistry;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MadParticleFabric implements ModInitializer {
    public static final Logger LOG = LoggerFactory.getLogger("MadParticle");

    @Override
    public void onInitialize() {
        FabricEventBridge.registerCommon();
        ModCommandArgumentRegistry.init();
        ModParticleTypeRegistry.init();
        ModDataComponent.init();
        ModItemsRegistry.init();
        CustomParticleRegistry.registerParticleType();
        PayloadTypeRegistry.clientboundPlay().register(MadParticleFabricPayload.TYPE, MadParticleFabricPayload.CODEC);
        ServerLifecycleEvents.SERVER_STARTING.register(ServerLifecycleHooks::setCurrentServer);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> ServerLifecycleHooks.setCurrentServer(null));

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                new MadParticleCommand(dispatcher));
        LOG.info("MadParticle Fabric initialized");
    }
}
