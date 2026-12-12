package cn.ussshenzhou.madparticle.particle;

import cn.ussshenzhou.madparticle.MadParticle;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

public final class ModParticleTypeRegistry {
    public static final ParticleType<MadParticleOption> MAD_PARTICLE = new MadParticleType();

    private ModParticleTypeRegistry() {
    }

    public static void init() {
        Registry.register(BuiltInRegistries.PARTICLE_TYPE,
                Identifier.fromNamespaceAndPath(MadParticle.MOD_ID, "mad_particle"), MAD_PARTICLE);
    }
}
