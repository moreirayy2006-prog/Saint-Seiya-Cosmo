package com.cosmoawakening.block;

import com.cosmoawakening.campaign.Campaign;
import com.cosmoawakening.campaign.CampaignText;
import com.cosmoawakening.content.BossType;
import com.cosmoawakening.content.QuestBook;
import com.cosmoawakening.content.Region;
import com.cosmoawakening.entity.CosmoAttacks;
import com.cosmoawakening.entity.CosmoBossEntity;
import com.cosmoawakening.registry.ModEntities;
import com.cosmoawakening.world.Regions;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/** Clique no selo da arena para desafiar o chefe da região. */
public class ChallengeSealBlock extends Block {
    public ChallengeSealBlock(Properties properties) { super(properties); }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
                                 BlockHitResult hit) {
        if (!(player instanceof ServerPlayer serverPlayer) || !(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }
        Region region = Regions.of(level);
        if (region == null) return refuse(serverPlayer, Component.translatable("msg.cosmoawakening.seal_outside"));
        BossType boss = BossType.forRegion(region);
        if (level.getDifficulty() == Difficulty.PEACEFUL) {
            return refuse(serverPlayer, Component.translatable("msg.cosmoawakening.seal_peaceful"));
        }
        if (!Campaign.canChallenge(serverPlayer, boss)) {
            int quest = QuestBook.bossQuest(boss);
            return refuse(serverPlayer, Component.translatable("msg.cosmoawakening.seal_locked",
                    CampaignText.quest(QuestBook.QUESTS.get(quest))));
        }
        if (!serverLevel.getEntitiesOfClass(CosmoBossEntity.class, new AABB(pos).inflate(64.0)).isEmpty()) {
            return refuse(serverPlayer, Component.translatable("msg.cosmoawakening.seal_busy"));
        }
        summon(serverLevel, pos, boss);
        return InteractionResult.CONSUME;
    }

    /** Faz o chefe surgir ao norte do selo e o devolve. Também usado pelo comando de administrador. */
    @Nullable
    public static CosmoBossEntity summon(ServerLevel level, BlockPos seal, BossType type) {
        CosmoBossEntity boss = ModEntities.BOSS.get().create(level);
        if (boss == null) return null;
        boss.setBoss(type);
        boss.moveTo(seal.getX() + 0.5, seal.getY(), seal.getZ() - 5.5, 0.0F, 0.0F);
        boss.setHome(seal);
        if (!level.addFreshEntity(boss)) return null;
        Vec3 at = boss.position();
        CosmoAttacks.line(level, at.add(0, 6, 0), at, type.color);
        CosmoAttacks.ring(level, at, 2.5, type.color);
        CosmoAttacks.sound(level, at, SoundEvents.ENDER_DRAGON_GROWL, 1.0F, 1.0F);
        Component message = Component.translatable("msg.cosmoawakening.boss_arrives", boss.getDisplayName())
                .withStyle(ChatFormatting.RED, ChatFormatting.BOLD);
        for (ServerPlayer nearby : level.players()) {
            if (nearby.distanceToSqr(at) < 64 * 64) nearby.sendSystemMessage(message);
        }
        return boss;
    }

    private static InteractionResult refuse(ServerPlayer player, Component message) {
        player.displayClientMessage(message.copy().withStyle(ChatFormatting.GRAY), true);
        return InteractionResult.CONSUME;
    }
}
