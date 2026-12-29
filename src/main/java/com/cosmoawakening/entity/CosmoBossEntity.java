package com.cosmoawakening.entity;

import com.cosmoawakening.campaign.Campaign;
import com.cosmoawakening.content.BossType;
import com.cosmoawakening.content.WarriorType;
import com.cosmoawakening.registry.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Chefe de região: três fases, ataques anunciados com partículas (todos podem ser evitados),
 * barra de vida e recompensa para quem participou.
 */
public class CosmoBossEntity extends Monster {
    private static final EntityDataAccessor<Integer> BOSS =
            SynchedEntityData.defineId(CosmoBossEntity.class, EntityDataSerializers.INT);
    private static final int ARENA_RADIUS = 32;

    private final ServerBossEvent bar = new ServerBossEvent(Component.empty(), BossEvent.BossBarColor.WHITE,
            BossEvent.BossBarOverlay.NOTCHED_6);
    private final Set<UUID> participants = new LinkedHashSet<>();
    private final Set<UUID> struck = new HashSet<>();
    private final List<Vec3> marks = new ArrayList<>();
    private BlockPos home;
    private BossType.Attack attack;
    private Vec3 aim = Vec3.ZERO;
    private int attackTicks;
    private int nextAttackAt = 60;
    private int lonelyTicks;
    private int phase = 1;
    private boolean rewarded;

