package cn.ussshenzhou.t88.magic;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.ItemStack;

/** Fabric 移植期 T88 数据组件兼容接口。 */
public interface MutableDataComponent<T> {
    DataComponentType<T> componentType();

    default T setByName(ItemStack stack, String name, Object value) {
        throw new UnsupportedOperationException("setByName not implemented for " + getClass().getName());
    }
}
