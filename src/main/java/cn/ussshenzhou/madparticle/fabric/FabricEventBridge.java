package cn.ussshenzhou.madparticle.fabric;

import cn.ussshenzhou.madparticle.command.IndexedCommandManager;
import cn.ussshenzhou.madparticle.designer.WelcomeScreenListener;
import cn.ussshenzhou.madparticle.particle.render.UtilListener;
import cn.ussshenzhou.t88.gui.event.ResizeHudEvent;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.WindowResizeEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.LevelEvent;

/**
 * 把 NeoForge 风格事件 shim 接到 Fabric 真实生命周期。
 * <p>
 * 移植期代码用 {@code NeoForge.EVENT_BUS} 注册监听器；Fabric 不会自动 post 这些事件，
 * 导致监听器静默失效。最典型的是实例化渲染的 renderAtLast（AfterTranslucentParticles），
 * 从不触发 => INSTANCED 粒子永远不绘制。本类统一补齐注册与转发。
 */
public final class FabricEventBridge {
    private static boolean commonRegistered = false;
    private static boolean clientRegistered = false;

    private FabricEventBridge() {
    }

    public static void registerCommon() {
        if (commonRegistered) return;
        commonRegistered = true;

        // 注册静态订阅类（NeoForge 原本自动扫描）。只注册依赖均为本地 shim 的类，
        // 避免引用运行时不存在的幽灵 NeoForge 类（如 ServerTickEvent / RenderGuiEvent）。
        NeoForge.EVENT_BUS.register(IndexedCommandManager.class);
        NeoForge.EVENT_BUS.register(WelcomeScreenListener.class);
        NeoForge.EVENT_BUS.register(UtilListener.class);

        // 玩家登录 -> WelcomeScreenListener.onPlayerLog
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                NeoForge.EVENT_BUS.post(new PlayerEvent.PlayerLoggedInEvent()));
    }

    public static void registerClient() {
        if (clientRegistered) return;
        clientRegistered = true;

        // 实例化半透明粒子渲染：对应 AfterTranslucentParticles。
        // END_MAIN 在主场景（含半透明）渲染完成后触发，时机正确。
        LevelRenderEvents.END_MAIN.register(ctx -> {
            NeoForge.EVENT_BUS.post(new RenderLevelStageEvent.AfterTranslucentParticles());
        });

        // 客户端 tick（forceMaxLight / LightCache 缓存刷新）
        ClientTickEvents.START_CLIENT_TICK.register(mc ->
                NeoForge.EVENT_BUS.post(new ClientTickEvent.Pre()));
        ClientTickEvents.END_CLIENT_TICK.register(mc ->
                NeoForge.EVENT_BUS.post(new ClientTickEvent.Post()));

        // 每帧渲染前（LightCache 的 RenderFrameEvent.Pre），用 END_MAIN 之前的位置近似。
        LevelRenderEvents.START_MAIN.register(ctx -> {
            NeoForge.EVENT_BUS.post(new RenderFrameEvent.Pre());
        });

        // 客户端断开（IndexedCommandManager 清理）
        ClientPlayConnectionEvents.DISCONNECT.register((handler, mc) ->
                NeoForge.EVENT_BUS.post(new ClientPlayerNetworkEvent.LoggingOut()));
    }

    /** 由窗口 resize mixin 调用，触发所有 resize 监听。 */
    public static void notifyResize() {
        NeoForge.EVENT_BUS.post(new ResizeHudEvent());
        NeoForge.EVENT_BUS.post(new WindowResizeEvent());
    }
}
