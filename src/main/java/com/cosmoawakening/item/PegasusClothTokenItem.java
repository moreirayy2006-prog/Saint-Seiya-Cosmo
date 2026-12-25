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

public class PegasusClothTokenItem extends Item {
    public PegasusClothTokenItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, net.minecraft.world.entity.player.Player player,
                                                   InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            if (CosmoData.getAwakening(serverPlayer) >= 2) {
                serverPlayer.getPersistentData().putBoolean(CosmoData.PEGASUS_CLOTH, true);
                serverPlayer.getPersistentData().putString(CosmoData.EQUIPPED_CLOTH, "Pégaso");
                serverPlayer.getPersistentData().putInt(CosmoData.CLOTH_TIER, 1);
                serverPlayer.sendSystemMessage(Component.literal("Seu Cosmo ressoa com a Armadura de Pégaso!")
                        .withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD));
                stack.shrink(1);
            } else {
                serverPlayer.sendSystemMessage(Component.literal("Seu Cosmo ainda não está pronto. Alcance o despertar II.")
                        .withStyle(ChatFormatting.RED));
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
