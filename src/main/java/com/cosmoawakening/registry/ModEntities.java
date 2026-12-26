package com.cosmoawakening.registry;

import com.cosmoawakening.CosmoAwakening;
import com.cosmoawakening.entity.CosmoBossEntity;
import com.cosmoawakening.entity.CosmoWarriorEntity;
import com.cosmoawakening.entity.MasterEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, CosmoAwakening.MOD_ID);

    public static final RegistryObject<EntityType<MasterEntity>> MASTER = ENTITIES.register("master",
            () -> EntityType.Builder.<MasterEntity>of(MasterEntity::new, MobCategory.MISC)
                    .sized(0.6F, 1.95F).clientTrackingRange(10).build("master"));

    public static final RegistryObject<EntityType<CosmoWarriorEntity>> WARRIOR = ENTITIES.register("warrior",
            () -> EntityType.Builder.<CosmoWarriorEntity>of(CosmoWarriorEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F).clientTrackingRange(8).build("warrior"));

    public static final RegistryObject<EntityType<CosmoBossEntity>> BOSS = ENTITIES.register("boss",
            () -> EntityType.Builder.<CosmoBossEntity>of(CosmoBossEntity::new, MobCategory.MONSTER)
                    .sized(0.8F, 2.5F).clientTrackingRange(12).build("boss"));

    private ModEntities() {}
}
