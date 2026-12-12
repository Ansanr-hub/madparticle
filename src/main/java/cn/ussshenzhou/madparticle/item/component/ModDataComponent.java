package cn.ussshenzhou.madparticle.item.component;

import cn.ussshenzhou.madparticle.MadParticle;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

public class ModDataComponent {
    public static final DataComponentType<TadaComponent> TADA_COMPONENT =
            DataComponentType.<TadaComponent>builder()
                    .persistent(TadaComponent.CODEC)
                    .networkSynchronized(TadaComponent.STREAM_CODEC)
                    .build();

    public static void init() {
        Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE,
                Identifier.fromNamespaceAndPath(MadParticle.MOD_ID, "tada"), TADA_COMPONENT);
    }
}
