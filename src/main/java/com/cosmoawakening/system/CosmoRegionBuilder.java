package com.cosmoawakening.system;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;

/** Constrói arenas-templo exploráveis no mundo atual, sem exigir dimensões externas. */
public final class CosmoRegionBuilder {
    private CosmoRegionBuilder() {}

    public static boolean build(ServerPlayer player, String region) {
        Palette p = palette(region);
        if (p == null) return false;
        ServerLevel level = player.serverLevel();
        BlockPos center = player.blockPosition().offset(0, -1, 0);
        int radius = 24;
        // Arena 49x49; limpa espaço suficiente para combate e exploração.
        for (int x=-radius; x<=radius; x++) for (int z=-radius; z<=radius; z++) {
            for (int y=1; y<=12; y++) level.setBlock(center.offset(x,y,z), Blocks.AIR.defaultBlockState(), 3);
            level.setBlock(center.offset(x,0,z), p.floor.defaultBlockState(), 3);
        }
        // Anel externo e quatro portais de entrada.
        for (int i=-radius; i<=radius; i++) {
            pillar(level, center.offset(i,1,-radius), p.pillar, 5);
            pillar(level, center.offset(i,1,radius), p.pillar, 5);
            pillar(level, center.offset(-radius,1,i), p.pillar, 5);
            pillar(level, center.offset(radius,1,i), p.pillar, 5);
        }
        for (int x=-7; x<=7; x++) for (int z=-7; z<=7; z++) {
            if (Math.abs(x)==7 || Math.abs(z)==7) level.setBlock(center.offset(x,1,z), p.accent.defaultBlockState(), 3);
        }
        // Templo central: escadaria, colunas e altar.
        for (int y=1; y<=3; y++) for (int x=-5; x<=5; x++) {
            level.setBlock(center.offset(x,y,-10+y), p.accent.defaultBlockState(), 3);
        }
        for (int x : new int[]{-5,-2,2,5}) for (int z : new int[]{-5,5}) pillar(level, center.offset(x,1,z), p.pillar, 7);
        for (int x=-2; x<=2; x++) for (int z=-2; z<=2; z++) level.setBlock(center.offset(x,1,z), p.altar.defaultBlockState(), 3);
        level.setBlock(center.offset(0,2,0), p.luminous.defaultBlockState(), 3);
        // Marcos altos nos quatro pontos cardeais para dar identidade visual à região.
        gate(level, center.offset(0,1,-radius+1), p.pillar, p.accent);
        gate(level, center.offset(0,1,radius-1), p.pillar, p.accent);
        gate(level, center.offset(-radius+1,1,0), p.pillar, p.accent);
        gate(level, center.offset(radius-1,1,0), p.pillar, p.accent);
        player.teleportTo(level, center.getX()+0.5, center.getY()+2, center.getZ()+12.5, player.getYRot(), player.getXRot());
        player.getPersistentData().putString("cosmoawakening_region", region);
        spawnGuardians(level, center, region);
        player.sendSystemMessage(net.minecraft.network.chat.Component.literal("Região construída: "+p.title+". Arena e templo estão prontos para exploração.").withStyle(net.minecraft.ChatFormatting.GOLD));
        return true;
    }

    private static void spawnGuardians(ServerLevel level, BlockPos center, String region) {
        EntityType<?>[] wave = switch (region) {
            case "sanctuary" -> new EntityType<?>[]{EntityType.ZOMBIE, EntityType.SKELETON, EntityType.STRAY};
            case "asgard" -> new EntityType<?>[]{EntityType.STRAY, EntityType.POLAR_BEAR, EntityType.PILLAGER};
            case "poseidon" -> new EntityType<?>[]{EntityType.DROWNED, EntityType.GUARDIAN, EntityType.DROWNED};
            default -> new EntityType<?>[]{EntityType.WITHER_SKELETON, EntityType.PHANTOM, EntityType.HUSK};
        };
        for (int i=0; i<6; i++) {
            @SuppressWarnings("unchecked") EntityType<? extends Mob> type = (EntityType<? extends Mob>) wave[i % wave.length];
            Mob mob = type.create(level);
            if (mob == null) continue;
            double angle = Math.PI * 2.0 * i / 6.0;
            mob.moveTo(center.getX()+Math.cos(angle)*15.0, center.getY()+1, center.getZ()+Math.sin(angle)*15.0, 0, 0);
            mob.setPersistenceRequired();
            mob.setCustomName(Component.literal(switch (region) {
                case "sanctuary" -> "Guardião do Santuário";
                case "asgard" -> "Guerreiro de Asgard";
                case "poseidon" -> "Soldado do Reino Submarino";
                default -> "Espectro do Submundo";
            }).withStyle(ChatFormatting.DARK_RED));
            mob.setCustomNameVisible(true);
            level.addFreshEntity(mob);
        }
    }

    private static void pillar(ServerLevel level, BlockPos base, Block block, int height) {
        for (int y=0; y<height; y++) level.setBlock(base.above(y), block.defaultBlockState(), 3);
        level.setBlock(base.above(height), Blocks.GLOWSTONE.defaultBlockState(), 3);
    }
    private static void gate(ServerLevel level, BlockPos base, Block pillar, Block accent) {
        for (int x=-2; x<=2; x++) {
            level.setBlock(base.offset(x,0,0), accent.defaultBlockState(), 3);
            level.setBlock(base.offset(x,5,0), accent.defaultBlockState(), 3);
        }
        for (int y=0; y<=5; y++) {
            level.setBlock(base.offset(-2,y,0), pillar.defaultBlockState(), 3);
            level.setBlock(base.offset(2,y,0), pillar.defaultBlockState(), 3);
        }
    }
    private static Palette palette(String id) {
        return switch (id) {
            case "sanctuary" -> new Palette("Santuário", Blocks.QUARTZ_BRICKS, Blocks.QUARTZ_PILLAR, Blocks.GOLD_BLOCK, Blocks.SMOOTH_QUARTZ, Blocks.SEA_LANTERN);
            case "asgard" -> new Palette("Asgard", Blocks.PACKED_ICE, Blocks.BLUE_ICE, Blocks.SPRUCE_PLANKS, Blocks.POLISHED_DIORITE, Blocks.SEA_LANTERN);
            case "poseidon" -> new Palette("Reino Submarino", Blocks.PRISMARINE_BRICKS, Blocks.PRISMARINE, Blocks.DARK_PRISMARINE, Blocks.SEA_LANTERN, Blocks.SEA_LANTERN);
            case "hades" -> new Palette("Reino dos Mortos", Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.POLISHED_BLACKSTONE, Blocks.PURPUR_BLOCK, Blocks.CRYING_OBSIDIAN, Blocks.SOUL_LANTERN);
            default -> null;
        };
    }
    private record Palette(String title, Block floor, Block pillar, Block accent, Block altar, Block luminous) {}
}
