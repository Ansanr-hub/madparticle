package cn.ussshenzhou.madparticle.mixin;

import cn.ussshenzhou.madparticle.fabric.FabricEventBridge;
import com.mojang.blaze3d.platform.Window;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 把窗口尺寸变化转发给 T88/MadParticle 的 resize 事件监听。 */
@Mixin(Window.class)
public class WindowResizeMixin {
    @Inject(method = "onResize", at = @At("TAIL"))
    private void madparticleOnResize(long window, int width, int height, CallbackInfo ci) {
        FabricEventBridge.notifyResize();
    }
}
