package cn.ussshenzhou.madparticle.item;

import cn.ussshenzhou.madparticle.item.component.ModDataComponent;
import cn.ussshenzhou.madparticle.item.component.TadaComponent;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public final class TadaCopyCommandListener {
    public static String clipboardBuffer = null;

    private TadaCopyCommandListener() {
    }

    public static void register() {
        ItemTooltipCallback.EVENT.register((ItemStack stack, Item.TooltipContext context, TooltipFlag flag, List<Component> lines) -> {
            if (!(stack.getItem() instanceof Tada)) {
                return;
            }
            if (flag.isAdvanced()) {
                String command = stack.getOrDefault(ModDataComponent.TADA_COMPONENT, TadaComponent.defaultValue()).command();
                if (!command.equals(clipboardBuffer)) {
                    Minecraft.getInstance().keyboardHandler.setClipboard(command);
                    clipboardBuffer = command;
                }
            } else {
                lines.add(Component.translatable("item.madparticle.tada.tip"));
            }
        });
    }
}
