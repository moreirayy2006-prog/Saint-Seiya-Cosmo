package com.cosmoawakening.command;

import com.cosmoawakening.ability.CosmoAbilities;
import com.cosmoawakening.ability.Technique;
import com.cosmoawakening.content.Stat;
import com.cosmoawakening.item.ClothArmorMaterial;
import com.cosmoawakening.registry.ModItems;
import com.cosmoawakening.system.CosmoData;
import com.cosmoawakening.system.CosmoMeditation;
import com.cosmoawakening.system.CosmoRules;
import com.cosmoawakening.system.CosmoNpcSystem;
import com.cosmoawakening.system.CosmoProgression;
import com.cosmoawakening.system.CosmoRegionBuilder;
import com.cosmoawakening.system.CosmoSenses;
import com.cosmoawakening.system.CosmoTraining;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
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
                .then(Commands.literal("burn").executes(c -> CosmoSenses.burn(requirePlayer(c.getSource())) ? 1 : 0))
                .then(Commands.literal("saga").executes(c -> sagaStatus(requirePlayer(c.getSource())))
                        .then(Commands.literal("start").then(Commands.argument("name", StringArgumentType.word())
                                .suggests((c,b) -> { b.suggest("sanctuary"); b.suggest("asgard"); b.suggest("poseidon"); b.suggest("hades"); return b.buildFuture(); })
                                .executes(c -> sagaStart(requirePlayer(c.getSource()), StringArgumentType.getString(c,"name")))))
                        .then(Commands.literal("advance").executes(c -> sagaAdvance(requirePlayer(c.getSource()))))
                        .then(Commands.literal("enter").requires(s -> s.hasPermission(2)).executes(c -> enterSagaRegion(requirePlayer(c.getSource())))))
                .then(Commands.literal("armory").executes(c -> armory(requirePlayer(c.getSource()))))
                .then(Commands.literal("region").requires(s -> s.hasPermission(2)).then(Commands.literal("build").then(Commands.argument("name", StringArgumentType.word())
                        .suggests((c,b) -> { b.suggest("sanctuary"); b.suggest("asgard"); b.suggest("poseidon"); b.suggest("hades"); return b.buildFuture(); })
                        .executes(c -> buildRegion(requirePlayer(c.getSource()), StringArgumentType.getString(c,"name"))))))
                .then(Commands.literal("train").then(Commands.argument("attribute", StringArgumentType.word())
                        .suggests((c, b) -> { b.suggest("strength"); b.suggest("resistance"); b.suggest("speed"); b.suggest("control"); b.suggest("spirit"); return b.buildFuture(); })
                        .executes(c -> train(requirePlayer(c.getSource()), StringArgumentType.getString(c, "attribute")))))
                .then(Commands.literal("quest").executes(c -> quest(requirePlayer(c.getSource())))
                        .then(Commands.literal("claim").executes(c -> claimQuest(requirePlayer(c.getSource())))))
                .then(skillCommands())
                .then(castCommands())
                .then(Commands.literal("admin").requires(s -> s.hasPermission(2))
                        .then(Commands.literal("awaken").then(Commands.argument("level", IntegerArgumentType.integer(0, CosmoRules.MAX_AWAKENING))
                                .executes(c -> adminAwaken(requirePlayer(c.getSource()), IntegerArgumentType.getInteger(c, "level")))))
                        .then(setCommand())
                        .then(Commands.literal("xp").then(Commands.argument("amount", IntegerArgumentType.integer(1, 100000))
                                .executes(c -> adminXp(requirePlayer(c.getSource()), IntegerArgumentType.getInteger(c, "amount")))))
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

    private static LiteralArgumentBuilder<CommandSourceStack> skillCommands() {
        LiteralArgumentBuilder<CommandSourceStack> unlock = Commands.literal("unlock");
        for (Technique t : Technique.values()) {
            unlock.then(Commands.literal(t.id).executes(c -> unlock(requirePlayer(c.getSource()), t.id)));
        }
        return Commands.literal("skill").executes(c -> skills(requirePlayer(c.getSource()))).then(unlock);
    }

    private static LiteralArgumentBuilder<CommandSourceStack> setCommand() {
        LiteralArgumentBuilder<CommandSourceStack> set = Commands.literal("set");
        for (String id : ModItems.ARMOR_SETS.keySet()) {
            set.then(Commands.literal(id).executes(c -> ModItems.grantArmorSet(requirePlayer(c.getSource()), id) ? 1 : 0));
        }
        return set;
    }

    private static LiteralArgumentBuilder<CommandSourceStack> castCommands() {
        LiteralArgumentBuilder<CommandSourceStack> cast = Commands.literal("cast");
        for (Technique t : Technique.values()) {
            cast.then(Commands.literal(t.id).executes(c -> cast(requirePlayer(c.getSource()), t.id)));
        }
        return cast;
    }

    private static ServerPlayer requirePlayer(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        return source.getPlayerOrException();
    }

    private static int help(CommandSourceStack source) {
        source.sendSuccess(() -> Component.literal("Saint Seiya: Cosmo Awakening — Comandos\n/cosmo status\n/cosmo meditate\n/cosmo burn\n/cosmo train <strength|resistance|speed|control|spirit>\n/cosmo quest\n/cosmo quest claim\n/cosmo skill\n/cosmo skill unlock <técnica>\n/cosmo cast <técnica>\n/cosmo saga [start <sanctuary|asgard|poseidon|hades>|advance]\n/cosmo armory\n/cosmo journey\nTeclas: M meditar, R técnica, V próxima, G esquivar, H defender, K ficha, J diário, B queimar o Cosmo.\nSomente operador:\n/cosmo saga enter\n/cosmo region build <sanctuary|asgard|poseidon|hades>\n/cosmo admin set <conjunto>\n/cosmo admin tp <quantidade>\n/cosmo admin xp <quantidade>\n/cosmo admin awaken <0-8>\n/cosmo admin master <dohko|mu|marin|shaka>\n/cosmo admin boss <sanctuary|asgard|poseidon|hades>\n/cosmo travel <santuario|asgard|submarino|submundo|eliseos|home>\n/cosmo admin spawn <master|warrior|boss> <nome>\n/cosmo admin campaign <skip|reset>")
                .withStyle(ChatFormatting.AQUA), false);
        return 1;
    }

    private static int status(ServerPlayer p) {
        message(p, "COSMO AWAKENING — STATUS", ChatFormatting.GOLD);
        message(p, "Cosmo: " + CosmoData.getCosmo(p) + "/" + CosmoData.getMaxCosmo(p) + " | Despertar: " + CosmoData.getAwakening(p), ChatFormatting.AQUA);
        int level = CosmoData.getLevel(p);
        p.sendSystemMessage((level < CosmoRules.MAX_LEVEL
                ? Component.translatable("msg.cosmoawakening.status_level", level,
                        CosmoProgression.xpIntoLevel(p), CosmoProgression.xpOfLevel(p))
                : Component.translatable("msg.cosmoawakening.status_level_max", level)).withStyle(ChatFormatting.GOLD));
        if (CosmoData.getAwakening(p) >= CosmoRules.ARAYASHIKI) {
            p.sendSystemMessage(Component.translatable(CosmoSenses.rebirthReady(p)
                    ? "msg.cosmoawakening.status_rebirth_ready" : "msg.cosmoawakening.status_rebirth_used")
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
        }
        message(p, "Training Points: " + CosmoData.getTrainingPoints(p) + " | Meditando: " + (CosmoData.isMeditating(p) ? "sim" : "não"), ChatFormatting.LIGHT_PURPLE);
        message(p, "Força " + CosmoData.get(p, CosmoData.STRENGTH) + " · Resistência " + CosmoData.get(p, CosmoData.RESISTANCE)
                + " · Velocidade " + CosmoData.get(p, CosmoData.SPEED), ChatFormatting.WHITE);
        message(p, "Controle " + CosmoData.get(p, CosmoData.COSMO_CONTROL) + " · Espírito " + CosmoData.get(p, CosmoData.SPIRIT)
                + " · Inimigos derrotados " + CosmoData.get(p, CosmoData.MOB_KILLS), ChatFormatting.WHITE);
        ClothArmorMaterial worn = CosmoData.wornCloth(p);
        message(p, "Conjunto completo vestido: " + (worn == null ? "nenhum" : worn.setId()), ChatFormatting.YELLOW);
        message(p, "Meditações até o próximo despertar: " + CosmoRules.meditationsToNext(CosmoData.get(p, CosmoData.TRAINING_TOTAL)), ChatFormatting.GRAY);
        message(p, "Saga: " + p.getPersistentData().getString(CosmoData.SAGA) + " | Etapa: " + CosmoData.get(p, CosmoData.SAGA_STAGE), ChatFormatting.LIGHT_PURPLE);
        return 1;
    }

    private static int meditate(ServerPlayer p) {
        CosmoMeditation.toggle(p);
        return 1;
    }

    private static int train(ServerPlayer p, String attribute) {
        Stat stat = Stat.byId(attribute.toLowerCase(java.util.Locale.ROOT));
        if (stat == null) { message(p, "Atributo inválido. Use /cosmo help.", ChatFormatting.RED); return 0; }
        return CosmoTraining.train(p, stat) ? 1 : 0;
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
        ItemStack token = new ItemStack(ModItems.PEGASUS_CLOTH_TOKEN.get());
        if (!p.getInventory().add(token)) p.drop(token, false);
        message(p, "Missão concluída! +5 TP e Token da Armadura de Pégaso.", ChatFormatting.GOLD);
        return 1;
    }

    private static int skills(ServerPlayer p) {
        message(p, "ÁRVORE DE HABILIDADES", ChatFormatting.GOLD);
        for (Technique t : Technique.values()) {
            message(p, t.label + " (" + t.id + ") — " + t.trainingCost + " TP, despertar " + t.awakening
                    + ", " + t.cosmoCost + " Cosmo, recarga " + t.cooldownTicks / 20 + "s: "
                    + (CosmoAbilities.isUnlocked(p, t) ? "desbloqueada" : "bloqueada"), ChatFormatting.WHITE);
        }
        return 1;
    }

    private static int unlock(ServerPlayer p, String id) {
        return CosmoAbilities.unlock(p, Technique.byId(id)) ? 1 : 0;
    }

    private static int cast(ServerPlayer p, String id) {
        return CosmoAbilities.cast(p, Technique.byId(id)) ? 1 : 0;
    }

    private static int armory(ServerPlayer p) {
        message(p, "ARSENAL DE CLOTHS", ChatFormatting.GOLD);
        message(p, "Bronze: Pégaso, Dragão, Cisne, Andrômeda, Fênix, Unicórnio e Lionet (despertar I-II).", ChatFormatting.WHITE);
        message(p, "Ouro: as 12 casas (despertar V). Asgard e Marinas (VI), Surplice (VII), God Cloth/Atena (VIII).", ChatFormatting.AQUA);
        message(p, "Originais com modelo 3D: Alvorada (II), Geada (III), Maré (V), Eclipse (VI) e Firmamento (VII).", ChatFormatting.LIGHT_PURPLE);
        message(p, "Os conjuntos originais também são recompensas da campanha (/cosmo journey).", ChatFormatting.LIGHT_PURPLE);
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
        // Guarda o progresso de cada saga, para que trocar de saga não repita recompensas.
        String previous = p.getPersistentData().getString(CosmoData.SAGA);
        if (!previous.isEmpty()) CosmoData.set(p, CosmoData.SAGA_STAGE + "_" + previous, CosmoData.get(p, CosmoData.SAGA_STAGE));
        int saved = CosmoData.get(p, CosmoData.SAGA_STAGE + "_" + n);
        p.getPersistentData().putString(CosmoData.SAGA,n);
        CosmoData.set(p,CosmoData.SAGA_STAGE,saved);
        CosmoData.set(p,CosmoData.SAGA_KILL_BASE,CosmoData.get(p,CosmoData.MOB_KILLS));
        message(p,"Saga ativa: "+n+" (capítulos concluídos: "+saved+"/4).",ChatFormatting.GREEN);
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

    private static int adminXp(ServerPlayer p, int amount) {
        CosmoProgression.award(p, amount);
        return 1;
    }

    private static int adminAwaken(ServerPlayer p, int level) {
        CosmoData.setAwakening(p, level);
        message(p, "Admin: despertar " + level + ".", ChatFormatting.GREEN);
        return 1;
    }

    private static void message(ServerPlayer p, String text, ChatFormatting color) {
        p.sendSystemMessage(Component.literal(text).withStyle(color));
    }
}
