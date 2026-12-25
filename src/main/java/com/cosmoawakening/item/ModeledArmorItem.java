package com.cosmoawakening.item;

import com.cosmoawakening.CosmoAwakening;
import com.cosmoawakening.client.model.ArmorModels;
import com.cosmoawakening.content.ArmorLine;
import net.minecraft.ChatFormatting;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Consumer;

/** Peça de armadura com modelo 3D e textura próprios. */
public class ModeledArmorItem extends ArmorItem {
    private final ArmorLine line;

    public ModeledArmorItem(ArmorLine line, ArmorMaterial material, ArmorItem.Type type, Properties properties) {
        super(material, type, properties);
        this.line = line;
    }

    public ArmorLine line() { return line; }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        return CosmoAwakening.MOD_ID + ":textures/models/armor/" + line.id + ".png";
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.cosmoawakening.set." + line.id).withStyle(ChatFormatting.GRAY));
    }

    // Chamado só no cliente, durante a construção do item; o campo line é lido depois, na hora de desenhar.
    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            @Override
            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity living, ItemStack stack, EquipmentSlot slot,
                                                          HumanoidModel<?> original) {
                return ArmorModels.get(ModeledArmorItem.this.line, slot, original);
            }
        });
    }
}
