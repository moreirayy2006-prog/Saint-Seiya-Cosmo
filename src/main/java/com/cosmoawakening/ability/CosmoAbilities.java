package com.cosmoawakening.ability;

import com.cosmoawakening.campaign.Progress;
import com.cosmoawakening.content.ObjectiveType;
import com.cosmoawakening.entity.MasterEntity;
import com.cosmoawakening.system.CosmoCombat;
import com.cosmoawakening.system.CosmoData;
import com.cosmoawakening.system.CosmoNpcSystem;
import com.cosmoawakening.system.CosmoRules;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.List;
import java.util.Optional;

/** Execução das técnicas. Toda validação acontece no servidor. */
public final class CosmoAbilities {
    private CosmoAbilities() {}

    public static boolean isUnlocked(ServerPlayer player, Technique t) {
        return player.getPersistentData().getBoolean(unlockKey(t));
    }

    public static int unlockedMask(ServerPlayer player) {
        int mask = 0;
        for (Technique t : Technique.values()) if (isUnlocked(player, t)) mask |= 1 << t.ordinal();
        return mask;
    }

    public static boolean unlock(ServerPlayer player, Technique t) {
        if (isUnlocked(player, t)) return fail(player, "Técnica já desbloqueada.");
        Technique before = t.prerequisite();
        if (before != null && !isUnlocked(player, before)) return fail(player, "Desbloqueie antes: " + before.label + ".");
        if (CosmoData.getAwakening(player) < t.awakening) return fail(player, "Requer despertar " + t.awakening + ".");
        if (!t.setId.isEmpty() && !CosmoData.hasFullCloth(player, t.setId)) return fail(player, "Equipe o conjunto completo exigido.");
        if (CosmoData.getTrainingPoints(player) < t.trainingCost) return fail(player, "Você precisa de " + t.trainingCost + " TP.");
        CosmoData.addTrainingPoints(player, -t.trainingCost);
        player.getPersistentData().putBoolean(unlockKey(t), true);
        CosmoData.set(player, CosmoData.SELECTED_TECHNIQUE, t.ordinal());
        player.sendSystemMessage(Component.literal(t.label + " desbloqueada! Use a tecla de técnica ou /cosmo cast " + t.id + ".")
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
        if (CosmoData.isMeditating(player)) CosmoData.setMeditating(player, false);

        CosmoCombat.casting = true;
        try {
            perform(player, t);
        } finally {
            CosmoCombat.casting = false;
        }
        Progress.record(player, ObjectiveType.CAST);
        player.displayClientMessage(Component.literal(t.label + "!").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), true);
        return true;
    }

    private static void perform(ServerPlayer player, Technique t) {
        switch (t.shape) {
            case AROUND -> around(player, t);
            case FORWARD -> forward(player, t);
            case LINE -> lance(player, t);
            case STARFALL -> starfall(player, t);
            case FIELD -> field(player, t);
            case SELF -> shield(player, t);
            case PULL -> pull(player, t);
            case DASH -> dash(player, t);
        }
    }

