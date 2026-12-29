package com.cosmoawakening.system;

import com.cosmoawakening.campaign.Progress;
import com.cosmoawakening.content.ObjectiveType;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Esquiva, defesa e combo corpo a corpo. Tudo é decidido no servidor. */
public class CosmoCombat {
    private static final UUID GUARD_SLOW_ID = UUID.fromString("6f1c2a54-0c1e-4b8e-9a3e-1d9a7c5b1004");
    /** Verdadeiro enquanto uma técnica aplica dano, para o golpe não contar como corpo a corpo. */
    public static boolean casting;

    private static final class State {
        long guardUntil, brokenUntil, dodgeReadyAt, invulnerableUntil, comboUntil, lastComboTick = -1;
        int combo;
        float strength = 1.0F;
        boolean dodgeCredited;
    }

    private static final Map<UUID, State> STATES = new HashMap<>();

    private static State state(ServerPlayer player) { return STATES.computeIfAbsent(player.getUUID(), id -> new State()); }

    public static void forget(UUID id) { STATES.remove(id); }

    public static int combo(ServerPlayer player) {
        State s = STATES.get(player.getUUID());
        return s == null || player.level().getGameTime() > s.comboUntil ? 0 : s.combo;
    }

    public static boolean isGuarding(ServerPlayer player) {
        State s = STATES.get(player.getUUID());
        return s != null && player.level().getGameTime() < s.guardUntil;
    }

