package cn.ussshenzhou.madparticle.particle;

import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;

public final class ModParticleProviderRegistry {
    private ModParticleProviderRegistry() {
    }

    public static void init() {
        ParticleProviderRegistry.getInstance()
                .register(ModParticleTypeRegistry.MAD_PARTICLE, new MadParticle.Provider());
    }
}
