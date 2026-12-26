package com.cosmoawakening.registry;

import com.cosmoawakening.CosmoAwakening;
import com.cosmoawakening.block.ChallengeSealBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, CosmoAwakening.MOD_ID);

    /** Selo das arenas: chama o chefe da região. Não pode ser quebrado em sobrevivência. */
    public static final RegistryObject<Block> CHALLENGE_SEAL = BLOCKS.register("challenge_seal",
            () -> new ChallengeSealBlock(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD)
                    .strength(-1.0F, 3600000.0F).lightLevel(state -> 12).sound(SoundType.STONE).noLootTable()));

    private ModBlocks() {}
}
