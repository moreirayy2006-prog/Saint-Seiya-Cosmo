package com.cosmoawakening.command;

import com.cosmoawakening.block.ChallengeSealBlock;
import com.cosmoawakening.campaign.Campaign;
import com.cosmoawakening.campaign.CampaignText;
import com.cosmoawakening.content.BossType;
import com.cosmoawakening.content.MasterType;
import com.cosmoawakening.content.Region;
import com.cosmoawakening.content.WarriorType;
import com.cosmoawakening.entity.CosmoWarriorEntity;
import com.cosmoawakening.entity.MasterEntity;
import com.cosmoawakening.registry.ModEntities;
import com.cosmoawakening.world.Travel;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Comandos da campanha, das viagens e dos personagens. */
public class WorldCommands {
    @SubscribeEvent
    public void register(RegisterCommandsEvent event) {
        LiteralArgumentBuilder<CommandSourceStack> travel = Commands.literal("travel").requires(s -> s.hasPermission(2))
                .then(Commands.literal("home").executes(c -> home(player(c.getSource()))));
        for (Region region : Region.values()) {
            travel.then(Commands.literal(region.id).executes(c -> travel(player(c.getSource()), region)));
        }

        LiteralArgumentBuilder<CommandSourceStack> masters = Commands.literal("master");
        for (MasterType type : MasterType.values()) {
            masters.then(Commands.literal(type.id).executes(c -> spawnMaster(player(c.getSource()), type)));
        }
        LiteralArgumentBuilder<CommandSourceStack> warriors = Commands.literal("warrior");
        for (WarriorType type : WarriorType.values()) {
            warriors.then(Commands.literal(type.id).executes(c -> spawnWarrior(player(c.getSource()), type)));
        }
        LiteralArgumentBuilder<CommandSourceStack> bosses = Commands.literal("boss");
        for (BossType type : BossType.values()) {
            bosses.then(Commands.literal(type.id).executes(c -> spawnBoss(player(c.getSource()), type)));
        }

        event.getDispatcher().register(Commands.literal("cosmo")
                .then(Commands.literal("journey").executes(c -> journey(player(c.getSource()))))
                .then(travel)
                .then(Commands.literal("admin").requires(s -> s.hasPermission(2))
                        .then(Commands.literal("spawn").requires(s -> s.hasPermission(2))
                                .then(masters).then(warriors).then(bosses))
                        .then(Commands.literal("campaign").requires(s -> s.hasPermission(2))
                                .then(Commands.literal("skip").executes(c -> skip(player(c.getSource()))))
                                .then(Commands.literal("reset").executes(c -> reset(player(c.getSource())))))));
    }

    private static ServerPlayer player(CommandSourceStack source) throws CommandSyntaxException {
        return source.getPlayerOrException();
    }

    private static int journey(ServerPlayer player) {
        Campaign.announce(player);
        MutableComponent regions = Component.translatable("screen.cosmoawakening.journal_regions");
        for (Region region : Region.values()) {
            if (Campaign.isUnlocked(player, region)) regions.append(" ").append(CampaignText.region(region));
        }
        player.sendSystemMessage(regions.withStyle(ChatFormatting.GRAY));
        return 1;
    }

    private static int travel(ServerPlayer player, Region region) {
        return Travel.travelTo(player, region) ? 1 : 0;
    }

    private static int home(ServerPlayer player) {
        Travel.goBack(player);
        return 1;
    }

    private static int spawnMaster(ServerPlayer player, MasterType type) {
        MasterEntity master = ModEntities.MASTER.get().create(player.serverLevel());
        if (master == null) return 0;
        master.setMaster(type);
        master.moveTo(player.getX() + 2.0, player.getY(), player.getZ(), player.getYRot() + 180.0F, 0.0F);
        player.serverLevel().addFreshEntity(master);
        return 1;
    }

    private static int spawnWarrior(ServerPlayer player, WarriorType type) {
        ServerLevel level = player.serverLevel();
        CosmoWarriorEntity warrior = ModEntities.WARRIOR.get().create(level);
        if (warrior == null) return 0;
        warrior.moveTo(player.getX() + 3.0, player.getY(), player.getZ(), 0.0F, 0.0F);
        warrior.finalizeSpawn(level, level.getCurrentDifficultyAt(warrior.blockPosition()), MobSpawnType.COMMAND, null, null);
        warrior.setWarrior(type);
        level.addFreshEntity(warrior);
        return 1;
    }

    private static int spawnBoss(ServerPlayer player, BossType type) {
        // O chefe aparece alguns blocos à frente e usa este ponto como centro da arena.
        return ChallengeSealBlock.summon(player.serverLevel(), player.blockPosition().south(9), type) != null ? 1 : 0;
    }

    private static int skip(ServerPlayer player) {
        return Campaign.skip(player) ? 1 : 0;
    }

    private static int reset(ServerPlayer player) {
        Campaign.reset(player);
        return 1;
    }
}
