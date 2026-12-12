package cn.ussshenzhou.madparticle.item;

import cn.ussshenzhou.madparticle.MadParticle;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

public final class ModItemsRegistry {
    public static final Identifier TADA_ID =
            Identifier.fromNamespaceAndPath(MadParticle.MOD_ID, "tada");
    public static final ResourceKey<Item> TADA_KEY =
            ResourceKey.create(BuiltInRegistries.ITEM.key(), TADA_ID);

    public static Tada TADA;

    private ModItemsRegistry() {
    }

    public static void init() {
        TADA = Registry.register(BuiltInRegistries.ITEM, TADA_KEY,
                new Tada(new Item.Properties().setId(TADA_KEY)));
    }
}
