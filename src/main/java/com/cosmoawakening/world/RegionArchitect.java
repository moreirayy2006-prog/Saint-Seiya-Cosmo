package com.cosmoawakening.world;

import com.cosmoawakening.CosmoAwakening;
import com.cosmoawakening.content.MasterType;
import com.cosmoawakening.content.Region;
import com.cosmoawakening.entity.MasterEntity;
import com.cosmoawakening.registry.ModBlocks;
import com.cosmoawakening.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.Arrays;

/**
 * Constrói o santuário de cada região na primeira visita: praça, arena com o Selo do Desafio,
 * templo com o mestre e um baú, e enfeites próprios de cada lugar.
 */
public final class RegionArchitect {
    private static final int PLAZA = 22;
    private static final int GARDEN = 40;
    private static final int TEMPLE_BACK = -20;
    private static final int TEMPLE_FRONT = -13;

    private record Theme(Block floor, Block foundation, Block pillar, Block accent, Block step, Block light) {}

    private RegionArchitect() {}

    public static void ensureBuilt(ServerLevel level, Region region) {
        RegionData data = RegionData.get(level);
        if (data.built()) return;
        for (int cx = -3; cx <= 2; cx++) {
            for (int cz = -3; cz <= 2; cz++) level.getChunk(cx, cz);
        }
        int floor = floorHeight(level, region);
        build(level, region, floor);
        data.markBuilt(floor);
    }

    /** Ponto de chegada do Astrolábio, ao sul da arena e virado para o templo. */
    public static BlockPos arrival(ServerLevel level, Region region) {
        return new BlockPos(0, RegionData.get(level).floorY() + 1, 16);
    }

    /** Em volta do centro, até esta distância, nenhum guerreiro surge sozinho. */
    public static int safeRadius(Region region) {
        // Os Elíseos são ilhas soltas: os vigias surgem no jardim em volta da praça, senão seria preciso
        // construir pontes para alcançá-los.
        return region == Region.ELISEOS ? PLAZA + 3 : 48;
    }

    /** Distância máxima em que os guerreiros surgem: nos Elíseos só no jardim, não nas ilhas inalcançáveis. */
    public static int spawnLimit(Region region) {
        return region == Region.ELISEOS ? GARDEN : Integer.MAX_VALUE;
    }

    private static int floorHeight(ServerLevel level, Region region) {
        return switch (region) {
            case SUBMARINO -> 13;
            case SUBMUNDO -> 22;
            case ELISEOS -> 128;
            case SANTUARIO, ASGARD -> terrainHeight(level);
        };
    }

