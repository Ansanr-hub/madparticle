package cn.ussshenzhou.madparticle.command.inheritable;

import cn.ussshenzhou.madparticle.MadParticle;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.commands.synchronization.ArgumentTypeInfos;
import net.minecraft.commands.synchronization.SingletonArgumentInfo;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.server.command.EnumArgument;

public final class ModCommandArgumentRegistry {
    public static final SingletonArgumentInfo<InheritableIntegerArgument> INHERITABLE_INT =
            SingletonArgumentInfo.contextFree(InheritableIntegerArgument::inheritableInteger);
    public static final SingletonArgumentInfo<InheritableFloatArgument> INHERITABLE_FLOAT =
            SingletonArgumentInfo.contextFree(InheritableFloatArgument::inheritableFloat);
    public static final SingletonArgumentInfo<InheritableDoubleArgument> INHERITABLE_DOUBLE =
            SingletonArgumentInfo.contextFree(InheritableDoubleArgument::inheritableDouble);
    public static final SingletonArgumentInfo<InheritableVec3Argument> INHERITABLE_VEC3 =
            SingletonArgumentInfo.contextFree(InheritableVec3Argument::inheritableVec3);
    public static final SingletonArgumentInfo<EnumArgument.EnumArgumentType<?>> ENUM_ARGUMENT =
            SingletonArgumentInfo.contextFree(() -> new EnumArgument.EnumArgumentType<>(InheritableBoolean.class));

    private ModCommandArgumentRegistry() {
    }

    public static void init() {
        register("inheritable_integer", INHERITABLE_INT, InheritableIntegerArgument.class);
        register("inheritable_float", INHERITABLE_FLOAT, InheritableFloatArgument.class);
        register("inheritable_double", INHERITABLE_DOUBLE, InheritableDoubleArgument.class);
        register("inheritable_vec3", INHERITABLE_VEC3, InheritableVec3Argument.class);
        register("enum_argument", ENUM_ARGUMENT, EnumArgument.EnumArgumentType.class);
    }

    private static <A extends com.mojang.brigadier.arguments.ArgumentType<?>, T extends ArgumentTypeInfo<?, ?>>
    void register(String name, T info, Class<A> type) {
        Registry.register(BuiltInRegistries.COMMAND_ARGUMENT_TYPE,
                Identifier.fromNamespaceAndPath(MadParticle.MOD_ID, name), info);
        // 26.2 的 ArgumentTypeInfos.bootstrap 已提前跑完；注册表不会自动更新 BY_CLASS，
        // 不手动放进去的话发送命令树给客户端时会抛 "Unrecognized argument type"。
        ArgumentTypeInfos.BY_CLASS.put(type, info);
    }
}
