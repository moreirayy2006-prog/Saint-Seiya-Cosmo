package com.cosmoawakening.system;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class CosmoEvents {
    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) return;
        if (!(event.player instanceof ServerPlayer player) || !player.isAlive()) return;

        if (player.tickCount % 20 == 0) {
            applyAttributes(player);
            String cloth = CosmoData.hasAnyFullCloth(player) ? "Cloth ativa" : "Sem conjunto completo";
            player.displayClientMessage(Component.literal("✦ COSMO " + CosmoData.getCosmo(player) + "/" + CosmoData.MAX_COSMO
                    + "  |  Despertar " + CosmoData.getAwakening(player) + "  |  TP " + CosmoData.getTrainingPoints(player)
                    + "  |  " + cloth).withStyle(ChatFormatting.AQUA), true);
        }
        if (player.tickCount % 80 == 0) {
            CosmoData.setCosmo(player, CosmoData.getCosmo(player) + 1);
        }

        if (CosmoData.isMeditating(player)) {
            if (player.getDeltaMovement().horizontalDistanceSqr() > 0.0001 || player.hurtTime > 0) {
                CosmoData.setMeditating(player, false);
                CosmoData.set(player, CosmoData.MEDITATION_TICKS, 0);
                player.sendSystemMessage(Component.literal("Sua meditação foi interrompida.").withStyle(ChatFormatting.RED));
                return;
            }
            int ticks = CosmoData.get(player, CosmoData.MEDITATION_TICKS) + 1;
            CosmoData.set(player, CosmoData.MEDITATION_TICKS, ticks);
            // One meditation cycle every 60 seconds. Movement or damage cancels it.
            if (ticks >= 1200) {
                CosmoData.set(player, CosmoData.MEDITATION_TICKS, 0);
                CosmoData.addTrainingPoints(player, 1);
                CosmoData.set(player, CosmoData.TRAINING_TOTAL, CosmoData.get(player, CosmoData.TRAINING_TOTAL) + 1);
                CosmoData.setCosmo(player, CosmoData.getCosmo(player) + 10);
                int total = CosmoData.get(player, CosmoData.TRAINING_TOTAL);
                int newAwakening = total >= 24 ? 7 : total >= 16 ? 6 : total >= 10 ? 5 : total >= 6 ? 4 : total >= 4 ? 3 : total >= 3 ? 2 : total >= 1 ? 1 : 0;
                if (newAwakening > CosmoData.getAwakening(player)) {
                    CosmoData.setAwakening(player, newAwakening);
                    player.sendSystemMessage(Component.literal("Seu Cosmo evoluiu! Sentido despertado: " + newAwakening)
                            .withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD));
                }
                player.sendSystemMessage(Component.literal("Meditação concluída: +1 Training Point, +10 Cosmo.")
                        .withStyle(ChatFormatting.AQUA));
            }
        }
    }

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        if (event.getSource().getEntity() instanceof ServerPlayer player && event.getEntity() instanceof LivingEntity dead) {
            if (dead != player && dead.getType().getCategory() == MobCategory.MONSTER) {
                CosmoData.set(player, CosmoData.MOB_KILLS, CosmoData.get(player, CosmoData.MOB_KILLS) + 1);
            }
        }
    }

    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            CosmoData.setMeditating(player, false);
            CosmoData.set(player, CosmoData.MEDITATION_TICKS, 0);
            applyAttributes(player);
        }
    }

    private void applyAttributes(ServerPlayer player) {
        int strength = Math.min(20, CosmoData.get(player, CosmoData.STRENGTH));
        int resistance = Math.min(20, CosmoData.get(player, CosmoData.RESISTANCE));
        int speed = Math.min(20, CosmoData.get(player, CosmoData.SPEED));
        int clothTier = CosmoData.hasAnyFullCloth(player) ? Math.min(8, player.getPersistentData().getInt(CosmoData.CLOTH_TIER)) : 0;
        player.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(1.0D + strength + clothTier * 0.75D);
        player.getAttribute(Attributes.MAX_HEALTH).setBaseValue(20.0D + resistance * 2.0D + clothTier * 2.0D);
        player.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.1D + speed * 0.002D + clothTier * 0.001D);
        if (player.getHealth() > player.getMaxHealth()) player.setHealth(player.getMaxHealth());
    }

    @SubscribeEvent
    public void onClone(PlayerEvent.Clone event) {
        if (event.getOriginal() instanceof ServerPlayer original && event.getEntity() instanceof ServerPlayer clone) {
            CosmoData.copyOnDeath(original.getPersistentData(), clone.getPersistentData());
        }
    }
}
