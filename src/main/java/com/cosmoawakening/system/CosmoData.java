package com.cosmoawakening.system;

import com.cosmoawakening.ability.Technique;
import com.cosmoawakening.item.ClothArmorMaterial;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;

/** Estado persistente do jogador, gravado no NBT da própria entidade (lado servidor). */
public final class CosmoData {
    private static final String PREFIX = "saint_seiya_";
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
    public static final String SAGA = "saint_seiya_saga";
    public static final String SAGA_STAGE = "saint_seiya_saga_stage";
    public static final String SAGA_KILL_BASE = "saint_seiya_saga_kill_base";
    public static final String THUNDER_UNLOCKED = "saint_seiya_thunder_unlocked";
    public static final String DRAGON_UNLOCKED = "saint_seiya_dragon_unlocked";
    public static final String NEBULA_UNLOCKED = "saint_seiya_nebula_unlocked";
    public static final String SELECTED_TECHNIQUE = "saint_seiya_selected_technique";
    /** XP total do Cavaleiro; o nível é calculado a partir dele. */
    public static final String XP = "saint_seiya_xp";
    /** Fim (tempo do mundo) do Cosmo em chamas; não sobrevive à morte. */
    public static final String BURN_UNTIL = "saint_seiya_burn_until";
    private static final String MEDITATION_X = "saint_seiya_meditation_x";
    private static final String MEDITATION_Z = "saint_seiya_meditation_z";
    private static final String COOLDOWN = "saint_seiya_cooldown_";

    private CosmoData() {}

    public static int get(ServerPlayer player, String key) { return player.getPersistentData().getInt(key); }
    public static void set(ServerPlayer player, String key, int value) { player.getPersistentData().putInt(key, Math.max(0, value)); }

    public static int getXp(ServerPlayer player) { return get(player, XP); }
    public static int getLevel(ServerPlayer player) { return CosmoRules.levelFor(getXp(player)); }
    public static int getMaxCosmo(ServerPlayer player) { return CosmoRules.maxCosmo(get(player, COSMO_CONTROL), getLevel(player)); }
    /** Dia de jogo contado pelo tempo total do mundo, contado a partir de 1 para 0 significar "nunca". */
    public static int today(ServerPlayer player) { return (int) (player.level().getGameTime() / 24000L) + 1; }
    public static int getCosmo(ServerPlayer player) { return get(player, COSMO); }
    public static void setCosmo(ServerPlayer player, int value) { set(player, COSMO, Math.min(getMaxCosmo(player), value)); }
    public static int getAwakening(ServerPlayer player) { return get(player, AWAKENING); }
    public static void setAwakening(ServerPlayer player, int value) { set(player, AWAKENING, Math.min(CosmoRules.MAX_AWAKENING, value)); }
    public static int getTrainingPoints(ServerPlayer player) { return get(player, TRAINING_POINTS); }
    public static void addTrainingPoints(ServerPlayer player, int amount) { set(player, TRAINING_POINTS, getTrainingPoints(player) + amount); }
    /** Soma meditações equivalentes e aplica o despertar conquistado. */
    public static void addTraining(ServerPlayer player, int amount) {
        int total = get(player, TRAINING_TOTAL) + amount;
        set(player, TRAINING_TOTAL, total);
        int awakening = CosmoRules.awakeningFor(total);
        int before = getAwakening(player);
        if (awakening > before) {
            setAwakening(player, awakening);
            player.sendSystemMessage(Component.translatable("msg.cosmoawakening.awakening", awakening)
                    .withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD));
            // Os três últimos despertares trazem poderes próprios: avisa o que passou a funcionar.
            for (int sense = Math.max(before + 1, CosmoRules.SIXTH_SENSE); sense <= awakening; sense++) {
                player.sendSystemMessage(Component.translatable("msg.cosmoawakening.sense" + sense)
                        .withStyle(ChatFormatting.LIGHT_PURPLE));
            }
        }
    }

    public static void setMeditating(ServerPlayer player, boolean value) {
        player.getPersistentData().putBoolean(MEDITATING, value);
        set(player, MEDITATION_TICKS, 0);
        if (value) {
            player.getPersistentData().putDouble(MEDITATION_X, player.getX());
            player.getPersistentData().putDouble(MEDITATION_Z, player.getZ());
        }
    }
    public static boolean movedSinceMeditationStart(ServerPlayer player) {
        double dx = player.getX() - player.getPersistentData().getDouble(MEDITATION_X);
        double dz = player.getZ() - player.getPersistentData().getDouble(MEDITATION_Z);
        return dx * dx + dz * dz > 0.25;
    }
    public static boolean isMeditating(ServerPlayer player) { return player.getPersistentData().getBoolean(MEDITATING); }

    public static int cooldownRemaining(ServerPlayer player, Technique t) {
        long left = player.getPersistentData().getLong(COOLDOWN + t.id) - player.level().getGameTime();
        // Limita ao máximo da técnica para não travar caso o relógio do mundo volte.
        return (int) Math.max(0, Math.min(t.cooldownTicks, left));
    }
    public static void startCooldown(ServerPlayer player, Technique t) {
        player.getPersistentData().putLong(COOLDOWN + t.id, player.level().getGameTime() + t.cooldownTicks);
    }

    /** Material do conjunto completo vestido agora, ou null. */
    public static ClothArmorMaterial wornCloth(ServerPlayer player) {
        ClothArmorMaterial found = null;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            if (!(player.getItemBySlot(slot).getItem() instanceof ArmorItem armor)
                    || !(armor.getMaterial() instanceof ClothArmorMaterial material)) return null;
            if (found != null && !found.setId().equals(material.setId())) return null;
            found = material;
        }
        return found;
    }
    public static boolean hasFullCloth(ServerPlayer player, String setId) {
        ClothArmorMaterial worn = wornCloth(player);
        return worn != null && worn.setId().equals(setId);
    }

    public static void copyOnDeath(CompoundTag original, CompoundTag clone) {
        for (String key : original.getAllKeys()) {
            if (key.startsWith(PREFIX)) clone.put(key, original.get(key).copy());
        }
        clone.putBoolean(MEDITATING, false);
        clone.putInt(MEDITATION_TICKS, 0);
        clone.remove(BURN_UNTIL);
    }
}
