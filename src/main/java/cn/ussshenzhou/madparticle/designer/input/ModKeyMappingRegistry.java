package cn.ussshenzhou.madparticle.designer.input;

import cn.ussshenzhou.madparticle.MadParticle;
import cn.ussshenzhou.madparticle.designer.gui.DesignerScreen;
import cn.ussshenzhou.madparticle.util.CameraHelper;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.EventBusSubscriber;
import org.lwjgl.glfw.GLFW;

/**
 * @author USS_Shenzhou
 */
@EventBusSubscriber(value = Dist.CLIENT)
public class ModKeyMappingRegistry {
    public static final KeyMapping.Category CATEGORY = new KeyMapping.Category(Identifier.fromNamespaceAndPath(MadParticle.MOD_ID, MadParticle.MOD_ID));


    public static final KeyMapping CALL_OUT_DESIGNER = new KeyMapping(
            "key.mp.call_de", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_M, CATEGORY
    );
    public static final KeyMapping CLEAR_DESIGNER = new KeyMapping(
            "key.mp.clear_de", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_N, CATEGORY
    );

    public static void register() {
        // 26.2 的 KeyMapping 构造时会登记进 KeyMapping.ALL，但「选项 → 控制 → 按键绑定」
        // 读的是 Options.keyMappings 这个固定数组，必须再走 Fabric 的注册通道，
        // 由 OptionsMixin 把模组键位并进去，才会出现在可视化键位界面里。
        KeyMappingHelper.registerKeyMapping(CALL_OUT_DESIGNER);
        KeyMappingHelper.registerKeyMapping(CLEAR_DESIGNER);
    }

    public static void onKeyInput() {
        Minecraft minecraft = Minecraft.getInstance();
        var cameraType = minecraft.options.getCameraType();
        if (CALL_OUT_DESIGNER.consumeClick()) {
            var screen = DesignerScreen.getInstance(cameraType);
            if (screen == null) {
                minecraft.setScreenAndShow(DesignerScreen.newInstance(cameraType));
            } else {
                minecraft.setScreenAndShow(DesignerScreen.getInstance(cameraType));
            }
            CameraHelper.setCameraType(CameraType.THIRD_PERSON_BACK);
        } else if (CLEAR_DESIGNER.consumeClick()) {
            if (minecraft.gui.screen() instanceof DesignerScreen) {
                minecraft.setScreenAndShow(null);
                minecraft.setScreenAndShow(DesignerScreen.newInstance(cameraType));
                CameraHelper.setCameraType(CameraType.THIRD_PERSON_BACK);
            } else {
                DesignerScreen.newInstance(cameraType);
            }
        }
    }
}