    /**
     * Altura típica do relevo sob a praça, calculada pelo gerador (sem árvores): assim ela assenta no chão, em
     * vez de ficar na altura de uma copa de árvore ou de um único pico no centro.
     */
    private static int terrainHeight(ServerLevel level) {
        ChunkGenerator generator = level.getChunkSource().getGenerator();
        int[] heights = new int[25];
        int i = 0;
        for (int x = -16; x <= 16; x += 8) {
            for (int z = -16; z <= 16; z += 8) {
                heights[i++] = generator.getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, level,
                        level.getChunkSource().randomState());
            }
        }
        Arrays.sort(heights);
        // getBaseHeight devolve o primeiro bloco livre; o piso fica no bloco sólido logo abaixo.
        return Mth.clamp(heights[heights.length / 2] - 1, 63, 150);
    }

    private static Theme theme(Region region) {
        return switch (region) {
            case SANTUARIO -> new Theme(Blocks.SMOOTH_QUARTZ, Blocks.STONE_BRICKS, Blocks.QUARTZ_PILLAR,
                    Blocks.CHISELED_QUARTZ_BLOCK, Blocks.SMOOTH_QUARTZ_SLAB, Blocks.LANTERN);
            case ASGARD -> new Theme(Blocks.STONE_BRICKS, Blocks.POLISHED_ANDESITE, Blocks.STRIPPED_SPRUCE_LOG,
                    Blocks.BLUE_ICE, Blocks.SPRUCE_SLAB, Blocks.LANTERN);
            case SUBMARINO -> new Theme(Blocks.PRISMARINE_BRICKS, Blocks.PRISMARINE, Blocks.DARK_PRISMARINE,
                    Blocks.CALCITE, Blocks.PRISMARINE_BRICK_SLAB, Blocks.SEA_LANTERN);
            case SUBMUNDO -> new Theme(Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.BLACKSTONE, Blocks.POLISHED_BASALT,
                    Blocks.CRYING_OBSIDIAN, Blocks.POLISHED_BLACKSTONE_BRICK_SLAB, Blocks.SOUL_LANTERN);
            case ELISEOS -> new Theme(Blocks.QUARTZ_BRICKS, Blocks.CALCITE, Blocks.QUARTZ_PILLAR,
                    Blocks.PEARLESCENT_FROGLIGHT, Blocks.SMOOTH_QUARTZ_SLAB, Blocks.LANTERN);
        };
    }

    private static void build(ServerLevel level, Region region, int floor) {
        Theme theme = theme(region);
        plaza(level, region, theme, floor);
        arena(level, theme, floor);
        temple(level, region, theme, floor);
        ornaments(level, region, theme, floor);
        if (region == Region.ELISEOS) {
            outerGarden(level, theme, floor);
            distantIslands(level, theme, floor);
        }
        master(level, region, floor);
    }

    private static void plaza(ServerLevel level, Region region, Theme theme, int floor) {
        boolean terrain = region == Region.SANTUARIO || region == Region.ASGARD;
        for (int x = -PLAZA; x <= PLAZA; x++) {
            for (int z = -PLAZA; z <= PLAZA; z++) {
                double distance = Math.sqrt(x * x + z * z);
                if (distance > PLAZA + 0.5) continue;
                // Em relevo natural limpa até a superfície, para a praça não virar uma caverna sob a montanha.
                // Nas outras regiões não: acima do Reino Submarino ficam a barreira e a água.
                int top = floor + 14;
                if (terrain) top = Math.max(top, level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1);
                set(level, x, floor, z, distance > PLAZA - 1.5 ? theme.accent : theme.floor);
                int depth = region == Region.ELISEOS ? 2 + (int) ((PLAZA - distance) / 2.5) : 3;
                for (int d = 1; d <= depth; d++) set(level, x, floor - d, z, theme.foundation);
                // Em encosta, o alicerce desce até encontrar chão, para a praça não ficar pendurada no ar.
                for (int y = floor - depth - 1; terrain && y >= floor - 16
                        && level.getBlockState(new BlockPos(x, y, z)).canBeReplaced(); y--) {
                    set(level, x, y, z, theme.foundation);
                }
                for (int y = floor + 1; y <= top; y++) set(level, x, y, z, Blocks.AIR);
            }
        }
        for (int z = -11; z <= 17; z++) set(level, 0, floor, z, theme.accent);
    }

    private static void arena(ServerLevel level, Theme theme, int floor) {
        for (int i = 0; i < 72; i++) {
            double angle = Math.PI * 2 * i / 72;
            set(level, (int) Math.round(Math.cos(angle) * 9), floor, (int) Math.round(Math.sin(angle) * 9), theme.accent);
        }
        for (int i = 0; i < 8; i++) {
            double angle = Math.PI * 2 * i / 8 + Math.PI / 8;
            int x = (int) Math.round(Math.cos(angle) * 11);
            int z = (int) Math.round(Math.sin(angle) * 11);
            column(level, x, z, floor + 1, 3, theme.pillar);
            set(level, x, floor + 4, z, theme.light);
        }
        set(level, 0, floor + 1, 0, ModBlocks.CHALLENGE_SEAL.get());
    }

    private static void temple(ServerLevel level, Region region, Theme theme, int floor) {
        for (int x = -7; x <= 7; x++) {
            for (int z = TEMPLE_BACK; z <= TEMPLE_FRONT; z++) set(level, x, floor + 1, z, theme.floor);
        }
        for (int x = -3; x <= 3; x++) set(level, x, floor + 1, TEMPLE_FRONT + 1, theme.step);
        for (int x : new int[]{-7, -3, 3, 7}) {
            column(level, x, TEMPLE_BACK, floor + 2, 5, theme.pillar);
            column(level, x, TEMPLE_FRONT, floor + 2, 5, theme.pillar);
        }
        for (int x = -6; x <= 6; x++) {
            for (int y = 2; y <= 4; y++) {
                if (Math.abs(x) != 3) set(level, x, floor + y, TEMPLE_BACK, theme.foundation);
            }
        }
        for (int x = -8; x <= 8; x++) {
            for (int z = TEMPLE_BACK - 1; z <= TEMPLE_FRONT + 1; z++) {
                boolean edge = Math.abs(x) == 8 || z == TEMPLE_BACK - 1 || z == TEMPLE_FRONT + 1;
                set(level, x, floor + 7, z, edge ? theme.accent : theme.foundation);
            }
        }
        set(level, 0, floor + 2, TEMPLE_BACK + 2, theme.accent);
        set(level, 0, floor + 3, TEMPLE_BACK + 2, theme.light);
        for (int x : new int[]{-6, 6}) set(level, x, floor + 2, TEMPLE_FRONT - 1, theme.light);

        BlockPos chest = new BlockPos(3, floor + 2, TEMPLE_BACK + 1);
        level.setBlock(chest, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH),
                Block.UPDATE_CLIENTS);
        RandomizableContainerBlockEntity.setLootTable(level, level.getRandom(), chest,
                new ResourceLocation(CosmoAwakening.MOD_ID, "chests/" + region.id));
    }

    private static void ornaments(ServerLevel level, Region region, Theme theme, int floor) {
        for (int i = 0; i < 8; i++) {
            double angle = Math.PI * 2 * i / 8 + Math.PI / 8;
            int x = (int) Math.round(Math.cos(angle) * 18);
            int z = (int) Math.round(Math.sin(angle) * 18);
            if (z <= TEMPLE_FRONT && Math.abs(x) <= 9) continue;
            switch (region) {
                case SANTUARIO -> {
                    int height = 2 + i * 3 % 4;
                    column(level, x, z, floor + 1, height, theme.pillar);
                    set(level, x, floor + 1 + height, z, height >= 4 ? Blocks.CHISELED_QUARTZ_BLOCK : theme.step);
                }
                case ASGARD -> {
                    column(level, x, z, floor + 1, 3 + i % 3, Blocks.PACKED_ICE);
                    set(level, x, floor + 4 + i % 3, z, Blocks.BLUE_ICE);
                    for (int dx = -1; dx <= 1; dx++) set(level, x + dx, floor + 1, z + 1, Blocks.SNOW);
                }
                case SUBMARINO -> {
                    column(level, x, z, floor + 1, 4, theme.pillar);
                    set(level, x, floor + 5, z, Blocks.SEA_LANTERN);
                    set(level, x + 1, floor + 1, z, Blocks.DARK_PRISMARINE);
                    set(level, x - 1, floor + 1, z, Blocks.PRISMARINE);
                }
                case SUBMUNDO -> {
                    column(level, x, z, floor + 1, 2, theme.pillar);
                    set(level, x, floor + 3, z, Blocks.SOUL_CAMPFIRE);
                }
                case ELISEOS -> garden(level, x, z, floor);
            }
        }
        if (region == Region.ELISEOS) {
            for (int x = -16; x <= 16; x++) {
                for (int z = -10; z <= 16; z++) {
                    double distance = Math.sqrt(x * x + z * z);
                    if (distance < 12.5 || distance > 16.5 || Math.abs(x) <= 2 || (x * 31 + z * 17) % 3 != 0) continue;
                    set(level, x, floor, z, Blocks.GRASS_BLOCK);
                    set(level, x, floor + 1, z, (x + z) % 2 == 0 ? Blocks.OXEYE_DAISY : Blocks.ALLIUM);
                }
            }
        }
    }

    /** Anel de relva e árvores em volta da praça, com mureta: os Elíseos flutuam no vazio. */
    private static void outerGarden(ServerLevel level, Theme theme, int floor) {
        for (int x = -GARDEN; x <= GARDEN; x++) {
            for (int z = -GARDEN; z <= GARDEN; z++) {
                double distance = Math.sqrt(x * x + z * z);
                if (distance <= PLAZA + 0.5 || distance > GARDEN + 0.5) continue;
                set(level, x, floor, z, Blocks.GRASS_BLOCK);
                int depth = 2 + (int) ((GARDEN - distance) / 4.0);
                for (int d = 1; d <= depth; d++) set(level, x, floor - d, z, theme.foundation);
                for (int y = 1; y <= 8; y++) set(level, x, floor + y, z, Blocks.AIR);
                if (distance > GARDEN - 0.5) set(level, x, floor + 1, z, theme.accent);
                else if (Math.floorMod(x * 31 + z * 17, 13) == 0) {
                    set(level, x, floor + 1, z, Math.floorMod(x + z, 2) == 0 ? Blocks.OXEYE_DAISY : Blocks.ALLIUM);
                }
            }
        }
        for (int i = 0; i < 10; i++) {
            double angle = Math.PI * 2 * i / 10 + Math.PI / 10;
            garden(level, (int) Math.round(Math.cos(angle) * 32), (int) Math.round(Math.sin(angle) * 32), floor);
        }
    }

    /** Ilhas soltas ao longe, só paisagem. Cada linha: x, z, altura sobre a praça e raio. */
    private static final int[][] ISLANDS = {
            {-62, -34, 6, 7}, {58, -48, -4, 9}, {72, 22, 10, 6}, {-70, 30, -8, 8},
            {8, -78, 14, 10}, {-20, 74, -2, 6}, {46, 62, 4, 5}};

    private static void distantIslands(ServerLevel level, Theme theme, int floor) {
        for (int[] island : ISLANDS) {
            int cx = island[0], cz = island[1], top = floor + island[2], radius = island[3];
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    double distance = Math.sqrt(dx * dx + dz * dz);
                    if (distance > radius + 0.5) continue;
                    int x = cx + dx, z = cz + dz;
                    set(level, x, top, z, Blocks.GRASS_BLOCK);
                    // Cone invertido e irregular por baixo.
                    int depth = 1 + (int) ((radius - distance) * 0.9) + Math.floorMod(x * 73 + z * 151, 3);
                    for (int d = 1; d <= depth; d++) set(level, x, top - d, z, d <= 2 ? Blocks.DIRT : theme.foundation);
                    if (Math.floorMod(x * 31 + z * 17, 11) == 0) {
                        set(level, x, top + 1, z, Math.floorMod(x + z, 2) == 0 ? Blocks.OXEYE_DAISY : Blocks.ALLIUM);
                    }
                }
            }
            garden(level, cx, cz, top);
            if (radius >= 8) garden(level, cx + radius / 2, cz - radius / 2, top);
        }
    }

    /** Árvore florida dos Elíseos. */
    private static void garden(ServerLevel level, int x, int z, int floor) {
        set(level, x, floor, z, Blocks.GRASS_BLOCK);
        column(level, x, z, floor + 1, 3, Blocks.STRIPPED_BIRCH_LOG);
        BlockState leaves = Blocks.FLOWERING_AZALEA_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                for (int dy = 0; dy <= 2; dy++) {
                    if (Math.abs(dx) + Math.abs(dz) + dy > 3 || (dx == 0 && dz == 0 && dy == 0)) continue;
                    level.setBlock(new BlockPos(x + dx, floor + 3 + dy, z + dz), leaves, Block.UPDATE_CLIENTS);
                }
            }
        }
    }

    private static void master(ServerLevel level, Region region, int floor) {
        MasterEntity master = ModEntities.MASTER.get().create(level);
        if (master == null) return;
        master.setMaster(MasterType.forRegion(region));
        master.moveTo(0.5, floor + 2, TEMPLE_BACK + 4.5, 0.0F, 0.0F);
        level.addFreshEntity(master);
    }

    private static void column(ServerLevel level, int x, int z, int fromY, int height, Block block) {
        for (int i = 0; i < height; i++) set(level, x, fromY + i, z, block);
    }

    private static void set(ServerLevel level, int x, int y, int z, Block block) {
        level.setBlock(new BlockPos(x, y, z), block.defaultBlockState(), Block.UPDATE_CLIENTS);
    }
}
