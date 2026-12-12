package cn.ussshenzhou.t88.input;

import cn.ussshenzhou.t88.T88;
import cn.ussshenzhou.t88.gui.screen.TScreen;
import cn.ussshenzhou.t88.util.ConfigScreen;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.logging.LogUtils;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyModifier;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

import java.lang.reflect.InvocationTargetException;
import java.util.List;

/**
 * @author USS_Shenzhou
 */
@EventBusSubscriber(value = Dist.CLIENT)
public class ModKeyInput {

    private static final KeyMapping.Category CATEGORY = new KeyMapping.Category(Identifier.fromNamespaceAndPath(T88.MOD_ID, "general"));
    public static final KeyMapping GUI_TEST = new KeyMapping("key.t88.gui_test", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_T, CATEGORY);
    public static final KeyMapping OPEN_ANALYZER = new KeyMapping("key.t88.open_analyzer", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_A, CATEGORY);
    public static final KeyMapping CLEAR_ANALYZER = new KeyMapping("key.t88.clear_recorder", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, CATEGORY);
    public static final KeyMapping OPEN_WATCHER = new KeyMapping("key.t88.open_watcher", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_W, CATEGORY);
    public static final KeyMapping OPEN_CONFIG = new KeyMapping("key.t88.open_cfg", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_8, CATEGORY);

    @SubscribeEvent
    public static void onRegisterKey(RegisterKeyMappingsEvent event) {
        if (T88.TEST) {
            event.register(ModKeyInput.GUI_TEST);
        }
        List.of(ModKeyInput.OPEN_ANALYZER,
                ModKeyInput.CLEAR_ANALYZER,
                ModKeyInput.OPEN_WATCHER,
                ModKeyInput.OPEN_CONFIG
        ).forEach(event::register);
    }

    @SubscribeEvent
    public static void onKeyInput(InputEvent.Key event) {
        if (T88.TEST) {
            if (GUI_TEST.consumeClick()) {
                runGUITest();
            }
        }
        if (OPEN_ANALYZER.consumeClick()) {
            // analyzer 未随 Fabric 移植，跳过
        } else if (CLEAR_ANALYZER.consumeClick()) {
            // analyzer 未随 Fabric 移植，跳过
        } else if (OPEN_WATCHER.consumeClick()) {
            // network analyzer 未随 Fabric 移植，跳过
        } else if (OPEN_CONFIG.consumeClick()) {
            Minecraft.getInstance().gui.setScreen(new ConfigScreen());
        }
    }

    private static void runGUITest() {
        // GUI test screen 未随 Fabric 移植。
    }
}
