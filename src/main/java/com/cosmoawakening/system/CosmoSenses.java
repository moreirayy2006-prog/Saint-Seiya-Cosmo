package com.cosmoawakening.system;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Sétimo Sentido (queimar o Cosmo) e Arayashiki (resistir a um golpe fatal por dia). O Sexto Sentido age na
 * esquiva, em CosmoCombat. Tudo é decidido no servidor; a aparência fica a cargo do cliente.
 */
public class CosmoSenses {
    private static final String BURN_READY = "saint_seiya_burn_ready";
    private static final String REBIRTH_DAY = "saint_seiya_rebirth_day";

    public static int burnRemaining(ServerPlayer player) {
        return remaining(player, CosmoData.BURN_UNTIL, CosmoRules.BURN_DURATION_TICKS);
    }

    public static boolean isBurning(ServerPlayer player) { return burnRemaining(player) > 0; }

    public static int burnCooldown(ServerPlayer player) {
        return remaining(player, BURN_READY, CosmoRules.BURN_COOLDOWN_TICKS);
    }

    /** Ticks que faltam até o instante gravado; limitado para não travar se o relógio do mundo voltar. */
    private static int remaining(ServerPlayer player, String key, int max) {
        long left = player.getPersistentData().getLong(key) - player.level().getGameTime();
        return (int) Math.max(0, Math.min(max, left));
    }

    /** Sétimo Sentido: gasta Cosmo e aumenta todo o dano causado por alguns segundos. */
    public static boolean burn(ServerPlayer player) {
        if (!player.isAlive() || player.isSpectator()) return false;
        if (CosmoData.getAwakening(player) < CosmoRules.SEVENTH_SENSE) {
            return refuse(player, Component.translatable("msg.cosmoawakening.burn_locked", CosmoRules.SEVENTH_SENSE));
        }
        if (isBurning(player)) return refuse(player, Component.translatable("msg.cosmoawakening.burn_active"));
        int wait = burnCooldown(player);
        if (wait > 0) return refuse(player, Component.translatable("msg.cosmoawakening.burn_cooldown", (wait + 19) / 20));
        if (CosmoData.getCosmo(player) < CosmoRules.BURN_COST) {
            return refuse(player, Component.translatable("msg.cosmoawakening.burn_cost", CosmoRules.BURN_COST));
        }

        CosmoData.setCosmo(player, CosmoData.getCosmo(player) - CosmoRules.BURN_COST);
        if (CosmoData.isMeditating(player)) CosmoData.setMeditating(player, false);
        long now = player.level().getGameTime();
        player.getPersistentData().putLong(CosmoData.BURN_UNTIL, now + CosmoRules.BURN_DURATION_TICKS);
        player.getPersistentData().putLong(BURN_READY, now + CosmoRules.BURN_COOLDOWN_TICKS);
        sound(player, SoundEvents.BLAZE_SHOOT, 0.8F, 0.6F);
        player.displayClientMessage(Component.translatable("msg.cosmoawakening.burn_start",
                        Math.round((CosmoRules.BURN_DAMAGE_MULTIPLIER - 1.0F) * 100), CosmoRules.BURN_DURATION_TICKS / 20)
                .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), true);
        return true;
    }

    /** O Arayashiki está disponível hoje? */
    public static boolean rebirthReady(ServerPlayer player) {
        return CosmoData.getAwakening(player) >= CosmoRules.ARAYASHIKI
                && player.getPersistentData().getInt(REBIRTH_DAY) != CosmoData.today(player);
    }

    @SubscribeEvent
    public void onHurt(LivingHurtEvent event) {
        if (event.getSource().getEntity() instanceof ServerPlayer attacker && event.getEntity() != attacker
                && isBurning(attacker)) {
            event.setAmount(event.getAmount() * CosmoRules.BURN_DAMAGE_MULTIPLIER);
        }
    }

    /** Arayashiki: uma vez por dia o golpe fatal é recusado. O vazio e o /kill continuam matando. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY) || !rebirthReady(player)) return;
        event.setCanceled(true);
        player.getPersistentData().putInt(REBIRTH_DAY, CosmoData.today(player));
        player.setHealth(Math.max(1.0F, player.getMaxHealth() * CosmoRules.REBIRTH_HEALTH_FRACTION));
        player.clearFire();
        // Resistência V anula o dano: tempo para sair de perto de quem deu o golpe.
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, CosmoRules.REBIRTH_PROTECTION_TICKS, 4));
        sound(player, SoundEvents.TOTEM_USE, 0.8F, 1.0F);
        player.sendSystemMessage(Component.translatable("msg.cosmoawakening.rebirth")
                .withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD));
    }

    private static boolean refuse(ServerPlayer player, Component message) {
        player.displayClientMessage(message.copy().withStyle(ChatFormatting.RED), true);
        return false;
    }

    private static void sound(ServerPlayer player, SoundEvent sound, float volume, float pitch) {
        player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, volume, pitch);
    }
}
