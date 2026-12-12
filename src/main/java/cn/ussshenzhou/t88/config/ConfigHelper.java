package cn.ussshenzhou.t88.config;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Consumer;

/** Fabric 移植期 T88 配置兼容实现：先只做内存单例，后续可接入 JSON。 */
public final class ConfigHelper {
    private static final Map<Class<?>, TConfig> CONFIGS = new IdentityHashMap<>();

    private ConfigHelper() {
    }

    public static <T extends TConfig> void loadConfig(T config) {
        CONFIGS.put(config.getClass(), config);
    }

    @SuppressWarnings("unchecked")
    public static <T extends TConfig> T getConfigRead(Class<T> type) {
        T config = (T) CONFIGS.get(type);
        if (config == null) {
            try {
                config = type.getDeclaredConstructor().newInstance();
                CONFIGS.put(type, config);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Cannot create config " + type.getName(), e);
            }
        }
        return config;
    }

    public static <T extends TConfig> void getConfigWrite(Class<T> type, Consumer<T> writer) {
        writer.accept(getConfigRead(type));
    }
}
