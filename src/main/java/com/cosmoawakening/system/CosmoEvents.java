package com.cosmoawakening.system;

import com.cosmoawakening.campaign.Campaign;
import com.cosmoawakening.content.Region;
import com.cosmoawakening.entity.CosmoBossEntity;
import com.cosmoawakening.entity.CosmoWarriorEntity;
import com.cosmoawakening.item.ClothArmorMaterial;
import com.cosmoawakening.network.CosmoNetwork;
import com.cosmoawakening.world.Regions;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.UUID;

public class CosmoEvents {
    private static final UUID DAMAGE_ID = UUID.fromString("6f1c2a54-0c1e-4b8e-9a3e-1d9a7c5b1001");
    private static final UUID HEALTH_ID = UUID.fromString("6f1c2a54-0c1e-4b8e-9a3e-1d9a7c5b1002");
    private static final UUID SPEED_ID = UUID.fromString("6f1c2a54-0c1e-4b8e-9a3e-1d9a7c5b1003");

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player) || !player.isAlive()) return;

        if (player.tickCount % 20 == 0) applyAttributes(player);
        if (player.tickCount % CosmoRules.REGEN_INTERVAL_TICKS == 0) {
            CosmoData.setCosmo(player, CosmoData.getCosmo(player) + regen(player));
        }
        if (CosmoData.isMeditating(player)) tickMeditation(player);
        if (player.tickCount % 5 == 0) CosmoNetwork.sync(player, false);
    }

    /** Regeneração do Controle; o Arayashiki soma um bônus no Mundo dos Mortos. */
    private static int regen(ServerPlayer player) {
        int amount = CosmoRules.regenAmount(CosmoData.get(player, CosmoData.COSMO_CONTROL));
        if (CosmoData.getAwakening(player) >= CosmoRules.ARAYASHIKI && Regions.of(player.level()) == Region.SUBMUNDO) {
            amount += CosmoRules.UNDERWORLD_ARAYASHIKI_REGEN;
        }
        return amount;
    }

    private void tickMeditation(ServerPlayer player) {
        if (CosmoData.movedSinceMeditationStart(player) || player.isPassenger()) {
            interrupt(player);
            return;
        }
        int ticks = CosmoData.get(player, CosmoData.MEDITATION_TICKS) + 1;
        CosmoData.set(player, CosmoData.MEDITATION_TICKS, ticks);
        if (ticks >= CosmoRules.meditationTicks(CosmoData.get(player, CosmoData.SPIRIT))) CosmoMeditation.complete(player);
    }

    private static void interrupt(ServerPlayer player) {
        CosmoData.setMeditating(player, false);
        player.sendSystemMessage(Component.literal("Sua meditação foi interrompida.").withStyle(ChatFormatting.RED));
    }

    @SubscribeEvent
    public void onHurt(LivingHurtEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && CosmoData.isMeditating(player)) interrupt(player);
    }

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        if (event.getSource().getEntity() instanceof ServerPlayer player && event.getEntity() != player
                && event.getEntity().getType().getCategory() == MobCategory.MONSTER) {
            CosmoData.set(player, CosmoData.MOB_KILLS, CosmoData.get(player, CosmoData.MOB_KILLS) + 1);
            // O XP do chefe é de quem participou da luta: Campaign.bossDefeated.
            if (event.getEntity() instanceof CosmoWarriorEntity warrior) {
                CosmoProgression.addXp(player, CosmoRules.warriorXp(warrior.warrior().health));
            } else if (!(event.getEntity() instanceof CosmoBossEntity)) {
                CosmoProgression.addXp(player, CosmoRules.MONSTER_XP);
            }
        }
    }

    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            CosmoData.setMeditating(player, false);
            CosmoMigrations.apply(player);
            Campaign.ensureAstrolabe(player);
            applyAttributes(player);
            CosmoNetwork.sync(player, true);
        }
    }

    @SubscribeEvent
    public void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        CosmoNetwork.forget(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            Campaign.ensureAstrolabe(player);
            applyAttributes(player);
            if (!event.isEndConquered()) player.setHealth(player.getMaxHealth());
            CosmoNetwork.sync(player, true);
        }
    }

    @SubscribeEvent
    public void onChangeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) CosmoNetwork.sync(player, true);
    }

    @SubscribeEvent
    public void onClone(PlayerEvent.Clone event) {
        if (event.getOriginal() instanceof ServerPlayer original && event.getEntity() instanceof ServerPlayer clone) {
            CosmoData.copyOnDeath(original.getPersistentData(), clone.getPersistentData());
            if (!event.isWasDeath()) {
                // Volta do End: reaplica os bônus antes de restaurar a vida, senão ela seria cortada em 20.
                applyAttributes(clone);
                clone.setHealth(original.getHealth());
            }
        }
    }

    /** Atributos treinados, armadura e nível. Também chamado na hora em que o nível sobe. */
    static void applyAttributes(ServerPlayer player) {
        int strength = Math.min(CosmoRules.MAX_ATTRIBUTE, CosmoData.get(player, CosmoData.STRENGTH));
        int resistance = Math.min(CosmoRules.MAX_ATTRIBUTE, CosmoData.get(player, CosmoData.RESISTANCE));
        int speed = Math.min(CosmoRules.MAX_ATTRIBUTE, CosmoData.get(player, CosmoData.SPEED));
        ClothArmorMaterial worn = CosmoData.wornCloth(player);
        int tier = worn == null ? 0 : CosmoRules.effectiveClothTier(worn.tier(), CosmoData.getAwakening(player));
        modifier(player, Attributes.ATTACK_DAMAGE, DAMAGE_ID, strength + tier * 0.75);
        modifier(player, Attributes.MAX_HEALTH, HEALTH_ID,
                resistance * 2.0 + tier * 2.0 + CosmoRules.levelHealth(CosmoData.getLevel(player)));
        modifier(player, Attributes.MOVEMENT_SPEED, SPEED_ID, speed * 0.002 + tier * 0.001);
        if (player.getHealth() > player.getMaxHealth()) player.setHealth(player.getMaxHealth());
    }

    /** Usa modificadores próprios para não sobrescrever valores de outros mods. */
    private static void modifier(ServerPlayer player, Attribute attribute, UUID id, double amount) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) return;
        AttributeModifier current = instance.getModifier(id);
        if (current != null && current.getAmount() == amount) return;
        if (current != null) instance.removeModifier(id);
        if (amount != 0) instance.addPermanentModifier(new AttributeModifier(id, "cosmoawakening", amount, AttributeModifier.Operation.ADDITION));
    }
}
