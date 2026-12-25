package com.cosmoawakening.system;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Mestres e encontros de chefe em protótipo jogável usando entidades-base do Minecraft. */
public class CosmoNpcSystem {
    private static final String MASTER_KEY = "cosmoawakening_master";
    private static final String BOSS_KEY = "cosmoawakening_boss";

    public static boolean isMaster(LivingEntity entity) {
        return entity.getPersistentData().contains(MASTER_KEY);
    }

    public static boolean spawnMaster(ServerPlayer player, String id) {
        String name;
        String attribute;
        String greeting;
        switch (id) {
            case "dohko" -> { name="Mestre Dohko"; attribute=CosmoData.STRENGTH; greeting="A força nasce da disciplina. Treine seu corpo e seu espírito."; }
            case "mu" -> { name="Mestre Mu"; attribute=CosmoData.COSMO_CONTROL; greeting="O Cosmo precisa ser moldado com precisão. Controle é tudo."; }
            case "marin" -> { name="Mestra Marin"; attribute=CosmoData.SPEED; greeting="Observe, mova-se e ataque antes que o inimigo reaja."; }
            case "shaka" -> { name="Mestre Shaka"; attribute=CosmoData.SPIRIT; greeting="Silencie a mente. O sétimo sentido começa no interior."; }
            default -> { return false; }
        }
        Villager villager=EntityType.VILLAGER.create(player.serverLevel());
        if(villager==null)return false;
        villager.moveTo(player.getX()+2.0,player.getY(),player.getZ(),player.getYRot(),0);
        villager.setCustomName(Component.literal(name).withStyle(ChatFormatting.GOLD,ChatFormatting.BOLD));
        villager.setCustomNameVisible(true);
        villager.setPersistenceRequired();
        villager.getPersistentData().putString(MASTER_KEY,id);
        villager.getPersistentData().putString("cosmo_master_attribute",attribute);
        villager.getPersistentData().putString("cosmo_master_greeting",greeting);
        player.serverLevel().addFreshEntity(villager);
        player.sendSystemMessage(Component.literal(name+" chegou. Converse com ele para receber orientação e treinamento.").withStyle(ChatFormatting.GREEN));
        return true;
    }

    public static boolean spawnBoss(ServerPlayer player,String saga) {
        EntityType<? extends Mob> type;
        String name;
        switch(saga) {
            case "sanctuary" -> { type=EntityType.WITHER_SKELETON; name="Cavaleiro Negro — Guardião do Santuário"; }
            case "asgard" -> { type=EntityType.RAVAGER; name="Guerreiro Deus — Fúria de Asgard"; }
            case "poseidon" -> { type=EntityType.ELDER_GUARDIAN; name="General Marina — Guardião dos Pilares"; }
            case "hades" -> { type=EntityType.EVOKER; name="Espectro de Hades — Arauto do Submundo"; }
            default -> { return false; }
        }
        Mob boss=type.create(player.serverLevel());
        if(boss==null)return false;
        boss.moveTo(player.getX()+4.0,player.getY(),player.getZ(),player.getYRot(),0);
        boss.setCustomName(Component.literal(name).withStyle(ChatFormatting.DARK_RED,ChatFormatting.BOLD));
        boss.setCustomNameVisible(true);
        boss.setPersistenceRequired();
        boss.getPersistentData().putString(BOSS_KEY,saga);
        if(boss.getAttribute(Attributes.MAX_HEALTH)!=null) boss.getAttribute(Attributes.MAX_HEALTH).setBaseValue(boss.getMaxHealth()*3.0);
        if(boss.getAttribute(Attributes.ATTACK_DAMAGE)!=null) boss.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(Math.max(10.0,boss.getAttributeValue(Attributes.ATTACK_DAMAGE)*1.8));
        boss.setHealth(boss.getMaxHealth());
        player.serverLevel().addFreshEntity(boss);
        player.sendSystemMessage(Component.literal("Um chefe de "+saga+" surgiu! Prepare-se para o combate.").withStyle(ChatFormatting.DARK_RED,ChatFormatting.BOLD));
        return true;
    }

    @SubscribeEvent
    public void onMasterInteract(PlayerInteractEvent.EntityInteract event) {
        if(event.getLevel().isClientSide || !(event.getEntity() instanceof ServerPlayer player) || !(event.getTarget() instanceof Villager villager))return;
        String id=villager.getPersistentData().getString(MASTER_KEY);
        if(id.isEmpty())return;
        event.setCanceled(true);
        long now=player.level().getGameTime();
        long last=player.getPersistentData().getLong("cosmo_master_last_talk");
        if(now-last<20)return;
        player.getPersistentData().putLong("cosmo_master_last_talk",now);
        String greeting=villager.getPersistentData().getString("cosmo_master_greeting");
        String attribute=villager.getPersistentData().getString("cosmo_master_attribute");
        player.sendSystemMessage(Component.literal(villager.getName().getString()+": "+greeting).withStyle(ChatFormatting.GOLD));
        int current=CosmoData.get(player,attribute);
        if(current>=20){ player.sendSystemMessage(Component.literal("Você já dominou este fundamento. Continue sua jornada.").withStyle(ChatFormatting.GRAY)); return; }
        if(CosmoData.getTrainingPoints(player)<2){ player.sendSystemMessage(Component.literal("Medite e reúna 2 Training Points para treinar comigo.").withStyle(ChatFormatting.RED)); return; }
        CosmoData.addTrainingPoints(player,-2);
        CosmoData.set(player,attribute,current+1);
        String label=switch(id){case "dohko"->"Força";case "mu"->"Controle de Cosmo";case "marin"->"Velocidade";default->"Espírito";};
        player.sendSystemMessage(Component.literal("Treinamento concluído: "+label+" +1. Custo: 2 TP.").withStyle(ChatFormatting.GREEN));
    }

    @SubscribeEvent
    public void onBossDeath(LivingDeathEvent event) {
        if(!(event.getSource().getEntity() instanceof ServerPlayer player))return;
        LivingEntity dead=event.getEntity();
        String saga=dead.getPersistentData().getString(BOSS_KEY);
        if(saga.isEmpty())return;
        CosmoData.addTrainingPoints(player,12);
        CosmoData.setCosmo(player,CosmoData.getCosmo(player)+30);
        player.sendSystemMessage(Component.literal("CHEFE DERROTADO! +12 TP e +30 Cosmo.").withStyle(ChatFormatting.GOLD,ChatFormatting.BOLD));
    }
}
