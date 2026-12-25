package com.cosmoawakening.command;

import com.cosmoawakening.ability.CosmoAbilities;
import com.cosmoawakening.registry.ModItems;
import com.cosmoawakening.system.CosmoData;
import com.cosmoawakening.system.CosmoNpcSystem;
import com.cosmoawakening.system.CosmoRegionBuilder;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class CosmoCommands {
    @SubscribeEvent
    public void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> d = event.getDispatcher();
        d.register(Commands.literal("cosmo")
                .then(Commands.literal("help").executes(c -> help(c.getSource())))
                .then(Commands.literal("status").executes(c -> status(requirePlayer(c.getSource()))))
                .then(Commands.literal("meditate").executes(c -> meditate(requirePlayer(c.getSource()))))
                .then(Commands.literal("saga").executes(c -> sagaStatus(requirePlayer(c.getSource())))
                        .then(Commands.literal("start").then(Commands.argument("name", StringArgumentType.word())
                                .suggests((c,b) -> { b.suggest("sanctuary"); b.suggest("asgard"); b.suggest("poseidon"); b.suggest("hades"); return b.buildFuture(); })
                                .executes(c -> sagaStart(requirePlayer(c.getSource()), StringArgumentType.getString(c,"name")))))
                        .then(Commands.literal("advance").executes(c -> sagaAdvance(requirePlayer(c.getSource()))))
                        .then(Commands.literal("enter").executes(c -> enterSagaRegion(requirePlayer(c.getSource())))))
                .then(Commands.literal("armory").executes(c -> armory(requirePlayer(c.getSource()))))
                .then(Commands.literal("region").then(Commands.literal("build").then(Commands.argument("name", StringArgumentType.word())
                        .suggests((c,b) -> { b.suggest("sanctuary"); b.suggest("asgard"); b.suggest("poseidon"); b.suggest("hades"); return b.buildFuture(); })
                        .executes(c -> buildRegion(requirePlayer(c.getSource()), StringArgumentType.getString(c,"name"))))))
                .then(Commands.literal("train").then(Commands.argument("attribute", StringArgumentType.word())
                        .suggests((c, b) -> { b.suggest("strength"); b.suggest("resistance"); b.suggest("speed"); b.suggest("control"); b.suggest("spirit"); return b.buildFuture(); })
                        .executes(c -> train(requirePlayer(c.getSource()), StringArgumentType.getString(c, "attribute")))))
                .then(Commands.literal("quest").executes(c -> quest(requirePlayer(c.getSource())))
                        .then(Commands.literal("claim").executes(c -> claimQuest(requirePlayer(c.getSource())))))
                .then(Commands.literal("skill")
                        .executes(c -> skills(requirePlayer(c.getSource())))
                        .then(Commands.literal("unlock")
                                .then(Commands.literal("meteor").executes(c -> unlockMeteor(requirePlayer(c.getSource()))))
                                .then(Commands.literal("dragon").executes(c -> unlockTechnique(requirePlayer(c.getSource()), "dragon")))
                                .then(Commands.literal("nebula").executes(c -> unlockTechnique(requirePlayer(c.getSource()), "nebula")))
                                .then(Commands.literal("plasma").executes(c -> unlockTechnique(requirePlayer(c.getSource()), "plasma")))) )
                .then(Commands.literal("cast")
                        .then(Commands.literal("meteor").executes(c -> castMeteor(requirePlayer(c.getSource()))))
                        .then(Commands.literal("dragon").executes(c -> castTechnique(requirePlayer(c.getSource()), "dragon")))
                        .then(Commands.literal("nebula").executes(c -> castTechnique(requirePlayer(c.getSource()), "nebula")))
                        .then(Commands.literal("plasma").executes(c -> castTechnique(requirePlayer(c.getSource()), "plasma"))))
                .then(Commands.literal("admin").requires(s -> s.hasPermission(2))
                        .then(Commands.literal("tp").then(Commands.argument("amount", IntegerArgumentType.integer(1, 1000))
                                .executes(c -> adminTp(requirePlayer(c.getSource()), IntegerArgumentType.getInteger(c, "amount")))))
                        .then(Commands.literal("master").then(Commands.argument("name", StringArgumentType.word())
                                .suggests((c,b) -> { b.suggest("dohko"); b.suggest("mu"); b.suggest("marin"); b.suggest("shaka"); return b.buildFuture(); })
                                .executes(c -> spawnMaster(requirePlayer(c.getSource()), StringArgumentType.getString(c,"name")))))
                        .then(Commands.literal("boss").then(Commands.argument("saga", StringArgumentType.word())
                                .suggests((c,b) -> { b.suggest("sanctuary"); b.suggest("asgard"); b.suggest("poseidon"); b.suggest("hades"); return b.buildFuture(); })
                                .executes(c -> spawnBoss(requirePlayer(c.getSource()), StringArgumentType.getString(c,"saga"))))))
        );
    }

    private static ServerPlayer requirePlayer(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        return source.getPlayerOrException();
    }

    private static int help(CommandSourceStack source) {
        source.sendSuccess(() -> Component.literal("Saint Seiya: Cosmo Awakening — Comandos\n/cosmo status\n/cosmo meditate\n/cosmo train <strength|resistance|speed|control|spirit>\n/cosmo quest\n/cosmo quest claim\n/cosmo skill\n/cosmo skill unlock <meteor|dragon|nebula|plasma>\n/cosmo cast <meteor|dragon|nebula|plasma>\n/cosmo saga [start <sanctuary|asgard|poseidon|hades>|advance|enter]\n/cosmo armory\n/cosmo region build <sanctuary|asgard|poseidon|hades>\n/cosmo admin master <dohko|mu|marin|shaka>\n/cosmo admin boss <sanctuary|asgard|poseidon|hades>")
                .withStyle(ChatFormatting.AQUA), false);
        return 1;
    }

    private static int status(ServerPlayer p) {
        message(p, "COSMO AWAKENING — STATUS", ChatFormatting.GOLD);
        message(p, "Cosmo: " + CosmoData.getCosmo(p) + "/" + CosmoData.MAX_COSMO + " | Despertar: " + CosmoData.getAwakening(p), ChatFormatting.AQUA);
        message(p, "Training Points: " + CosmoData.getTrainingPoints(p) + " | Meditando: " + (CosmoData.isMeditating(p) ? "sim" : "não"), ChatFormatting.LIGHT_PURPLE);
        message(p, "Força " + CosmoData.get(p, CosmoData.STRENGTH) + " · Resistência " + CosmoData.get(p, CosmoData.RESISTANCE)
                + " · Velocidade " + CosmoData.get(p, CosmoData.SPEED), ChatFormatting.WHITE);
        message(p, "Controle " + CosmoData.get(p, CosmoData.COSMO_CONTROL) + " · Espírito " + CosmoData.get(p, CosmoData.SPIRIT)
                + " · Inimigos derrotados " + CosmoData.get(p, CosmoData.MOB_KILLS), ChatFormatting.WHITE);
        message(p, "Cloth registrada: " + (p.getPersistentData().contains(CosmoData.EQUIPPED_CLOTH) ? p.getPersistentData().getString(CosmoData.EQUIPPED_CLOTH) : "nenhuma") + " | conjunto completo equipado: " + (CosmoData.hasAnyFullCloth(p)?"sim":"não"), ChatFormatting.YELLOW);
        message(p, "Saga: " + p.getPersistentData().getString(CosmoData.SAGA) + " | Etapa: " + CosmoData.get(p, CosmoData.SAGA_STAGE), ChatFormatting.LIGHT_PURPLE);
        return 1;
    }

    private static int meditate(ServerPlayer p) {
        boolean next = !CosmoData.isMeditating(p);
        CosmoData.setMeditating(p, next);
        if (next) {
            p.getPersistentData().putInt(CosmoData.MEDITATION_TICKS, 0);
            message(p, "Você iniciou a meditação. Fique parado por 60 segundos e evite sofrer dano.", ChatFormatting.LIGHT_PURPLE);
        } else message(p, "Meditação encerrada.", ChatFormatting.GRAY);
        return 1;
    }

    private static int train(ServerPlayer p, String attribute) {
        String key;
        String label;
        switch (attribute.toLowerCase()) {
            case "strength" -> { key = CosmoData.STRENGTH; label = "Força"; }
            case "resistance" -> { key = CosmoData.RESISTANCE; label = "Resistência"; }
            case "speed" -> { key = CosmoData.SPEED; label = "Velocidade"; }
            case "control" -> { key = CosmoData.COSMO_CONTROL; label = "Controle de Cosmo"; }
            case "spirit" -> { key = CosmoData.SPIRIT; label = "Espírito"; }
            default -> { message(p, "Atributo inválido. Use /cosmo help.", ChatFormatting.RED); return 0; }
        }
        if (CosmoData.get(p, key) >= 20) { message(p, "Este atributo já atingiu o limite inicial de 20 pontos.", ChatFormatting.RED); return 0; }
        if (CosmoData.getTrainingPoints(p) < 1) {
            message(p, "Você precisa de 1 Training Point. Medite ou conclua missões.", ChatFormatting.RED); return 0;
        }
        CosmoData.set(p, CosmoData.TRAINING_POINTS, CosmoData.getTrainingPoints(p) - 1);
        CosmoData.set(p, key, CosmoData.get(p, key) + 1);
        message(p, label + " aumentada para " + CosmoData.get(p, key) + ".", ChatFormatting.GREEN);
        return 1;
    }

    private static int quest(ServerPlayer p) {
        int kills = CosmoData.get(p, CosmoData.MOB_KILLS);
        int stage = CosmoData.get(p, CosmoData.QUEST_STAGE);
        message(p, "MISSÃO: O início do treinamento", ChatFormatting.GOLD);
        message(p, "Derrote 5 criaturas hostis: " + Math.min(kills, 5) + "/5", ChatFormatting.WHITE);
        message(p, stage >= 1 ? "Recompensa resgatada." : "Use /cosmo quest claim quando concluir.", ChatFormatting.YELLOW);
        return 1;
    }

    private static int claimQuest(ServerPlayer p) {
        if (CosmoData.get(p, CosmoData.QUEST_STAGE) >= 1) { message(p, "Você já resgatou essa missão.", ChatFormatting.GRAY); return 0; }
        if (CosmoData.get(p, CosmoData.MOB_KILLS) < 5) { message(p, "Ainda faltam criaturas. Consulte /cosmo quest.", ChatFormatting.RED); return 0; }
        CosmoData.set(p, CosmoData.QUEST_STAGE, 1);
        CosmoData.addTrainingPoints(p, 5);
        p.getInventory().add(new ItemStack(ModItems.PEGASUS_CLOTH_TOKEN.get()));
        message(p, "Missão concluída! +5 TP e Token da Armadura de Pégaso.", ChatFormatting.GOLD);
        return 1;
    }

    private static int skills(ServerPlayer p) {
        message(p, "ÁRVORE DE HABILIDADES", ChatFormatting.GOLD);
        message(p, "Meteoro de Pégaso — 5 TP; conjunto completo Pégaso; despertar II: " + (CosmoData.isMeteorUnlocked(p)?"desbloqueado":"bloqueado"), ChatFormatting.WHITE);
        message(p, "Cólera do Dragão — 5 TP; conjunto Dragão; despertar II: " + (p.getPersistentData().getBoolean(CosmoData.DRAGON_UNLOCKED)?"desbloqueado":"bloqueado"), ChatFormatting.GREEN);
        message(p, "Corrente Nebulosa — 5 TP; conjunto Andrômeda; despertar II: " + (p.getPersistentData().getBoolean(CosmoData.NEBULA_UNLOCKED)?"desbloqueado":"bloqueado"), ChatFormatting.LIGHT_PURPLE);
        message(p, "Cápsula do Poder — 8 TP; despertar V: " + (p.getPersistentData().getBoolean(CosmoData.THUNDER_UNLOCKED)?"desbloqueado":"bloqueado"), ChatFormatting.YELLOW);
        return 1;
    }

    private static int unlockMeteor(ServerPlayer p) {
        if (CosmoData.isMeteorUnlocked(p)) { message(p, "Meteoro de Pégaso já desbloqueado.", ChatFormatting.GRAY); return 0; }
        if (!CosmoData.getPersistentCloth(p) || CosmoData.getAwakening(p) < 2) { message(p, "Requisitos: Armadura de Pégaso e despertar II.", ChatFormatting.RED); return 0; }
        if (CosmoData.getTrainingPoints(p) < 5) { message(p, "Você precisa de 5 TP.", ChatFormatting.RED); return 0; }
        CosmoData.set(p, CosmoData.TRAINING_POINTS, CosmoData.getTrainingPoints(p) - 5);
        p.getPersistentData().putBoolean(CosmoData.METEOR_UNLOCKED, true);
        message(p, "Meteoro de Pégaso desbloqueado! Use /cosmo cast meteor.", ChatFormatting.GREEN);
        return 1;
    }

    private static int castMeteor(ServerPlayer p) {
        if (!CosmoData.isMeteorUnlocked(p)) { message(p, "Desbloqueie a técnica com /cosmo skill unlock meteor.", ChatFormatting.RED); return 0; }
        if (!CosmoAbilities.pegasusMeteor(p)) { message(p, "Você precisa de 30 pontos de Cosmo.", ChatFormatting.RED); return 0; }
        return 1;
    }
    private static int unlockTechnique(ServerPlayer p, String skill) {
        String key; int cost; int awakening; String cloth="";
        switch(skill) {
            case "dragon" -> { key=CosmoData.DRAGON_UNLOCKED; cost=5; awakening=2; cloth="dragon_cloth"; }
            case "nebula" -> { key=CosmoData.NEBULA_UNLOCKED; cost=5; awakening=2; cloth="andromeda_cloth"; }
            case "plasma" -> { key=CosmoData.THUNDER_UNLOCKED; cost=8; awakening=5; }
            default -> { return 0; }
        }
        if(p.getPersistentData().getBoolean(key)){ message(p,"Técnica já desbloqueada.",ChatFormatting.GRAY); return 0; }
        if(CosmoData.getAwakening(p)<awakening || (!cloth.isEmpty() && !CosmoData.hasFullCloth(p,cloth))){ message(p,"Você não cumpre os requisitos de despertar/conjunto completo.",ChatFormatting.RED); return 0; }
        if(CosmoData.getTrainingPoints(p)<cost){ message(p,"Você precisa de "+cost+" TP.",ChatFormatting.RED); return 0; }
        CosmoData.addTrainingPoints(p,-cost); p.getPersistentData().putBoolean(key,true);
        message(p,"Técnica "+skill+" desbloqueada! Use /cosmo cast "+skill+".",ChatFormatting.GREEN); return 1;
    }
    private static int castTechnique(ServerPlayer p,String skill) {
        boolean unlocked=switch(skill){case "dragon"->p.getPersistentData().getBoolean(CosmoData.DRAGON_UNLOCKED);case "nebula"->p.getPersistentData().getBoolean(CosmoData.NEBULA_UNLOCKED);case "plasma"->p.getPersistentData().getBoolean(CosmoData.THUNDER_UNLOCKED);default->false;};
        if(!unlocked){message(p,"Desbloqueie primeiro em /cosmo skill unlock "+skill+".",ChatFormatting.RED);return 0;}
        boolean ok=switch(skill){case "dragon"->CosmoAbilities.dragonRisingFist(p);case "nebula"->CosmoAbilities.nebulaChain(p);case "plasma"->CosmoAbilities.lightningPlasma(p);default->false;};
        if(!ok){message(p,"Cosmo insuficiente ou conjunto necessário não equipado.",ChatFormatting.RED);return 0;} return 1;
    }

    private static int armory(ServerPlayer p) {
        message(p, "ARSENAL DE CLOTHS", ChatFormatting.GOLD);
        message(p, "Bronze: Pégaso, Dragão, Cisne, Andrômeda, Fênix, Unicórnio e Lionet (despertar I-II).", ChatFormatting.WHITE);
        message(p, "Ouro: as 12 casas (despertar V). Asgard e Marinas (VI), Surplice (VII), God Cloth/Atena (VIII).", ChatFormatting.AQUA);
        message(p, "Clique direito no token para receber Elmo, Peitoral, Grevas e Botas. Equipe as quatro peças para ativar os bônus.", ChatFormatting.GRAY);
        return 1;
    }

    private static int sagaStatus(ServerPlayer p) {
        String saga = p.getPersistentData().getString(CosmoData.SAGA);
        if (saga.isEmpty()) saga = "nenhuma — use /cosmo saga start sanctuary";
        message(p, "CAMPANHA: " + saga.toUpperCase(), ChatFormatting.GOLD);
        message(p, "Etapa: " + CosmoData.get(p, CosmoData.SAGA_STAGE) + "/4 | derrotas desde o início: " + Math.max(0, CosmoData.get(p, CosmoData.MOB_KILLS)-CosmoData.get(p,CosmoData.SAGA_KILL_BASE)) + "/3", ChatFormatting.WHITE);
        message(p, "Derrote 3 monstros hostis e use /cosmo saga advance para avançar cada capítulo.", ChatFormatting.YELLOW);
        return 1;
    }

    private static int sagaStart(ServerPlayer p, String name) {
        String n = name.toLowerCase();
        if (!java.util.List.of("sanctuary","asgard","poseidon","hades").contains(n)) { message(p,"Saga inválida.",ChatFormatting.RED); return 0; }
        p.getPersistentData().putString(CosmoData.SAGA,n);
        CosmoData.set(p,CosmoData.SAGA_STAGE,0);
        CosmoData.set(p,CosmoData.SAGA_KILL_BASE,CosmoData.get(p,CosmoData.MOB_KILLS));
        message(p,"Saga iniciada: "+n+". Derrote 3 inimigos para concluir o primeiro capítulo.",ChatFormatting.GREEN);
        return 1;
    }

    private static int sagaAdvance(ServerPlayer p) {
        String saga=p.getPersistentData().getString(CosmoData.SAGA);
        if(saga.isEmpty()){ message(p,"Inicie uma campanha com /cosmo saga start <sanctuary|asgard|poseidon|hades>.",ChatFormatting.RED); return 0; }
        int stage=CosmoData.get(p,CosmoData.SAGA_STAGE);
        if(stage>=4){ message(p,"Campanha concluída! Escolha outra saga.",ChatFormatting.GOLD); return 0; }
        int kills=CosmoData.get(p,CosmoData.MOB_KILLS)-CosmoData.get(p,CosmoData.SAGA_KILL_BASE);
        if(kills<3){ message(p,"Ainda faltam "+(3-kills)+" inimigos para avançar.",ChatFormatting.RED); return 0; }
        stage++; CosmoData.set(p,CosmoData.SAGA_STAGE,stage); CosmoData.set(p,CosmoData.SAGA_KILL_BASE,CosmoData.get(p,CosmoData.MOB_KILLS));
        CosmoData.addTrainingPoints(p,3); CosmoData.setCosmo(p,CosmoData.getCosmo(p)+25);
        message(p,"Capítulo "+stage+" concluído em "+saga+"! +3 TP e +25 Cosmo.",ChatFormatting.GOLD);
        if(stage==4) message(p,"SAGA CONCLUÍDA! Sua lenda foi escrita.",ChatFormatting.LIGHT_PURPLE);
        return 1;
    }




    private static int enterSagaRegion(ServerPlayer p) {
        String saga = p.getPersistentData().getString(CosmoData.SAGA);
        if (saga.isEmpty()) { message(p, "Inicie uma saga primeiro: /cosmo saga start <sanctuary|asgard|poseidon|hades>.", ChatFormatting.RED); return 0; }
        return buildRegion(p, saga);
    }

    private static int buildRegion(ServerPlayer p, String name) {
        if (!CosmoRegionBuilder.build(p, name.toLowerCase())) { message(p, "Região inválida. Use sanctuary, asgard, poseidon ou hades.", ChatFormatting.RED); return 0; }
        return 1;
    }

    private static int spawnMaster(ServerPlayer p,String name) {
        if(!CosmoNpcSystem.spawnMaster(p,name)){ message(p,"Mestre inválido. Use dohko, mu, marin ou shaka.",ChatFormatting.RED); return 0; }
        return 1;
    }
    private static int spawnBoss(ServerPlayer p,String saga) {
        if(!CosmoNpcSystem.spawnBoss(p,saga)){ message(p,"Saga inválida. Use sanctuary, asgard, poseidon ou hades.",ChatFormatting.RED); return 0; }
        return 1;
    }
    private static int adminTp(ServerPlayer p, int amount) {
        CosmoData.addTrainingPoints(p, amount);
        message(p, "Admin: +" + amount + " TP.", ChatFormatting.GREEN);
        return 1;
    }

    private static void message(ServerPlayer p, String text, ChatFormatting color) {
        p.sendSystemMessage(Component.literal(text).withStyle(color));
    }
}
