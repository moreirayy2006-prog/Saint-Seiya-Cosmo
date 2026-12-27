package com.cosmoawakening.entity;

import com.cosmoawakening.content.Region;
import com.cosmoawakening.content.WarriorType;
import com.cosmoawakening.registry.ModItems;
import com.cosmoawakening.world.RegionArchitect;
import com.cosmoawakening.world.Regions;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;

import javax.annotation.Nullable;

/** Inimigo comum. A variante depende da região onde ele aparece. */
public class CosmoWarriorEntity extends Monster {
    private static final EntityDataAccessor<Integer> WARRIOR =
            SynchedEntityData.defineId(CosmoWarriorEntity.class, EntityDataSerializers.INT);

    public CosmoWarriorEntity(EntityType<? extends CosmoWarriorEntity> type, Level level) {
        super(type, level);
        xpReward = 12;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 24.0)
                .add(Attributes.ATTACK_DAMAGE, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.27)
                .add(Attributes.FOLLOW_RANGE, 24.0)
                .add(Attributes.ARMOR, 2.0);
    }

    /** Condições do surgimento natural: longe do templo central e fora do modo pacífico. */
    public static boolean canSpawn(EntityType<CosmoWarriorEntity> type, ServerLevelAccessor level, MobSpawnType reason,
                                   BlockPos pos, RandomSource random) {
        Region region = Regions.of(level.getLevel());
        long safe = region == null ? 48 : RegionArchitect.safeRadius(region);
        long limit = region == null ? Integer.MAX_VALUE : RegionArchitect.spawnLimit(region);
        long distance = (long) pos.getX() * pos.getX() + (long) pos.getZ() * pos.getZ();
        return level.getDifficulty() != Difficulty.PEACEFUL
                && distance > safe * safe && distance <= limit * limit
                && random.nextInt(3) == 0
                && Mob.checkMobSpawnRules(type, level, reason, pos, random);
    }

    /**
     * Monstros comuns recusam surgir em lugar claro. Os guerreiros não se importam com a luz: sem isto eles
     * nunca apareceriam no Reino Submarino nem nos Elíseos, e a campanha ficaria travada.
     */
    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) { return 0.0F; }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(WARRIOR, 0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new CosmoBoltGoal(this));
        goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.1, false));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public WarriorType warrior() { return WarriorType.byIndex(entityData.get(WARRIOR)); }

    /** Define a variante e aplica a vida e a força dela. */
    public void setWarrior(WarriorType type) {
        entityData.set(WARRIOR, type.ordinal());
        base(Attributes.MAX_HEALTH, type.health);
        base(Attributes.ATTACK_DAMAGE, type.damage);
        base(Attributes.MOVEMENT_SPEED, type.speed);
        base(Attributes.ARMOR, type.armor);
        setHealth(getMaxHealth());
    }

    private void base(Attribute attribute, double value) {
        AttributeInstance instance = getAttribute(attribute);
        if (instance != null) instance.setBaseValue(value);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
                                        @Nullable SpawnGroupData data, @Nullable CompoundTag tag) {
        Region region = Regions.of(level.getLevel());
        setWarrior(region != null ? WarriorType.forRegion(region)
                : WarriorType.byIndex(random.nextInt(WarriorType.values().length)));
        return super.finalizeSpawn(level, difficulty, reason, data, tag);
    }

    @Override
    protected Component getTypeName() {
        WarriorType type = warrior();
        return Component.translatableWithFallback("warrior.cosmoawakening." + type.id, type.label);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("Warrior", warrior().id);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        WarriorType type = WarriorType.byId(tag.getString("Warrior"));
        if (type == null) return;
        // Um /summon só com a variante ainda precisa receber a vida e a força dela.
        if (tag.contains("Attributes")) entityData.set(WARRIOR, type.ordinal());
        else setWarrior(type);
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        int shards = random.nextInt(2 + looting);
        if (shards > 0) spawnAtLocation(new ItemStack(ModItems.COSMO_SHARD.get(), shards));
    }
}
