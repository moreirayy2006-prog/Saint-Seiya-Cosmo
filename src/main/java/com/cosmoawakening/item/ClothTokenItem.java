package com.cosmoawakening.item;

import com.cosmoawakening.registry.ModItems;
import com.cosmoawakening.system.CosmoData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Token de conquista que entrega um conjunto vestível de quatro peças. */
public class ClothTokenItem extends Item {
    private final String clothId; private final String displayName; private final int tier;
    public ClothTokenItem(Properties properties, String clothId, String displayName, int tier) { super(properties.stacksTo(1)); this.clothId=clothId; this.displayName=displayName; this.tier=tier; }
    @Override public InteractionResultHolder<ItemStack> use(Level level, net.minecraft.world.entity.player.Player player, InteractionHand hand) {
        ItemStack stack=player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer p) {
            if (CosmoData.getAwakening(p) < Math.max(1,tier)) { p.sendSystemMessage(Component.literal("Seu Cosmo ainda não alcançou o despertar necessário ("+tier+").").withStyle(ChatFormatting.RED)); }
            else if (ModItems.grantArmorSet(p, clothId)) {
                p.getPersistentData().putString(CosmoData.EQUIPPED_CLOTH, clothId);
                p.getPersistentData().putInt(CosmoData.CLOTH_TIER, tier);
                if (clothId.equals("pegasus_cloth")) p.getPersistentData().putBoolean(CosmoData.PEGASUS_CLOTH,true);
                stack.shrink(1);
                p.sendSystemMessage(Component.literal("Conjunto de "+displayName+" conquistado! As quatro peças foram entregues; equipe-as nos espaços de armadura.").withStyle(ChatFormatting.AQUA,ChatFormatting.BOLD));
            } else p.sendSystemMessage(Component.literal("Este conjunto ainda não está disponível.").withStyle(ChatFormatting.RED));
        }
        return InteractionResultHolder.sidedSuccess(stack,level.isClientSide());
    }
}
