package com.cosmoawakening.item;

import com.cosmoawakening.system.CosmoData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class CosmoFocusItem extends Item {
    public CosmoFocusItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, net.minecraft.world.entity.player.Player player,
                                                   InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            int current = CosmoData.getCosmo(serverPlayer);
            int restored = Math.min(CosmoData.getMaxCosmo(serverPlayer), current + 35);
            if (restored == current) return InteractionResultHolder.fail(stack);
            serverPlayer.getCooldowns().addCooldown(this, 600);
            CosmoData.setCosmo(serverPlayer, restored);
            serverPlayer.sendSystemMessage(Component.literal("Foco cósmico: +" + (restored - current) + " Cosmo")
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
            stack.hurtAndBreak(1, serverPlayer, p -> p.broadcastBreakEvent(hand));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
