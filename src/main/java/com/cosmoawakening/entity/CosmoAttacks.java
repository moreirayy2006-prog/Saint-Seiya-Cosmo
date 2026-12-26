package com.cosmoawakening.entity;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** Efeitos e golpes usados por guerreiros e chefes. Só existem no servidor. */
public final class CosmoAttacks {
    private CosmoAttacks() {}

    public static DustParticleOptions dust(int color) {
        return new DustParticleOptions(new Vector3f((color >> 16 & 255) / 255.0F, (color >> 8 & 255) / 255.0F,
                (color & 255) / 255.0F), 1.4F);
    }

    public static void burst(ServerLevel level, Vec3 at, int color, int count, double spread) {
        level.sendParticles(dust(color), at.x, at.y, at.z, count, spread, spread, spread, 0.01);
    }

    public static void line(ServerLevel level, Vec3 from, Vec3 to, int color) {
        int steps = (int) Math.max(1, from.distanceTo(to) * 3);
        for (int i = 0; i <= steps; i++) burst(level, from.lerp(to, i / (double) steps), color, 1, 0.02);
    }

    public static void ring(ServerLevel level, Vec3 center, double radius, int color) {
        int points = (int) Math.max(12, radius * 10);
        for (int i = 0; i < points; i++) {
            double angle = Math.PI * 2 * i / points;
            burst(level, center.add(Math.cos(angle) * radius, 0.15, Math.sin(angle) * radius), color, 1, 0.02);
        }
    }

    public static void sound(ServerLevel level, Vec3 at, SoundEvent sound, float volume, float pitch) {
        level.playSound(null, at.x, at.y, at.z, sound, SoundSource.HOSTILE, volume, pitch);
    }

    public static boolean hit(LivingEntity attacker, LivingEntity target, float damage) {
        return target.hurt(attacker.damageSources().mobAttack(attacker), damage);
    }

    /** Disparo reto: para no primeiro bloco e acerta os jogadores no caminho. */
    public static void bolt(LivingEntity shooter, Vec3 aim, float damage, int color) {
        if (!(shooter.level() instanceof ServerLevel level)) return;
        Vec3 from = shooter.getEyePosition().subtract(0, 0.3, 0);
        Vec3 end = from.add(aim.subtract(from).normalize().scale(Math.min(20.0, from.distanceTo(aim) + 2.0)));
        HitResult block = level.clip(new ClipContext(from, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, shooter));
        if (block.getType() != HitResult.Type.MISS) end = block.getLocation();
        line(level, from, end, color);
        for (Player player : level.getEntitiesOfClass(Player.class, new AABB(from, end).inflate(1.0))) {
            if (player.getBoundingBox().inflate(0.3).clip(from, end).isPresent()) hit(shooter, player, damage);
        }
        sound(level, from, SoundEvents.FIRECHARGE_USE, 0.7F, 1.5F);
    }
}
