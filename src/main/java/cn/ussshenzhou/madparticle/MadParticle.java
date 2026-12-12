package cn.ussshenzhou.madparticle;

import cn.ussshenzhou.madparticle.particle.enums.TakeOver;
import cn.ussshenzhou.t88.config.ConfigHelper;
import com.mojang.logging.LogUtils;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;

import javax.annotation.Nullable;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

public class MadParticle {
    public static final String MOD_ID = "madparticle";
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final boolean IS_OPTIFINE_INSTALLED = isClassFound("net.optifine.reflect.ReflectorClass");
    public static final boolean IS_IRIS_INSTALLED = isModLoaded("iris");
    public static boolean irisOn;
    @Nullable
    private static final Class<?> irisApi;
    private static MethodHandle getInstance;
    private static MethodHandle isShaderPackInUse;

    static {
        Class<?> irisApi0;
        try {
            irisApi0 = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            MethodHandles.Lookup lookup = MethodHandles.lookup();
            getInstance = lookup.findStatic(irisApi0, "getInstance", MethodType.methodType(irisApi0));
            isShaderPackInUse = lookup.findVirtual(irisApi0, "isShaderPackInUse", MethodType.methodType(boolean.class));
        } catch (ClassNotFoundException | NoSuchMethodException | IllegalAccessException e) {
            irisApi0 = null;
            irisOn = false;
        }
        irisApi = irisApi0;
    }

    public MadParticle() {
        setup();
        clientSetup();
    }

    private static boolean isModLoaded(String id) {
        try {
            return FabricLoader.getInstance().isModLoaded(id);
        } catch (Throwable t) {
            return false;
        }
    }

    public static boolean isClassFound(String className) {
        try {
            Class.forName(className, false, Thread.currentThread().getContextClassLoader());
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    private void setup() {
        LOGGER.info("Welcome to the world of MadParticle (Fabric)!");
    }

    private void clientSetup() {
        ConfigHelper.loadConfig(new MadParticleConfig());
        TakeOver.addFromConfig();
    }

    public void onClientTick() {
        if (irisApi == null) {
            return;
        }
        try {
            irisOn = (boolean) isShaderPackInUse.invoke(getInstance.invoke());
        } catch (Throwable e) {
            LogUtils.getLogger().error("Something went wrong: {}", e.getMessage());
            irisOn = false;
        }
    }
}
