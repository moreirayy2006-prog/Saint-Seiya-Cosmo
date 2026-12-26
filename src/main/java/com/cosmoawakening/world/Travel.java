package com.cosmoawakening.world;

import com.cosmoawakening.campaign.Campaign;
import com.cosmoawakening.campaign.CampaignText;
import com.cosmoawakening.campaign.Progress;
import com.cosmoawakening.content.ObjectiveType;
import com.cosmoawakening.content.Region;
import com.cosmoawakening.item.AstrolabeItem;
import com.cosmoawakening.network.CosmoNetwork;
import com.cosmoawakening.network.TravelMenuPacket;
import com.cosmoawakening.system.CosmoCombat;
import com.cosmoawakening.system.CosmoData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

/** Viagens entre o mundo comum e as regiões. O servidor confere o astrolábio e a liberação. */
public final class Travel {
    private static final String RETURN = "saint_seiya_return";

    private Travel() {}

    public static void openMenu(ServerPlayer player) {
        Region here = Regions.of(player.level());
        int mask = player.getAbilities().instabuild ? (1 << Region.values().length) - 1 : Campaign.unlockedRegions(player);
        CosmoNetwork.send(player, new TravelMenuPacket(mask, here == null ? -1 : here.ordinal()));
    }

    /** index -1 volta para o mundo de onde o jogador saiu. */
    public static void choose(ServerPlayer player, int index) {
        boolean creative = player.getAbilities().instabuild;
        if (!creative && !(player.getMainHandItem().getItem() instanceof AstrolabeItem)
                && !(player.getOffhandItem().getItem() instanceof AstrolabeItem)) {
            refuse(player, Component.translatable("msg.cosmoawakening.need_astrolabe"));
            return;
        }
        if (index < 0) {
            goBack(player);
            return;
        }
        if (index >= Region.values().length) return;
        Region region = Region.values()[index];
        if (!creative && !Campaign.isUnlocked(player, region)) {
            refuse(player, Component.translatable("msg.cosmoawakening.region_locked", CampaignText.region(region)));
            return;
        }
        travelTo(player, region);
    }

    public static boolean travelTo(ServerPlayer player, Region region) {
        ServerLevel level = player.server.getLevel(Regions.key(region));
        if (level == null) {
            refuse(player, Component.translatable("msg.cosmoawakening.no_dimension", CampaignText.region(region)));
            return false;
        }
        if (Regions.of(player.level()) == null) saveReturn(player);
        RegionArchitect.ensureBuilt(level, region);
        BlockPos arrival = RegionArchitect.arrival(level, region);
        prepare(player);
        player.teleportTo(level, arrival.getX() + 0.5, arrival.getY(), arrival.getZ() + 0.5, 180.0F, 0.0F);
        player.sendSystemMessage(Component.translatable("msg.cosmoawakening.arrived", CampaignText.region(region))
                .withStyle(ChatFormatting.AQUA));
        Progress.record(player, ObjectiveType.TRAVEL, region.id);
        return true;
    }

    public static void goBack(ServerPlayer player) {
        CompoundTag saved = player.getPersistentData().getCompound(RETURN);
        ServerLevel level = null;
        if (saved.contains("Dimension")) {
            ResourceKey<Level> key = ResourceKey.create(Registries.DIMENSION, new ResourceLocation(saved.getString("Dimension")));
            level = player.server.getLevel(key);
        }
        prepare(player);
        if (level != null) {
            player.teleportTo(level, saved.getDouble("X"), saved.getDouble("Y"), saved.getDouble("Z"),
                    saved.getFloat("Yaw"), saved.getFloat("Pitch"));
        } else {
            ServerLevel overworld = player.server.overworld();
            BlockPos spawn = overworld.getSharedSpawnPos();
            player.teleportTo(overworld, spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5, player.getYRot(), 0.0F);
        }
    }

    private static void saveReturn(ServerPlayer player) {
        CompoundTag tag = new CompoundTag();
        tag.putString("Dimension", player.level().dimension().location().toString());
        tag.putDouble("X", player.getX());
        tag.putDouble("Y", player.getY());
        tag.putDouble("Z", player.getZ());
        tag.putFloat("Yaw", player.getYRot());
        tag.putFloat("Pitch", player.getXRot());
        player.getPersistentData().put(RETURN, tag);
    }

    private static void prepare(ServerPlayer player) {
        player.stopRiding();
        CosmoCombat.guard(player, false);
        if (CosmoData.isMeditating(player)) CosmoData.setMeditating(player, false);
    }

    private static void refuse(ServerPlayer player, Component message) {
        player.displayClientMessage(message.copy().withStyle(ChatFormatting.GRAY), true);
    }
}
