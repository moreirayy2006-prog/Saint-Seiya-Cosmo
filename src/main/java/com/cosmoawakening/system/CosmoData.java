package com.cosmoawakening.system;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public final class CosmoData {
    public static final int MAX_COSMO = 100;
    public static final String COSMO = "saint_seiya_cosmo";
    public static final String AWAKENING = "saint_seiya_awakening";
    public static final String PEGASUS_CLOTH = "saint_seiya_pegasus_cloth";
    public static final String QUEST_STAGE = "saint_seiya_quest_stage";
    public static final String TRAINING_POINTS = "saint_seiya_training_points";
    public static final String MEDITATING = "saint_seiya_meditating";
    public static final String MEDITATION_TICKS = "saint_seiya_meditation_ticks";
    public static final String TRAINING_TOTAL = "saint_seiya_training_total";
    public static final String MOB_KILLS = "saint_seiya_mob_kills";
    public static final String STRENGTH = "saint_seiya_strength";
    public static final String RESISTANCE = "saint_seiya_resistance";
    public static final String SPEED = "saint_seiya_speed";
    public static final String COSMO_CONTROL = "saint_seiya_cosmo_control";
    public static final String SPIRIT = "saint_seiya_spirit";
    public static final String METEOR_UNLOCKED = "saint_seiya_meteor_unlocked";
    public static final String EQUIPPED_CLOTH = "saint_seiya_equipped_cloth";
    public static final String CLOTH_TIER = "saint_seiya_cloth_tier";
    public static final String SAGA = "saint_seiya_saga";
    public static final String SAGA_STAGE = "saint_seiya_saga_stage";
    public static final String SAGA_KILL_BASE = "saint_seiya_saga_kill_base";
    public static final String THUNDER_UNLOCKED = "saint_seiya_thunder_unlocked";
    public static final String DRAGON_UNLOCKED = "saint_seiya_dragon_unlocked";
    public static final String NEBULA_UNLOCKED = "saint_seiya_nebula_unlocked";

    private CosmoData() {}

    public static int get(ServerPlayer player, String key) { return player.getPersistentData().getInt(key); }
    public static void set(ServerPlayer player, String key, int value) { player.getPersistentData().putInt(key, Math.max(0, value)); }
    public static int getCosmo(ServerPlayer player) { return get(player, COSMO); }
    public static void setCosmo(ServerPlayer player, int value) { set(player, COSMO, Math.min(MAX_COSMO, value)); }
    public static int getAwakening(ServerPlayer player) { return get(player, AWAKENING); }
    public static void setAwakening(ServerPlayer player, int value) { set(player, AWAKENING, Math.min(8, value)); }
    public static int getTrainingPoints(ServerPlayer player) { return get(player, TRAINING_POINTS); }
    public static void addTrainingPoints(ServerPlayer player, int amount) { set(player, TRAINING_POINTS, getTrainingPoints(player) + amount); }
    public static boolean getPersistentCloth(ServerPlayer player) { return player.getPersistentData().getBoolean(PEGASUS_CLOTH); }
    public static void setMeditating(ServerPlayer player, boolean value) { player.getPersistentData().putBoolean(MEDITATING, value); }
    public static boolean isMeditating(ServerPlayer player) { return player.getPersistentData().getBoolean(MEDITATING); }
    public static boolean isMeteorUnlocked(ServerPlayer player) { return player.getPersistentData().getBoolean(METEOR_UNLOCKED); }
    public static boolean hasFullCloth(ServerPlayer player, String setId) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        for (EquipmentSlot slot : slots) {
            ItemStack stack = player.getItemBySlot(slot);
            if (stack.isEmpty() || !net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(stack.getItem()).getPath().startsWith(setId + "_")) return false;
        }
        return true;
    }
    public static boolean hasAnyFullCloth(ServerPlayer player) {
        String id = player.getPersistentData().getString(EQUIPPED_CLOTH);
        return !id.isEmpty() && hasFullCloth(player, id);
    }

    public static void copyOnDeath(CompoundTag original, CompoundTag clone) {
        String[] keys = {COSMO, AWAKENING, PEGASUS_CLOTH, QUEST_STAGE, TRAINING_POINTS,
                TRAINING_TOTAL, MOB_KILLS, STRENGTH, RESISTANCE, SPEED, COSMO_CONTROL,
                SPIRIT, METEOR_UNLOCKED, CLOTH_TIER, SAGA_STAGE, SAGA_KILL_BASE, THUNDER_UNLOCKED, DRAGON_UNLOCKED, NEBULA_UNLOCKED};
        if (original.contains(EQUIPPED_CLOTH)) clone.putString(EQUIPPED_CLOTH, original.getString(EQUIPPED_CLOTH));
        if (original.contains(SAGA)) clone.putString(SAGA, original.getString(SAGA));
        for (String key : keys) if (original.contains(key)) clone.put(key, original.get(key).copy());
        clone.putBoolean(MEDITATING, false);
        clone.putInt(MEDITATION_TICKS, 0);
    }
}
