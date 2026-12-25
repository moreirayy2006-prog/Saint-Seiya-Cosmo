package com.cosmoawakening.ability;

import com.cosmoawakening.system.CosmoData;
import com.cosmoawakening.system.CosmoNpcSystem;
import com.cosmoawakening.system.CosmoRules;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

import java.util.List;

/** Execução das técnicas. Toda validação acontece no servidor. */
public final class CosmoAbilities {
    private CosmoAbilities() {}

    public static boolean isUnlocked(ServerPlayer player, Technique t) {
        return player.getPersistentData().getBoolean(unlockKey(t));
    }

    public static boolean unlock(ServerPlayer player, Technique t) {
        if (isUnlocked(player, t)) return fail(player, "Técnica já desbloqueada.");
        if (CosmoData.getAwakening(player) < t.awakening) return fail(player, "Requer despertar " + t.awakening + ".");
        if (!t.setId.isEmpty() && !CosmoData.hasFullCloth(player, t.setId)) return fail(player, "Equipe o conjunto completo exigido.");
        if (CosmoData.getTrainingPoints(player) < t.trainingCost) return fail(player, "Você precisa de " + t.trainingCost + " TP.");
        CosmoData.addTrainingPoints(player, -t.trainingCost);
        player.getPersistentData().putBoolean(unlockKey(t), true);
        player.sendSystemMessage(Component.literal(t.label + " desbloqueada! Use /cosmo cast " + t.id + " ou a tecla de técnica.")
                .withStyle(ChatFormatting.GREEN));
        return true;
    }

    public static boolean cast(ServerPlayer player, Technique t) {
        if (!player.isAlive() || player.isSpectator()) return false;
        if (!isUnlocked(player, t)) return fail(player, "Desbloqueie primeiro: /cosmo skill unlock " + t.id);
        if (CosmoData.getAwakening(player) < t.awakening) return fail(player, "Requer despertar " + t.awakening + ".");
        if (!t.setId.isEmpty() && !CosmoData.hasFullCloth(player, t.setId)) return fail(player, "Equipe o conjunto completo exigido.");
        int remaining = CosmoData.cooldownRemaining(player, t);
        if (remaining > 0) return fail(player, "Em recarga: " + ((remaining + 19) / 20) + "s.");
        if (CosmoData.getCosmo(player) < t.cosmoCost) return fail(player, "Você precisa de " + t.cosmoCost + " de Cosmo.");

        CosmoData.setCosmo(player, CosmoData.getCosmo(player) - t.cosmoCost);
        CosmoData.startCooldown(player, t);
        CosmoData.setMeditating(player, false);

        switch (t) {
            case METEOR -> {
                for (LivingEntity target : targets(player, player.getBoundingBox().inflate(4.5))) {
                    hit(player, target, 7.0F);
                    push(player, target, 0.8);
                }
            }
            case DRAGON -> {
                AABB area = player.getBoundingBox().inflate(1.5).expandTowards(player.getLookAngle().scale(4.0));
                for (LivingEntity target : targets(player, area)) {
                    hit(player, target, 9.0F);
                    push(player, target, 1.2);
                }
            }
            case NEBULA -> {
                for (LivingEntity target : targets(player, player.getBoundingBox().inflate(6.0))) {
                    hit(player, target, 6.0F);
                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1));
                }
            }
            case PLASMA -> {
                for (LivingEntity target : targets(player, player.getBoundingBox().inflate(7.0))) {
                    hit(player, target, 12.0F);
                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 2));
                }
            }
        }
        player.displayClientMessage(Component.literal(t.label + "!").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), true);
        return true;
    }

    private static String unlockKey(Technique t) {
        return switch (t) {
            case METEOR -> CosmoData.METEOR_UNLOCKED;
            case DRAGON -> CosmoData.DRAGON_UNLOCKED;
            case NEBULA -> CosmoData.NEBULA_UNLOCKED;
            case PLASMA -> CosmoData.THUNDER_UNLOCKED;
        };
    }

    /** Alvos válidos: exclui o próprio jogador, aliados, aldeões, mestres, pets próprios e suportes de armadura. */
    private static List<LivingEntity> targets(ServerPlayer player, AABB area) {
        return player.level().getEntitiesOfClass(LivingEntity.class, area, e ->
                e != player && e.isAlive()
                        && !(e instanceof ArmorStand)
                        && !(e instanceof AbstractVillager)
                        && !CosmoNpcSystem.isMaster(e)
                        && !player.isAlliedTo(e)
                        && !(e instanceof TamableAnimal pet && pet.isOwnedBy(player))
                        && !(e instanceof Player other && !player.canHarmPlayer(other))
                        && player.hasLineOfSight(e));
    }

    private static void hit(ServerPlayer player, LivingEntity target, float baseDamage) {
        float damage = CosmoRules.techniqueDamage(baseDamage, CosmoData.get(player, CosmoData.SPIRIT));
        target.hurt(player.damageSources().playerAttack(player), damage);
    }

    private static void push(ServerPlayer player, LivingEntity target, double strength) {
        target.knockback(strength, player.getX() - target.getX(), player.getZ() - target.getZ());
    }

    private static boolean fail(ServerPlayer player, String text) {
        player.displayClientMessage(Component.literal(text).withStyle(ChatFormatting.RED), true);
        return false;
    }
}
