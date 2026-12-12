package net.neoforged.neoforge.common;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/** Fabric 移植期的最小事件总线：支持 @SubscribeEvent 与 addListener。 */
public final class EventBusImpl implements IEventBus {
    private record Listener(Object target, Method method) {
    }

    private final Map<Class<?>, List<Listener>> typed = new ConcurrentHashMap<>();
    private final List<Consumer<Object>> untyped = new CopyOnWriteArrayList<>();

    @Override
    public void register(Object target) {
        // 传 Class 对象表示注册该类的静态 @SubscribeEvent 方法（模拟 NeoForge 自动扫描）。
        // 传实例则扫描对象的类层级，用实例作为调用目标。
        if (target instanceof Class<?> clazz) {
            for (Method m : clazz.getDeclaredMethods()) {
                if (!m.isAnnotationPresent(SubscribeEvent.class)) continue;
                if (!java.lang.reflect.Modifier.isStatic(m.getModifiers())) continue;
                Class<?>[] params = m.getParameterTypes();
                if (params.length != 1) continue;
                m.setAccessible(true);
                typed.computeIfAbsent(params[0], k -> new CopyOnWriteArrayList<>())
                        .add(new Listener(null, m));
            }
            return;
        }
        for (Class<?> c = target.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Method m : c.getDeclaredMethods()) {
                if (!m.isAnnotationPresent(SubscribeEvent.class)) continue;
                Class<?>[] params = m.getParameterTypes();
                if (params.length != 1) continue;
                m.setAccessible(true);
                typed.computeIfAbsent(params[0], k -> new CopyOnWriteArrayList<>())
                        .add(new Listener(target, m));
            }
        }
    }

    @Override
    public void unregister(Object target) {
        for (var list : typed.values()) {
            list.removeIf(l -> l.target() == target);
        }
    }

    @Override
    public <T> void addListener(Consumer<T> listener) {
        @SuppressWarnings("unchecked")
        Consumer<Object> cast = (Consumer<Object>) listener;
        untyped.add(cast);
    }

    @Override
    public boolean post(Object event) {
        for (var entry : typed.entrySet()) {
            if (!entry.getKey().isInstance(event)) continue;
            for (Listener l : new ArrayList<>(entry.getValue())) {
                invoke(l.method(), l.target(), event);
            }
        }
        for (Consumer<Object> listener : untyped) {
            try {
                listener.accept(event);
            } catch (ClassCastException ignored) {
                // addListener 没有事件类型信息，类型不匹配时跳过。
            }
        }
        return true;
    }

    private static void invoke(Method m, Object target, Object event) {
        try {
            m.invoke(target, event);
        } catch (Exception e) {
            throw new RuntimeException("Failed to post " + event.getClass().getName()
                    + " to " + m.getName(), e);
        }
    }
}
