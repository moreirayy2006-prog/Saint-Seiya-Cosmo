package com.cosmoawakening.item;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.function.Supplier;

/** Material individual para que cada Cloth possua sua própria textura de armadura. */
public final class ClothArmorMaterial implements ArmorMaterial {
    private final String id;
    private final int tier;
    private final int durability;
    /** Ordem: elmo, peitoral, grevas, botas. */
    private final int[] defense;
    private final int enchantment;
    private final float toughness;
    private final float knockback;
    private final Supplier<Ingredient> repair;

    public ClothArmorMaterial(String id, int tier) {
        this(id, tier, () -> Ingredient.of(Items.IRON_INGOT));
    }

    public ClothArmorMaterial(String id, int tier, Supplier<Ingredient> repair) {
        this.repair = repair;
        this.id = id;
        this.tier = tier;
        if (tier >= 8) { durability=42; defense=new int[]{5,10,8,5}; enchantment=30; toughness=2.5F; knockback=0.15F; }
        else if (tier >= 5) { durability=34; defense=new int[]{4,9,7,4}; enchantment=25; toughness=1.5F; knockback=0.08F; }
        else if (tier >= 3) { durability=25; defense=new int[]{3,7,6,3}; enchantment=18; toughness=0.5F; knockback=0.02F; }
        else { durability=18; defense=new int[]{2,6,5,2}; enchantment=12; toughness=0.0F; knockback=0.0F; }
    }

    public String setId() { return id; }
    public int tier() { return tier; }

    @Override public int getDurabilityForType(ArmorItem.Type type) {
        return durability * switch (type) { case HELMET -> 11; case CHESTPLATE -> 16; case LEGGINGS -> 15; case BOOTS -> 13; };
    }
    @Override public int getDefenseForType(ArmorItem.Type type) {
        return defense[switch (type) { case HELMET -> 0; case CHESTPLATE -> 1; case LEGGINGS -> 2; case BOOTS -> 3; }];
    }
    @Override public int getEnchantmentValue() { return enchantment; }
    @Override public SoundEvent getEquipSound() { return tier >= 5 ? SoundEvents.ARMOR_EQUIP_DIAMOND : SoundEvents.ARMOR_EQUIP_IRON; }
    @Override public Ingredient getRepairIngredient() { return repair.get(); }
    @Override public String getName() { return "cosmoawakening:" + id; }
    @Override public float getToughness() { return toughness; }
    @Override public float getKnockbackResistance() { return knockback; }
}
