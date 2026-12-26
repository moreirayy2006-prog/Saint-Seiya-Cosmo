package com.cosmoawakening.entity;

import com.cosmoawakening.CosmoAwakening;
import com.cosmoawakening.registry.ModEntities;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = CosmoAwakening.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModEntityEvents {
    private ModEntityEvents() {}

    @SubscribeEvent
    public static void attributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.MASTER.get(), MasterEntity.createAttributes().build());
        event.put(ModEntities.WARRIOR.get(), CosmoWarriorEntity.createAttributes().build());
        event.put(ModEntities.BOSS.get(), CosmoBossEntity.createAttributes().build());
    }

    @SubscribeEvent
    public static void spawns(SpawnPlacementRegisterEvent event) {
        event.register(ModEntities.WARRIOR.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, CosmoWarriorEntity::canSpawn,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
    }
}