    private static void around(ServerPlayer player, Technique t) {
        ServerLevel level = player.serverLevel();
        Vec3 center = player.position().add(0, 1.0, 0);
        ring(level, center, t.range * 0.5, t.color);
        ring(level, center, t.range, t.color);
        for (LivingEntity target : targets(player, player.getBoundingBox().inflate(t.range))) {
            hit(player, target, t.damage);
            burst(level, ParticleTypes.CRIT, target, 8);
            switch (t) {
                case METEOR -> push(player, target, 0.8);
                case NEBULA -> slow(target, 100, 1);
                case PLASMA -> slow(target, 50, 2);
                case NOVA -> push(player, target, 1.6);
                case FROST_CROWN -> {
                    target.setTicksFrozen(target.getTicksRequiredToFreeze() + 120);
                    slow(target, 80, 2);
                    burst(level, ParticleTypes.SNOWFLAKE, target, 20);
                }
                default -> { }
            }
        }
        if (t == Technique.NOVA) {
            level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, center.x, center.y, center.z, 1, 0, 0, 0, 0);
            sound(player, SoundEvents.GENERIC_EXPLODE, 1.0F, 0.6F);
        } else if (t == Technique.FROST_CROWN) {
            sound(player, SoundEvents.GLASS_BREAK, 1.0F, 1.4F);
        } else {
            sound(player, SoundEvents.PLAYER_ATTACK_CRIT, 1.0F, 0.8F);
        }
    }

    private static void forward(ServerPlayer player, Technique t) {
        ServerLevel level = player.serverLevel();
        Vec3 start = player.position().add(0, 1.0, 0);
        line(level, start, start.add(player.getLookAngle().scale(t.range + 1.0)), t.color);
        AABB area = player.getBoundingBox().inflate(1.5).expandTowards(player.getLookAngle().scale(t.range));
        for (LivingEntity target : targets(player, area)) {
            hit(player, target, t.damage);
            push(player, target, 1.2);
            burst(level, ParticleTypes.CRIT, target, 8);
        }
        sound(player, SoundEvents.PLAYER_ATTACK_CRIT, 1.0F, 0.7F);
    }

    private static void lance(ServerPlayer player, Technique t) {
        ServerLevel level = player.serverLevel();
        Vec3 eye = player.getEyePosition();
        Vec3 end = blockLimit(player, eye, eye.add(player.getLookAngle().scale(t.range)));
        line(level, eye.add(player.getLookAngle()), end, t.color);
        for (LivingEntity target : targets(player, new AABB(eye, end).inflate(1.0))) {
            if (target.getBoundingBox().inflate(0.6).clip(eye, end).isEmpty()) continue;
            hit(player, target, t.damage);
            target.setSecondsOnFire(3);
            push(player, target, 0.6);
        }
        sound(player, SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 1.4F);
    }

    private static void starfall(ServerPlayer player, Technique t) {
        ServerLevel level = player.serverLevel();
        Vec3 aim = aimPoint(player, 24.0);
        int strikes = t == Technique.FIRMAMENT_RAIN ? 18 : 5;
        for (int i = 0; i < strikes; i++) {
            double angle = player.getRandom().nextDouble() * Math.PI * 2.0;
            double radius = Math.sqrt(player.getRandom().nextDouble()) * t.range;
            Vec3 ground = aim.add(Math.cos(angle) * radius, 0, Math.sin(angle) * radius);
            line(level, ground.add(2.0, 8.0, 0), ground, t.color);
            level.sendParticles(ParticleTypes.END_ROD, ground.x, ground.y + 0.2, ground.z, 6, 0.2, 0.1, 0.2, 0.08);
        }
        for (LivingEntity target : targets(player, new AABB(aim, aim).inflate(t.range, 3.0, t.range))) {
            hit(player, target, t.damage);
        }
        sound(player, SoundEvents.FIREWORK_ROCKET_BLAST, 1.0F, 0.9F);
    }

    private static void field(ServerPlayer player, Technique t) {
        ServerLevel level = player.serverLevel();
        Vec3 aim = aimPoint(player, 20.0);
        ring(level, aim.add(0, 0.2, 0), t.range, t.color);
        ring(level, aim.add(0, 2.2, 0), t.range * 0.6, t.color);
        level.sendParticles(ParticleTypes.WITCH, aim.x, aim.y + 1.0, aim.z, 60, t.range * 0.5, 0.8, t.range * 0.5, 0.01);
        for (LivingEntity target : targets(player, new AABB(aim, aim).inflate(t.range, 2.5, t.range))) {
            hit(player, target, t.damage);
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 160, 1));
            slow(target, 160, 1);
        }
        sound(player, SoundEvents.EVOKER_CAST_SPELL, 1.0F, 1.0F);
    }

    private static void shield(ServerPlayer player, Technique t) {
        ServerLevel level = player.serverLevel();
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 160, 1));
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 160, 1));
        for (int i = 0; i < 3; i++) ring(level, player.position().add(0, 0.3 + i * 0.7, 0), 1.0, t.color);
        sound(player, SoundEvents.BEACON_ACTIVATE, 1.0F, 1.6F);
    }

    private static void pull(ServerPlayer player, Technique t) {
        ServerLevel level = player.serverLevel();
        ring(level, player.position().add(0, 0.4, 0), t.range, t.color);
        ring(level, player.position().add(0, 0.4, 0), t.range * 0.4, t.color);
        for (LivingEntity target : targets(player, player.getBoundingBox().inflate(t.range))) {
            line(level, target.position().add(0, 1.0, 0), player.position().add(0, 1.0, 0), t.color);
            hit(player, target, t.damage);
            Vec3 toPlayer = player.position().subtract(target.position());
            if (toPlayer.length() > 2.0) {
                target.setDeltaMovement(toPlayer.normalize().scale(1.1).add(0, 0.25, 0));
                target.hurtMarked = true;
            }
            burst(level, ParticleTypes.SPLASH, target, 30);
        }
        sound(player, SoundEvents.TRIDENT_RIPTIDE_3, 1.0F, 1.0F);
    }

    private static void dash(ServerPlayer player, Technique t) {
        ServerLevel level = player.serverLevel();
        Vec3 look = player.getLookAngle();
        Vec3 direction = new Vec3(look.x, 0, look.z);
        direction = direction.lengthSqr() < 1.0E-4 ? Vec3.ZERO : direction.normalize();
        Vec3 offset = Vec3.ZERO;
        for (double d = 0.5; d <= t.range; d += 0.5) {
            Vec3 next = direction.scale(d);
            if (!level.noCollision(player, player.getBoundingBox().move(next))) break;
            offset = next;
        }
        Vec3 from = player.position();
        Vec3 to = from.add(offset);
        AABB swept = player.getBoundingBox().minmax(player.getBoundingBox().move(offset)).inflate(1.2, 0.5, 1.2);
        for (LivingEntity target : targets(player, swept)) {
            hit(player, target, t.damage);
            target.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0));
        }
        line(level, from.add(0, 1.0, 0), to.add(0, 1.0, 0), t.color);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, from.x, from.y + 1.0, from.z, 30, 0.3, 0.6, 0.3, 0.05);
        player.teleportTo(to.x, to.y, to.z);
        player.resetFallDistance();
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, to.x, to.y + 1.0, to.z, 30, 0.3, 0.6, 0.3, 0.05);
        sound(player, SoundEvents.ENDERMAN_TELEPORT, 0.8F, 1.2F);
    }

    private static String unlockKey(Technique t) {
        return switch (t) {
            case METEOR -> CosmoData.METEOR_UNLOCKED;
            case DRAGON -> CosmoData.DRAGON_UNLOCKED;
            case NEBULA -> CosmoData.NEBULA_UNLOCKED;
            case PLASMA -> CosmoData.THUNDER_UNLOCKED;
            default -> "saint_seiya_unlocked_" + t.id;
        };
    }

    /** Alvos válidos: exclui o próprio jogador, aliados, aldeões, mestres, pets próprios e suportes de armadura. */
    private static List<LivingEntity> targets(ServerPlayer player, AABB area) {
        return player.level().getEntitiesOfClass(LivingEntity.class, area, e ->
                e != player && e.isAlive() && !e.isInvulnerable()
                        && !(e instanceof ArmorStand)
                        && !(e instanceof AbstractVillager)
                        && !CosmoNpcSystem.isMaster(e) && !(e instanceof MasterEntity)
                        && !player.isAlliedTo(e)
                        && !(e instanceof TamableAnimal pet && pet.isOwnedBy(player))
                        && !(e instanceof Player other && !player.canHarmPlayer(other))
                        && player.hasLineOfSight(e));
    }

    private static Vec3 blockLimit(ServerPlayer player, Vec3 from, Vec3 to) {
        HitResult hit = player.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        return hit.getType() == HitResult.Type.MISS ? to : hit.getLocation();
    }

    /** Ponto mirado: o primeiro inimigo na linha do olhar ou o bloco atingido. */
    private static Vec3 aimPoint(ServerPlayer player, double range) {
        Vec3 eye = player.getEyePosition();
        Vec3 stop = blockLimit(player, eye, eye.add(player.getLookAngle().scale(range)));
        Vec3 aim = stop;
        double best = eye.distanceToSqr(stop);
        for (LivingEntity e : targets(player, new AABB(eye, stop).inflate(1.0))) {
            Optional<Vec3> hit = e.getBoundingBox().inflate(0.4).clip(eye, stop);
            if (hit.isPresent() && eye.distanceToSqr(hit.get()) < best) {
                best = eye.distanceToSqr(hit.get());
                aim = e.position();
            }
        }
        return aim;
    }

    private static void hit(ServerPlayer player, LivingEntity target, float baseDamage) {
        float damage = CosmoRules.techniqueDamage(baseDamage, CosmoData.get(player, CosmoData.SPIRIT));
        target.invulnerableTime = 0;
        target.hurt(player.damageSources().playerAttack(player), damage);
    }

    private static void push(ServerPlayer player, LivingEntity target, double strength) {
        target.knockback(strength, player.getX() - target.getX(), player.getZ() - target.getZ());
    }

    private static void slow(LivingEntity target, int ticks, int amplifier) {
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, amplifier));
    }

    private static DustParticleOptions dust(int color) {
        return new DustParticleOptions(new Vector3f((color >> 16 & 255) / 255.0F, (color >> 8 & 255) / 255.0F,
                (color & 255) / 255.0F), 1.3F);
    }

    private static void ring(ServerLevel level, Vec3 center, double radius, int color) {
        DustParticleOptions dust = dust(color);
        int points = Math.max(12, (int) (radius * 10));
        for (int i = 0; i < points; i++) {
            double a = Math.PI * 2.0 * i / points;
            level.sendParticles(dust, center.x + Math.cos(a) * radius, center.y, center.z + Math.sin(a) * radius, 1, 0, 0, 0, 0);
        }
    }

    private static void line(ServerLevel level, Vec3 from, Vec3 to, int color) {
        DustParticleOptions dust = dust(color);
        Vec3 step = to.subtract(from);
        int points = Math.max(2, (int) (step.length() / 0.35));
        for (int i = 0; i <= points; i++) {
            Vec3 p = from.add(step.scale((double) i / points));
            level.sendParticles(dust, p.x, p.y, p.z, 2, 0.05, 0.05, 0.05, 0);
        }
    }

    private static void burst(ServerLevel level, ParticleOptions particle, LivingEntity at, int count) {
        level.sendParticles(particle, at.getX(), at.getY() + at.getBbHeight() * 0.5, at.getZ(), count,
                at.getBbWidth() * 0.4, at.getBbHeight() * 0.3, at.getBbWidth() * 0.4, 0.1);
    }

    private static void sound(ServerPlayer player, SoundEvent sound, float volume, float pitch) {
        player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, volume, pitch);
    }

    private static boolean fail(ServerPlayer player, String text) {
        player.displayClientMessage(Component.literal(text).withStyle(ChatFormatting.RED), true);
        return false;
    }
}
