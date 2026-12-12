package net.neoforged.bus.api;

import java.util.function.Consumer;

/** Fabric 移植期事件总线兼容壳。 */
public interface IEventBus {
    default void register(Object target) {
    }

    default void unregister(Object target) {
    }

    default <T> void addListener(Consumer<T> listener) {
    }

    default boolean post(Object event) {
        return false;
    }
}
