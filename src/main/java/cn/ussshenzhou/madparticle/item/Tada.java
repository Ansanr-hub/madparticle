package cn.ussshenzhou.madparticle.item;

import cn.ussshenzhou.madparticle.item.component.ModDataComponent;
import cn.ussshenzhou.madparticle.item.component.TadaComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.function.Consumer;

@ParametersAreNonnullByDefault
public class Tada extends Item {
    public static final String TAG_COMMAND = "command";
    public static final String PULSE = "pulse";
    public static final String USED = "used";

    public Tada(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.get(ModDataComponent.TADA_COMPONENT) != null) {
            player.startUsingItem(hand);
            return InteractionResult.CONSUME;
        }
        return InteractionResult.FAIL;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remaining) {
        if (level.isClientSide()) {
            return;
        }
        TadaComponent data = stack.getOrDefault(ModDataComponent.TADA_COMPONENT, TadaComponent.defaultValue());
        if (data.pulse() && data.used()) {
            return;
        }
        performCommand(level, entity, data.command());
        if (data.pulse()) {
            stack.set(ModDataComponent.TADA_COMPONENT, (TadaComponent) data.setByName(stack, USED, true));
        }
    }

    private void performCommand(Level level, LivingEntity entity, String command) {
        if (entity instanceof ServerPlayer player && level.getServer() != null) {
            level.getServer().getCommands().performPrefixedCommand(
                    player.createCommandSourceStack().withPermission(LevelBasedPermissionSet.GAMEMASTER), command);
        }
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> consumer, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, consumer, flag);
        if (stack.getOrDefault(ModDataComponent.TADA_COMPONENT, TadaComponent.defaultValue()).pulse()) {
            consumer.accept(Component.translatable("item.madparticle.tada.mode.pulse"));
        } else {
            consumer.accept(Component.translatable("item.madparticle.tada.mode.con"));
        }
    }
}
