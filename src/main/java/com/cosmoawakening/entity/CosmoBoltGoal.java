package com.cosmoawakening.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/** Disparo de Cosmo à distância. A preparação é visível e a mira não se corrige, então dá para desviar. */
public class CosmoBoltGoal extends Goal {
    private static final int WINDUP = 20;
    private final CosmoWarriorEntity mob;
    private int nextAt;
    private int ticks;
    private Vec3 aim = Vec3.ZERO;

    public CosmoBoltGoal(CosmoWarriorEntity mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = mob.getTarget();
        if (target == null || !target.isAlive() || mob.tickCount < nextAt) return false;
        double distance = mob.distanceToSqr(target);
        return distance > 16.0 && distance < 196.0 && mob.getSensing().hasLineOfSight(target);
    }

    @Override
    public void start() {
        ticks = 0;
        LivingEntity target = mob.getTarget();
        if (target != null) aim = target.getEyePosition().subtract(0, 0.4, 0);
        mob.getNavigation().stop();
    }

    @Override
    public boolean canContinueToUse() {
        return ticks < WINDUP && mob.getTarget() != null && mob.getTarget().isAlive();
    }

    @Override
    public boolean requiresUpdateEveryTick() { return true; }

    @Override
    public void tick() {
        ticks++;
        mob.getLookControl().setLookAt(aim.x, aim.y, aim.z);
        int color = mob.warrior().color();
        if (ticks < WINDUP && ticks % 4 == 0 && mob.level() instanceof ServerLevel level) {
            CosmoAttacks.burst(level, mob.getEyePosition().subtract(0, 0.5, 0), color, 6, 0.35);
        }
        if (ticks == WINDUP) {
            CosmoAttacks.bolt(mob, aim, (float) mob.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.8F, color);
        }
    }

    @Override
    public void stop() {
        nextAt = mob.tickCount + 60 + mob.getRandom().nextInt(40);
    }
}
