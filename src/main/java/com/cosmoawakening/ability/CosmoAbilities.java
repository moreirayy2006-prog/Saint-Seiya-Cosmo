package com.cosmoawakening.ability;

import com.cosmoawakening.system.CosmoData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;

import java.util.List;

public final class CosmoAbilities {
    private CosmoAbilities() {}

    /** Meteoro de Pégaso: habilidade inicial de área ao redor do cavaleiro. */
    public static boolean pegasusMeteor(ServerPlayer player) {
        if (!CosmoData.getPersistentCloth(player) || !CosmoData.hasFullCloth(player, "pegasus_cloth") || CosmoData.getCosmo(player) < 30) return false;
        CosmoData.setCosmo(player, CosmoData.getCosmo(player) - 30);

        AABB area = player.getBoundingBox().inflate(4.5);
        List<LivingEntity> targets = player.level().getEntitiesOfClass(LivingEntity.class, area,
                entity -> entity != player && entity.isAlive());
        for (LivingEntity target : targets) {
            target.hurt(player.damageSources().playerAttack(player), 7.0F);
            target.knockback(0.8, player.getX() - target.getX(), player.getZ() - target.getZ());
        }
        player.sendSystemMessage(Component.literal("METEORO DE PÉGASO!")
                .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        return true;
    }

    public static boolean dragonRisingFist(ServerPlayer player) {
        if (!CosmoData.hasFullCloth(player, "dragon_cloth") || CosmoData.getCosmo(player) < 25) return false;
        CosmoData.setCosmo(player, CosmoData.getCosmo(player)-25);
        AABB area=player.getBoundingBox().inflate(3.0).expandTowards(player.getLookAngle().scale(3.0));
        List<LivingEntity> targets=player.level().getEntitiesOfClass(LivingEntity.class,area,e->e!=player && e.isAlive());
        for(LivingEntity target:targets){ target.hurt(player.damageSources().playerAttack(player),9.0F); target.knockback(1.2,player.getX()-target.getX(),player.getZ()-target.getZ()); }
        player.sendSystemMessage(Component.literal("CÓLERA DO DRAGÃO!").withStyle(ChatFormatting.GREEN,ChatFormatting.BOLD)); return true;
    }
    public static boolean nebulaChain(ServerPlayer player) {
        if (!CosmoData.hasFullCloth(player, "andromeda_cloth") || CosmoData.getCosmo(player)<35) return false;
        CosmoData.setCosmo(player,CosmoData.getCosmo(player)-35);
        AABB area=player.getBoundingBox().inflate(6.0);
        List<LivingEntity> targets=player.level().getEntitiesOfClass(LivingEntity.class,area,e->e!=player && e.isAlive());
        for(LivingEntity target:targets){ target.hurt(player.damageSources().playerAttack(player),6.0F); target.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN,100,1)); }
        player.sendSystemMessage(Component.literal("CORRENTE NEBULOSA!").withStyle(ChatFormatting.LIGHT_PURPLE,ChatFormatting.BOLD)); return true;
    }
    public static boolean lightningPlasma(ServerPlayer player) {
        if (CosmoData.getAwakening(player)<5 || CosmoData.getCosmo(player)<45) return false;
        CosmoData.setCosmo(player,CosmoData.getCosmo(player)-45);
        AABB area=player.getBoundingBox().inflate(7.0);
        List<LivingEntity> targets=player.level().getEntitiesOfClass(LivingEntity.class,area,e->e!=player && e.isAlive());
        for(LivingEntity target:targets){ target.hurt(player.damageSources().playerAttack(player),12.0F); target.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN,50,2)); }
        player.sendSystemMessage(Component.literal("CÁPSULA DO PODER!").withStyle(ChatFormatting.YELLOW,ChatFormatting.BOLD)); return true;
    }
}
