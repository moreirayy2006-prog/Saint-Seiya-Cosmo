package com.cosmoawakening.item;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

/** Material individual para que cada Cloth possua sua própria textura de armadura. */
public final class ClothArmorMaterial implements ArmorMaterial {
    private final String id;
    private final int durability;
    private final int[] defense;
    private final int enchantment;
    private final float toughness;
    private final float knockback;

    public ClothArmorMaterial(String id, int tier) {
        this.id = id;
        if (tier >= 8) { durability=42; defense=new int[]{5,10,8,5}; enchantment=30; toughness=2.5F; knockback=0.15F; }
        else if (tier >= 5) { durability=34; defense=new int[]{4,9,7,4}; enchantment=25; toughness=1.5F; knockback=0.08F; }
        else if (tier >= 3) { durability=25; defense=new int[]{3,7,6,3}; enchantment=18; toughness=0.5F; knockback=0.02F; }
        else { durability=18; defense=new int[]{2,6,5,2}; enchantment=12; toughness=0.0F; knockback=0.0F; }
    }
    @Override public int getDurabilityForType(EquipmentSlot slot) { int[] m={13,15,16,11}; return m[slot.getIndex()] * durability; }
    @Override public int getDefenseForType(EquipmentSlot slot) { return defense[slot.getIndex()]; }
    @Override public int getEnchantmentValue() { return enchantment; }
    @Override public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_IRON; }
    @Override public Ingredient getRepairIngredient() { return Ingredient.of(Items.IRON_INGOT); }
    @Override public String getName() { return "cosmoawakening:" + id; }
    @Override public float getToughness() { return toughness; }
    @Override public float getKnockbackResistance() { return knockback; }
}