    public static boolean dodge(ServerPlayer player, float forward, float strafe) {
        if (!player.isAlive() || player.isSpectator() || player.isPassenger()) return false;
        State s = state(player);
        long now = player.level().getGameTime();
        if (now < s.dodgeReadyAt || !(player.onGround() || player.isInWater())) return false;
        if (CosmoData.getCosmo(player) < CosmoRules.DODGE_COST) return false;
        if (CosmoData.isMeditating(player)) CosmoData.setMeditating(player, false);
        guard(player, false);
        CosmoData.setCosmo(player, CosmoData.getCosmo(player) - CosmoRules.DODGE_COST);
        s.dodgeReadyAt = now + CosmoRules.dodgeCooldownTicks(CosmoData.getAwakening(player));
        s.invulnerableUntil = now + CosmoRules.dodgeIframeTicks(CosmoData.getAwakening(player));
        s.dodgeCredited = false;
        double[] direction = CosmoRules.dodgeDirection(player.getYRot(), forward, strafe);
        player.setDeltaMovement(direction[0] * 1.1, 0.25, direction[1] * 1.1);
        player.hurtMarked = true;
        player.serverLevel().sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 0.1, player.getZ(),
                8, 0.3, 0.05, 0.3, 0.02);
        sound(player, SoundEvents.PLAYER_ATTACK_SWEEP, 0.6F, 1.6F);
        if (threatened(player)) creditDodge(player, s);
        return true;
    }

    /** Há um inimigo perto, mirando neste jogador. */
    private static boolean threatened(ServerPlayer player) {
        return !player.level().getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(5.0),
                mob -> mob instanceof Enemy && mob.isAlive() && mob.getTarget() == player).isEmpty();
    }

    /** Cada esquiva conta no máximo uma vez para provas e missões. */
    private static void creditDodge(ServerPlayer player, State s) {
        if (s.dodgeCredited) return;
        s.dodgeCredited = true;
        Progress.record(player, ObjectiveType.DODGE);
    }

    /** O cliente renova a defesa enquanto a tecla está pressionada; sem renovação ela cai sozinha. */
    public static void guard(ServerPlayer player, boolean on) {
        State s = state(player);
        long now = player.level().getGameTime();
        if (!on) {
            s.guardUntil = 0;
            removeSlow(player);
            return;
        }
        if (!player.isAlive() || player.isSpectator() || now < s.brokenUntil || CosmoData.getCosmo(player) < 2) return;
        if (CosmoData.isMeditating(player)) CosmoData.setMeditating(player, false);
        s.guardUntil = now + 10;
        AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null && speed.getModifier(GUARD_SLOW_ID) == null) {
            speed.addTransientModifier(new AttributeModifier(GUARD_SLOW_ID, "cosmo guard", -0.5,
                    AttributeModifier.Operation.MULTIPLY_TOTAL));
        }
    }

    private static void removeSlow(ServerPlayer player) {
        AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) speed.removeModifier(GUARD_SLOW_ID);
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        State s = STATES.get(player.getUUID());
        if (s != null && s.guardUntil != 0 && player.level().getGameTime() >= s.guardUntil) guard(player, false);
    }

    @SubscribeEvent
    public void onAttackEntity(AttackEntityEvent event) {
        // A força do golpe é zerada antes do dano, então é registrada aqui.
        if (event.getEntity() instanceof ServerPlayer player) state(player).strength = player.getAttackStrengthScale(0.5F);
    }

    @SubscribeEvent
    public void onIncomingAttack(LivingAttackEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        State s = STATES.get(player.getUUID());
        if (s == null || player.level().getGameTime() >= s.invulnerableUntil) return;
        if (event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        event.setCanceled(true);
        if (event.getSource().getEntity() instanceof Enemy) creditDodge(player, s);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void onHurt(LivingHurtEvent event) {
        if (event.getEntity() instanceof ServerPlayer victim) guardHit(victim, event);
        if (event.getSource().getEntity() instanceof ServerPlayer attacker && attacker != event.getEntity()) {
            comboHit(attacker, event);
        }
    }

    private void guardHit(ServerPlayer player, LivingHurtEvent event) {
        if (!isGuarding(player)) return;
        DamageSource source = event.getSource();
        Vec3 from = source.getSourcePosition();
        if (from == null || source.is(DamageTypeTags.BYPASSES_SHIELD)) return;
        Vec3 look = player.getLookAngle();
        if (!CosmoRules.isFrontal(look.x, look.z, from.x - player.getX(), from.z - player.getZ())) return;
        int cost = CosmoRules.guardCost(event.getAmount());
        if (CosmoData.getCosmo(player) >= cost) {
            CosmoData.setCosmo(player, CosmoData.getCosmo(player) - cost);
            event.setAmount(event.getAmount() * (1.0F - CosmoRules.guardReduction(CosmoData.get(player, CosmoData.RESISTANCE))));
            sound(player, SoundEvents.SHIELD_BLOCK, 1.0F, 1.0F);
            if (source.getEntity() instanceof Enemy) Progress.record(player, ObjectiveType.BLOCK);
        } else {
            CosmoData.setCosmo(player, 0);
            event.setAmount(event.getAmount() * 0.8F);
            guard(player, false);
            state(player).brokenUntil = player.level().getGameTime() + CosmoRules.GUARD_BREAK_TICKS;
            sound(player, SoundEvents.SHIELD_BREAK, 1.0F, 1.0F);
            player.displayClientMessage(Component.literal("Sua defesa foi quebrada!").withStyle(ChatFormatting.RED), true);
        }
    }

    private void comboHit(ServerPlayer player, LivingHurtEvent event) {
        DamageSource source = event.getSource();
        if (casting || source.getDirectEntity() != player || !source.is(DamageTypes.PLAYER_ATTACK)) return;
        State s = state(player);
        if (s.strength < 0.8F) return;
        long now = player.level().getGameTime();
        if (now != s.lastComboTick) {
            s.combo = now <= s.comboUntil ? Math.min(CosmoRules.MAX_COMBO, s.combo + 1) : 1;
            s.comboUntil = now + CosmoRules.COMBO_WINDOW_TICKS;
            s.lastComboTick = now;
            CosmoData.setCosmo(player, CosmoData.getCosmo(player) + 2);
            Progress.record(player, ObjectiveType.MELEE_HIT);
        }
        event.setAmount(event.getAmount() * CosmoRules.comboMultiplier(s.combo));
    }

    @SubscribeEvent
    public void onKnockBack(LivingKnockBackEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && isGuarding(player)) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            removeSlow(player);
            forget(player.getUUID());
        }
    }

    private static void sound(ServerPlayer player, SoundEvent sound, float volume, float pitch) {
        player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, volume, pitch);
    }
}
