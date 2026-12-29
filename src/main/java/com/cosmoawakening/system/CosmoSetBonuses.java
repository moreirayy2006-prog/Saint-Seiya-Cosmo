package com.cosmoawakening.system;

import com.cosmoawakening.content.ArmorLine;
import com.cosmoawakening.item.ClothArmorMaterial;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Efeitos dos conjuntos originais completos, liberados pelo despertar. */
public class CosmoSetBonuses {
    /** Linha original vestida por completo e liberada, ou null. */
    public static ArmorLine activeLine(ServerPlayer player) {
        ClothArmorMaterial worn = CosmoData.wornCloth(player);
        if (worn == null) return null;
        ArmorLine line = ArmorLine.byId(worn.setId());
        return line != null && CosmoData.getAwakening(player) >= line.tier ? line : null;
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player) || !player.isAlive()) return;
        // A queda lenta precisa reagir na hora; o resto é verificado uma vez por segundo.
        if (player.fallDistance > 2.5F && activeLine(player) == ArmorLine.FIRMAMENTO) give(player, MobEffects.SLOW_FALLING, 60, 0);
        if (player.tickCount % 20 != 0) return;
        ArmorLine line = activeLine(player);
        if (line == null) return;
        switch (line) {
            case ALVORADA -> {
                if (player.getHealth() < player.getMaxHealth() * 0.4F) give(player, MobEffects.REGENERATION, 100, 0);
            }
            case GEADA -> {
                player.setTicksFrozen(0);
                give(player, MobEffects.FIRE_RESISTANCE, 100, 0);
            }
            case MARE -> {
                give(player, MobEffects.WATER_BREATHING, 100, 0);
                if (player.isInWater()) give(player, MobEffects.DOLPHINS_GRACE, 60, 0);
            }
            case ECLIPSE -> {
                give(player, MobEffects.NIGHT_VISION, 400, 0, 220);
                if (player.level().getMaxLocalRawBrightness(player.blockPosition()) < 8) {
                    give(player, MobEffects.DAMAGE_BOOST, 100, 0);
                }
            }
            case FIRMAMENTO -> {
                if (player.tickCount % 600 == 0) give(player, MobEffects.ABSORPTION, 600, 0);
            }
        }
    }

    @SubscribeEvent
    public void onHurt(LivingHurtEvent event) {
        // Só o golpe corpo a corpo congela: as técnicas causam dano em nome do jogador, mas não contam.
        if (CosmoCombat.casting || !(event.getSource().getEntity() instanceof ServerPlayer attacker)
                || event.getSource().getDirectEntity() != attacker) return;
        LivingEntity target = event.getEntity();
        if (target != attacker && activeLine(attacker) == ArmorLine.GEADA) {
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0));
        }
    }

    private static void give(ServerPlayer player, MobEffect effect, int duration, int amplifier) {
        give(player, effect, duration, amplifier, 30);
    }

    /** Só renova perto do fim, para não reiniciar o relógio de efeitos periódicos como a regeneração. */
    private static void give(ServerPlayer player, MobEffect effect, int duration, int amplifier, int renewBelow) {
        MobEffectInstance current = player.getEffect(effect);
        if (current == null || current.getDuration() < renewBelow) {
            player.addEffect(new MobEffectInstance(effect, duration, amplifier, true, false, true));
        }
    }
}