    public CosmoBossEntity(EntityType<? extends CosmoBossEntity> type, Level level) {
        super(type, level);
        xpReward = 150;
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 200.0)
                .add(Attributes.ATTACK_DAMAGE, 8.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.FOLLOW_RANGE, 32.0)
                .add(Attributes.ARMOR, 8.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(BOSS, 0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new HoldWhileAttackingGoal());
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16.0F));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    /** Enquanto um ataque está em curso o chefe não persegue: é isso que torna os avisos justos. */
    private final class HoldWhileAttackingGoal extends Goal {
        private HoldWhileAttackingGoal() { setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }

        @Override
        public boolean canUse() { return attack != null; }

        @Override
        public boolean canContinueToUse() { return attack != null; }

        @Override
        public void start() { getNavigation().stop(); }
    }

    public BossType boss() { return BossType.byIndex(entityData.get(BOSS)); }

    public void setBoss(BossType type) {
        entityData.set(BOSS, type.ordinal());
        base(Attributes.MAX_HEALTH, type.health);
        base(Attributes.ATTACK_DAMAGE, type.damage);
        setHealth(getMaxHealth());
        updateBar();
    }

    /** Centro da arena: o chefe volta para cá se for levado para longe. */
    public void setHome(BlockPos pos) { home = pos; }

    private void base(Attribute attribute, double value) {
        AttributeInstance instance = getAttribute(attribute);
        if (instance != null) instance.setBaseValue(value);
    }

    private void updateBar() {
        bar.setName(getDisplayName());
        bar.setColor(switch (boss()) {
            case VAREK -> BossEvent.BossBarColor.RED;
            case HROLF -> BossEvent.BossBarColor.BLUE;
            case NERIDA -> BossEvent.BossBarColor.GREEN;
            case REMADOR -> BossEvent.BossBarColor.PURPLE;
            case ASTER -> BossEvent.BossBarColor.YELLOW;
        });
    }

    @Override
    protected Component getTypeName() {
        BossType type = boss();
        return Component.translatableWithFallback("boss.cosmoawakening." + type.id, type.label)
                .withStyle(ChatFormatting.RED);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (home == null) home = blockPosition();
        bar.setProgress(getHealth() / getMaxHealth());
        updatePhase();
        stayInArena();
        recoverWhenAlone();
        tickAttack();
    }

    private void updatePhase() {
        int now = BossType.phaseFor(getHealth() / getMaxHealth());
        if (now > phase && level() instanceof ServerLevel level) {
            Component message = Component.translatable("msg.cosmoawakening.boss_phase", getDisplayName(), now)
                    .withStyle(ChatFormatting.RED);
            for (ServerPlayer player : bar.getPlayers()) player.displayClientMessage(message, true);
            CosmoAttacks.ring(level, position(), 3.0, boss().color);
            CosmoAttacks.sound(level, position(), SoundEvents.ENDER_DRAGON_GROWL, 0.8F, 1.3F);
        }
        phase = now;
    }

    private void stayInArena() {
        if (blockPosition().distSqr(home) <= ARENA_RADIUS * ARENA_RADIUS) return;
        teleportTo(home.getX() + 0.5, home.getY() + 1.0, home.getZ() + 0.5);
        setTarget(null);
        attack = null;
    }

    /**
     * Sem adversário por 20 segundos, o chefe recupera a vida e esquece quem lutou: não dá para vencê-lo aos
     * poucos fugindo, nem ganhar a recompensa de uma luta abandonada.
     */
    private void recoverWhenAlone() {
        lonelyTicks = getTarget() == null ? lonelyTicks + 1 : 0;
        if (lonelyTicks != 400) return;
        participants.clear();
        if (getHealth() < getMaxHealth()) heal(getMaxHealth());
    }

    private float damage() { return (float) getAttributeValue(Attributes.ATTACK_DAMAGE); }

    private void tickAttack() {
        if (!(level() instanceof ServerLevel level)) return;
        LivingEntity target = getTarget();
        if (attack == null) {
            if (target == null || !target.isAlive() || tickCount < nextAttackAt) return;
            BossType.Attack[] options = boss().attacks(phase);
            start(level, options[random.nextInt(options.length)], target);
            return;
        }
        attackTicks++;
        getNavigation().stop();
        int color = boss().color;
        switch (attack) {
            case CHARGE -> charge(level, color);
            case SHOCKWAVE -> shockwave(level, color);
            case VOLLEY -> volley(level, color);
            case PULL -> pull(level, color);
            case STARFALL -> starfall(level, color);
            case SUMMON -> summon(level, color);
        }
    }

    private void start(ServerLevel level, BossType.Attack next, LivingEntity target) {
        attack = next;
        attackTicks = 0;
        aim = target.position();
        struck.clear();
        marks.clear();
        if (next == BossType.Attack.STARFALL) {
            for (Player player : level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(24.0))) {
                marks.add(player.position());
            }
            for (int i = 0; i < 2 + phase; i++) {
                marks.add(target.position().add((random.nextDouble() - 0.5) * 12, 0, (random.nextDouble() - 0.5) * 12));
            }
        }
        CosmoAttacks.sound(level, position(), SoundEvents.EVOKER_PREPARE_ATTACK, 1.5F, 1.0F);
    }

    private void finish() {
        attack = null;
        nextAttackAt = tickCount + (phase >= 3 ? 50 : phase == 2 ? 70 : 90);
    }

    /** Investida em linha reta na direção mostrada; saia da linha. */
    private void charge(ServerLevel level, int color) {
        if (attackTicks < 20) {
            getLookControl().setLookAt(aim.x, aim.y + 1.0, aim.z);
            if (attackTicks % 4 == 0) CosmoAttacks.line(level, position().add(0, 0.2, 0), aim.add(0, 0.2, 0), color);
            return;
        }
        if (attackTicks == 20) {
            Vec3 direction = aim.subtract(position()).multiply(1.0, 0.0, 1.0).normalize();
            setDeltaMovement(direction.x * 1.8, 0.2, direction.z * 1.8);
        }
        CosmoAttacks.burst(level, position().add(0, 1.0, 0), color, 8, 0.4);
        for (Player player : level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(0.6))) {
            if (!struck.contains(player.getUUID()) && CosmoAttacks.hit(this, player, damage() * 1.4F)) {
                struck.add(player.getUUID());
            }
        }
        if (attackTicks >= 34) finish();
    }

    /** Onda no chão: pule no momento do impacto para escapar. */
    private void shockwave(ServerLevel level, int color) {
        if (attackTicks < 25) {
            if (attackTicks % 5 == 0) CosmoAttacks.ring(level, position(), 6.0, color);
            return;
        }
        for (int r = 2; r <= 6; r += 2) CosmoAttacks.ring(level, position(), r, color);
        CosmoAttacks.sound(level, position(), SoundEvents.GENERIC_EXPLODE, 1.0F, 1.2F);
        for (Player player : level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(6.0, 2.0, 6.0))) {
            if (player.onGround() && horizontalDistance(player.position()) <= 6.0
                    && CosmoAttacks.hit(this, player, damage() * 1.2F)) {
                player.knockback(1.2, getX() - player.getX(), getZ() - player.getZ());
                player.hurtMarked = true;
            }
        }
        finish();
    }

    /** Três disparos seguidos: continue se movendo. */
    private void volley(ServerLevel level, int color) {
        LivingEntity target = getTarget();
        if (target == null) {
            finish();
            return;
        }
        getLookControl().setLookAt(target.getX(), target.getEyeY(), target.getZ());
        if (attackTicks == 7 || attackTicks == 17 || attackTicks == 27) aim = target.getEyePosition().subtract(0, 0.4, 0);
        if (attackTicks < 37 && attackTicks % 4 == 0) CosmoAttacks.burst(level, position().add(0, 1.8, 0), color, 6, 0.4);
        if (attackTicks == 15 || attackTicks == 25 || attackTicks == 35) CosmoAttacks.bolt(this, aim, damage() * 0.8F, color);
        if (attackTicks >= 36) finish();
    }

    /** Puxa quem estiver por perto e golpeia; afaste-se antes do fim da preparação. */
    private void pull(ServerLevel level, int color) {
        if (attackTicks < 25) {
            if (attackTicks % 5 == 0) CosmoAttacks.ring(level, position(), 12.0 - attackTicks * 0.4, color);
            return;
        }
        for (Player player : level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(12.0, 4.0, 12.0))) {
            if (horizontalDistance(player.position()) > 12.0 || !hasLineOfSight(player)) continue;
            // O dano empurra para longe; o puxão vem depois para prevalecer.
            CosmoAttacks.hit(this, player, damage() * 0.6F);
            Vec3 toBoss = position().subtract(player.position()).normalize();
            player.setDeltaMovement(toBoss.x * 1.3, 0.35, toBoss.z * 1.3);
            player.hurtMarked = true;
        }
        CosmoAttacks.sound(level, position(), SoundEvents.TRIDENT_RIPTIDE_1, 1.0F, 0.8F);
        finish();
    }

    /** Marcas no chão que explodem depois de um segundo e meio. */
    private void starfall(ServerLevel level, int color) {
        if (attackTicks < 30) {
            if (attackTicks % 5 == 0) for (Vec3 mark : marks) CosmoAttacks.ring(level, mark, 2.0, color);
            return;
        }
        for (Vec3 mark : marks) {
            CosmoAttacks.line(level, mark.add(0, 8.0, 0), mark, color);
            CosmoAttacks.burst(level, mark, color, 30, 0.8);
        }
        CosmoAttacks.sound(level, aim, SoundEvents.GENERIC_EXPLODE, 1.0F, 1.6F);
        for (Player player : level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(32.0))) {
            for (Vec3 mark : marks) {
                double dx = player.getX() - mark.x, dz = player.getZ() - mark.z;
                if (dx * dx + dz * dz <= 4.0 && Math.abs(player.getY() - mark.y) < 3.0) {
                    CosmoAttacks.hit(this, player, damage() * 1.1F);
                    break;
                }
            }
        }
        finish();
    }

    /** Fase 3: chama até dois guerreiros da região. */
    private void summon(ServerLevel level, int color) {
        if (attackTicks < 20) {
            if (attackTicks % 4 == 0) CosmoAttacks.burst(level, position().add(0, 2.2, 0), color, 10, 0.6);
            return;
        }
        int alive = level.getEntitiesOfClass(CosmoWarriorEntity.class, getBoundingBox().inflate(32.0)).size();
        for (int i = 0; i < Math.min(2, 4 - alive); i++) {
            CosmoWarriorEntity warrior = ModEntities.WARRIOR.get().create(level);
            if (warrior == null) break;
            double side = i == 0 ? 2.5 : -2.5;
            warrior.moveTo(getX() + side, getY(), getZ() + 1.0, getYRot(), 0.0F);
            warrior.finalizeSpawn(level, level.getCurrentDifficultyAt(warrior.blockPosition()), MobSpawnType.MOB_SUMMONED,
                    null, null);
            warrior.setWarrior(WarriorType.forRegion(boss().region));
            warrior.setTarget(getTarget());
            level.addFreshEntity(warrior);
            CosmoAttacks.burst(level, warrior.position().add(0, 1.0, 0), color, 20, 0.5);
        }
        finish();
    }

    private double horizontalDistance(Vec3 point) {
        double dx = point.x - getX(), dz = point.z - getZ();
        return Math.sqrt(dx * dx + dz * dz);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (hurt && source.getEntity() instanceof ServerPlayer player) participants.add(player.getUUID());
        return hurt;
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (rewarded || !isDeadOrDying() || !(level() instanceof ServerLevel level)) return;
        rewarded = true;
        bar.removeAllPlayers();
        // super.hurt chama die() antes de hurt() anotar o atacante: quem deu o golpe final entra aqui.
        if (source.getEntity() instanceof ServerPlayer killer) participants.add(killer.getUUID());
        for (UUID id : participants) {
            ServerPlayer player = level.getServer().getPlayerList().getPlayer(id);
            if (player != null && player.level() == level && player.distanceToSqr(this) < 96.0 * 96.0) {
                Campaign.bossDefeated(player, boss());
            }
        }
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        bar.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        bar.removePlayer(player);
    }

    @Override
    public boolean removeWhenFarAway(double distance) { return false; }

    @Override
    public boolean canChangeDimensions() { return false; }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) { return false; }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("Boss", boss().id);
        if (home != null) tag.put("Home", NbtUtils.writeBlockPos(home));
        ListTag list = new ListTag();
        for (UUID id : participants) list.add(NbtUtils.createUUID(id));
        tag.put("Participants", list);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        BossType type = BossType.byId(tag.getString("Boss"));
        if (type != null) {
            if (tag.contains("Attributes")) entityData.set(BOSS, type.ordinal());
            else setBoss(type);
        }
        if (tag.contains("Home", Tag.TAG_COMPOUND)) home = NbtUtils.readBlockPos(tag.getCompound("Home"));
        participants.clear();
        for (Tag entry : tag.getList("Participants", Tag.TAG_INT_ARRAY)) participants.add(NbtUtils.loadUUID(entry));
        updateBar();
    }
}
