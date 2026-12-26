package com.cosmoawakening.campaign;

import com.cosmoawakening.content.ObjectiveType;
import com.cosmoawakening.entity.CosmoWarriorEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Acontecimentos do mundo que alimentam a campanha. */
public class CampaignEvents {
    @SubscribeEvent
    public void onWarriorDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof CosmoWarriorEntity warrior
                && event.getSource().getEntity() instanceof ServerPlayer player) {
            Progress.record(player, ObjectiveType.KILL_WARRIOR, warrior.warrior().id);
        }
    }

    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) Campaign.welcome(player);
    }
}
