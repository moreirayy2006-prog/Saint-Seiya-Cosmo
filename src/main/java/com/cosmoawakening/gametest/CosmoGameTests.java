package com.cosmoawakening.gametest;

import com.cosmoawakening.CosmoAwakening;
import com.cosmoawakening.ability.CosmoAbilities;
import com.cosmoawakening.ability.Technique;
import com.cosmoawakening.block.ChallengeSealBlock;
import com.cosmoawakening.campaign.Campaign;
import com.cosmoawakening.campaign.MasterDialogue;
import com.cosmoawakening.campaign.MasterTrials;
import com.cosmoawakening.campaign.Progress;
import com.cosmoawakening.content.ArmorLine;
import com.cosmoawakening.content.BossType;
import com.cosmoawakening.content.DialogueOption;
import com.cosmoawakening.content.MasterType;
import com.cosmoawakening.content.Quest;
import com.cosmoawakening.content.QuestBook;
import com.cosmoawakening.content.Region;
import com.cosmoawakening.content.WarriorType;
import com.cosmoawakening.entity.CosmoBossEntity;
import com.cosmoawakening.entity.CosmoWarriorEntity;
import com.cosmoawakening.entity.MasterEntity;
import com.cosmoawakening.registry.ModBlocks;
import com.cosmoawakening.registry.ModEntities;
import com.cosmoawakening.registry.ModItems;
import com.cosmoawakening.system.CosmoCombat;
import com.cosmoawakening.system.CosmoData;
import com.cosmoawakening.system.CosmoRules;
import com.cosmoawakening.world.RegionArchitect;
import com.cosmoawakening.world.RegionData;
import com.cosmoawakening.world.Regions;
import com.cosmoawakening.world.Travel;
import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Testes dentro do jogo, rodados por um servidor sem tela (tarefa runGameTestServer). Não entram no JAR.
 * A estrutura "vazio" tem 33x33 blocos; a posição relativa y=2 fica logo acima do piso.
 */
@GameTestHolder(CosmoAwakening.MOD_ID)
@PrefixGameTestTemplate(false)
public final class CosmoGameTests {
    private static final String ARENA = "vazio";

    private CosmoGameTests() {}

    // ---------------------------------------------------------------- regiões

    @GameTest(template = ARENA, batch = "regioes", timeoutTicks = 1200)
    public static void regioesSaoCriadasComSeloTemploEMestre(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        for (Region region : Region.values()) built(server, region);
        // As entidades criadas com o templo só aparecem nas buscas alguns ticks depois.
        helper.runAfterDelay(100, () -> {
            for (Region region : Region.values()) checkRegion(built(server, region), region);
            helper.succeed();
        });
    }

    @GameTest(template = ARENA, batch = "surgimento", timeoutTicks = 1200)
    public static void guerreirosPodemSurgirEmTodasAsRegioes(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        for (Region region : Region.values()) {
            ServerLevel level = built(server, region);
            int floor = RegionData.get(level).floorY();
            boolean listed = level.getBiome(new BlockPos(0, floor, 0)).value().getMobSettings()
                    .getMobs(MobCategory.MONSTER).unwrap().stream()
                    .anyMatch(data -> data.type == ModEntities.WARRIOR.get());
            check(listed, "o bioma não lista o guerreiro em " + region.id);
            Survey survey = survey(level, region);
            String details = " em " + region.id + " (semente " + level.getSeed() + ", " + survey + ")";
            check(survey.accepted() > 0, "nenhum lugar para o guerreiro surgir" + details);
            // O relevo do Santuário e de Asgard é sempre firme: em volta da praça tem que ser chão seco.
            if (region == Region.SANTUARIO || region == Region.ASGARD) {
                check(survey.wet() == 0, "água em volta da praça" + details);
                check(survey.ground() >= survey.tried() / 2, "pouco chão em volta da praça" + details);
            }
        }
        helper.succeed();
    }

    // ---------------------------------------------------------------- combate

    @GameTest(template = ARENA, batch = "chefe_varek", timeoutTicks = 900)
    public static void chefeVarek(GameTestHelper helper) { duel(helper, BossType.VAREK); }

    @GameTest(template = ARENA, batch = "chefe_hrolf", timeoutTicks = 900)
    public static void chefeHrolf(GameTestHelper helper) { duel(helper, BossType.HROLF); }

    @GameTest(template = ARENA, batch = "chefe_nerida", timeoutTicks = 900)
    public static void chefeNerida(GameTestHelper helper) { duel(helper, BossType.NERIDA); }

    @GameTest(template = ARENA, batch = "chefe_remador", timeoutTicks = 900)
    public static void chefeRemador(GameTestHelper helper) { duel(helper, BossType.REMADOR); }

    @GameTest(template = ARENA, batch = "chefe_aster", timeoutTicks = 900)
    public static void chefeAster(GameTestHelper helper) { duel(helper, BossType.ASTER); }

    @GameTest(template = ARENA, batch = "recompensa", timeoutTicks = 400)
    public static void recompensaDoChefeVaiSoParaQuemLutou(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer first = joinPlayer(helper, 14, 2, 26);
        ServerPlayer finisher = joinPlayer(helper, 18, 2, 26);
        ServerPlayer watcher = joinPlayer(helper, 16, 2, 28);
        for (ServerPlayer player : List.of(first, finisher, watcher)) {
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100000, 4));
        }
        helper.onEachTick(() -> {
            for (ServerPlayer player : List.of(first, finisher, watcher)) player.setHealth(player.getMaxHealth());
        });
        BlockPos seal = helper.absolutePos(new BlockPos(16, 2, 20));
        // Usa o chefe devolvido: logo no primeiro tick a busca de entidades ainda pode não enxergá-lo.
        CosmoBossEntity boss = ChallengeSealBlock.summon(level, seal, BossType.VAREK);
        check(boss != null, "o chefe não surgiu");
        helper.runAfterDelay(100, () -> {
            int firstBefore = CosmoData.getTrainingPoints(first);
            int finisherBefore = CosmoData.getTrainingPoints(finisher);
            int watcherBefore = CosmoData.getTrainingPoints(watcher);
            boss.invulnerableTime = 0;
            check(boss.hurt(level.damageSources().playerAttack(first), 5.0F), "o primeiro golpe não valeu");
            boss.invulnerableTime = 0;
            boss.hurt(level.damageSources().playerAttack(finisher), 100000.0F);
            check(!boss.isAlive(), "o chefe não morreu");
            int expected = 4 + 2 * BossType.VAREK.ordinal();
            check(first.getInventory().countItem(ModItems.COSMO_SHARD.get()) >= expected, "quem lutou ficou sem fragmentos");
            check(finisher.getInventory().countItem(ModItems.COSMO_SHARD.get()) >= expected, "o golpe final ficou sem fragmentos");
            check(CosmoData.getTrainingPoints(first) == firstBefore + 3, "quem lutou ficou sem os TP");
            check(CosmoData.getTrainingPoints(finisher) == finisherBefore + 3, "o golpe final ficou sem os TP");
            check(watcher.getInventory().countItem(ModItems.COSMO_SHARD.get()) == 0, "quem só olhou ganhou fragmentos");
            check(CosmoData.getTrainingPoints(watcher) == watcherBefore, "quem só olhou ganhou TP");
            leave(helper, first);
            leave(helper, finisher);
            leave(helper, watcher);
            helper.succeed();
        });
    }

    @GameTest(template = ARENA, batch = "guerreiros", timeoutTicks = 600)
    public static void guerreirosAtacamEContamParaACampanha(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = joinPlayer(helper, 16, 2, 28);
        Campaign.skip(player); // passa a primeira missão; a segunda pede cinco Renegados
        check(Campaign.questIndex(player) == 1, "a missão dos Renegados não começou");
        List<CosmoWarriorEntity> warriors = new ArrayList<>();
        for (int i = 0; i < 5; i++) warriors.add(spawnWarrior(helper, WarriorType.RENEGADO, 6 + i * 5, 12));
        for (int i = 1; i < WarriorType.values().length; i++) {
            warriors.add(spawnWarrior(helper, WarriorType.values()[i], 4 + i * 5, 6));
        }
        for (CosmoWarriorEntity warrior : warriors) {
            check(warrior.getMaxHealth() == (float) warrior.warrior().health, "vida de " + warrior.warrior().id);
        }
        boolean[] wounded = {false};
        helper.onEachTick(() -> {
            if (player.getHealth() < player.getMaxHealth()) wounded[0] = true;
            player.setHealth(player.getMaxHealth());
        });
        helper.runAfterDelay(300, () -> {
            check(wounded[0], "nenhum guerreiro acertou o jogador");
            for (CosmoWarriorEntity warrior : warriors) {
                warrior.invulnerableTime = 0;
                warrior.hurt(level.damageSources().playerAttack(player), 1000.0F);
                check(!warrior.isAlive(), "guerreiro não morreu: " + warrior.warrior().id);
            }
            check(Campaign.progress(player)[1] == 5, "os Renegados não contaram para a missão");
            leave(helper, player);
            helper.succeed();
        });
    }

    @GameTest(template = ARENA, batch = "defesa", timeoutTicks = 300)
    public static void defesaEEsquivaSaoAplicadasNoServidor(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = joinPlayer(helper, 16, 2, 10);
        CosmoWarriorEntity foe = dummy(helper, 16, 12);
        // Quem acaba de entrar fica 60 ticks sem sofrer dano.
        helper.runAfterDelay(70, () -> {
            face(player, 0.0F);
            player.setOnGround(true);
            CosmoData.setCosmo(player, 100);
            check(CosmoCombat.dodge(player, 0.0F, 0.0F), "a esquiva foi recusada");
            check(CosmoData.getCosmo(player) == 100 - CosmoRules.DODGE_COST, "a esquiva não gastou Cosmo");
            check(damageTaken(player, foe, level) == 0.0F, "a esquiva não evitou o golpe");
        });
        helper.runAfterDelay(120, () -> {
            face(player, 0.0F);
            CosmoData.setCosmo(player, 100);
            float open = damageTaken(player, foe, level);
            check(open > 0.0F, "o golpe sem defesa não feriu");
            CosmoCombat.guard(player, true);
            float guarded = damageTaken(player, foe, level);
            check(guarded < open * 0.5F, "a defesa não reduziu o golpe: " + guarded + " de " + open);
            check(CosmoData.getCosmo(player) < 100, "a defesa não gastou Cosmo");
            face(player, 180.0F);
            CosmoCombat.guard(player, true);
            check(damageTaken(player, foe, level) > open * 0.9F, "a defesa protegeu as costas");
            leave(helper, player);
            helper.succeed();
        });
    }

    @GameTest(template = ARENA, batch = "tecnicas", timeoutTicks = 1600)
    public static void todasAsTecnicasFuncionam(GameTestHelper helper) {
        ServerPlayer player = joinPlayer(helper, 16, 2, 10);
        CosmoData.setAwakening(player, CosmoRules.MAX_AWAKENING);
        CosmoData.addTrainingPoints(player, 200);
        Technique[] all = Technique.values();
        for (int i = 0; i < all.length; i++) {
            Technique technique = all[i];
            CosmoWarriorEntity[] target = new CosmoWarriorEntity[1];
            helper.runAfterDelay(70 + i * 60, () -> {
                Vec3 at = Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(16, 2, 10)));
                player.teleportTo(helper.getLevel(), at.x, at.y, at.z, 0.0F, 0.0F);
                face(player, 0.0F);
                wear(player, technique.setId);
                player.removeAllEffects();
                target[0] = dummy(helper, 16, 13);
                check(CosmoAbilities.unlock(player, technique), "não desbloqueou " + technique.id);
                CosmoData.setCosmo(player, 100);
                check(CosmoAbilities.cast(player, technique), "não usou " + technique.id);
                check(CosmoData.getCosmo(player) == 100 - technique.cosmoCost, "custo de " + technique.id);
                check(!CosmoAbilities.cast(player, technique), "sem recarga: " + technique.id);
            });
            helper.runAfterDelay(100 + i * 60, () -> {
                if (technique.shape == Technique.Shape.SELF) {
                    check(player.hasEffect(MobEffects.DAMAGE_RESISTANCE), "sem proteção de " + technique.id);
                } else {
                    check(target[0].getHealth() < target[0].getMaxHealth() || !target[0].isAlive(),
                            "não feriu: " + technique.id);
                }
                target[0].discard();
            });
        }
        helper.runAfterDelay(110 + all.length * 60, () -> {
            leave(helper, player);
            helper.succeed();
        });
    }

    // ---------------------------------------------------------------- campanha, mestres, viagem e dados

    @GameTest(template = ARENA, batch = "campanha")
    public static void campanhaInteiraEntregaAsRecompensas(GameTestHelper helper) {
        ServerPlayer player = FakePlayerFactory.get(helper.getLevel(), new GameProfile(UUID.randomUUID(), "campanha"));
        for (int index = 0; index < QuestBook.QUESTS.size(); index++) {
            Quest quest = QuestBook.QUESTS.get(index);
            check(Campaign.questIndex(player) == index, "ordem das missões em " + quest.id());
            for (Quest.Objective o : quest.objectives()) {
                for (int n = 0; n < o.count(); n++) Campaign.record(player, o.type(), o.target());
            }
            check(Campaign.questIndex(player) == index + 1, "missão não concluiu: " + quest.id());
        }
        check(Campaign.finished(player), "a campanha não terminou");
        for (Region region : Region.values()) check(Campaign.isUnlocked(player, region), "região fechada: " + region.id);
        for (BossType boss : BossType.values()) check(Campaign.canChallenge(player, boss), "chefe fechado: " + boss.id);
        check(player.getInventory().countItem(ModItems.ASTROLABE.get()) == 1, "sem Astrolábio");
        // B-01: perder o item não pode bloquear para sempre a viagem após o prólogo.
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            if (player.getInventory().getItem(slot).is(ModItems.ASTROLABE.get()))
                player.getInventory().setItem(slot, ItemStack.EMPTY);
        }
        player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        check(Campaign.ensureAstrolabe(player), "não restaurou o Astrolábio perdido");
        check(player.getInventory().countItem(ModItems.ASTROLABE.get()) == 1, "Astrolábio restaurado não foi entregue");
        check(!Campaign.ensureAstrolabe(player), "criou cópia de Astrolábio já existente");
        // B-02: as duas Cloths exigidas pelas técnicas agora são obtidas na campanha.
        for (String set : new String[]{"dragon_cloth", "andromeda_cloth"}) {
            for (String piece : new String[]{"helmet", "chestplate", "leggings", "boots"}) {
                check(player.getInventory().countItem(item(set + "_" + piece)) == 1,
                        "falta recompensa de progressão " + set + "_" + piece);
            }
        }
        for (ArmorLine line : ArmorLine.values()) {
            for (String piece : new String[]{"helmet", "chestplate", "leggings", "boots"}) {
                check(player.getInventory().countItem(item(line.id + "_" + piece)) == 1, "falta " + line.id + "_" + piece);
            }
        }
        int points = QuestBook.QUESTS.stream().mapToInt(q -> q.reward().trainingPoints()).sum();
        check(CosmoData.getTrainingPoints(player) == points, "TP da campanha");
        check(CosmoData.getAwakening(player) == 7, "despertar ao fim da campanha");
        helper.succeed();
    }

    @GameTest(template = ARENA, batch = "mestres")
    public static void provaDoMestreValeUmaVezPorDia(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "aluno"));
        MasterEntity bento = spawnMaster(helper, MasterType.BENTO, 16, 16);
        MasterEntity yrsa = spawnMaster(helper, MasterType.YRSA, 30, 30);
        Vec3 near = bento.position().add(2.0, 0.0, 0.0);
        player.moveTo(near.x, near.y, near.z, 90.0F, 0.0F);
        int strength = CosmoData.get(player, CosmoData.STRENGTH);
        MasterDialogue.choose(player, bento.getId(), DialogueOption.TRAIN.ordinal());
        MasterDialogue.choose(player, bento.getId(), DialogueOption.ACCEPT.ordinal());
        check(MasterTrials.active(player) == MasterType.BENTO, "prova não começou");
        for (int i = 0; i < MasterType.BENTO.trialGoal; i++) Progress.record(player, MasterType.BENTO.trial);
        check(MasterTrials.active(player) == null, "prova não concluiu");
        check(CosmoData.get(player, CosmoData.STRENGTH) == strength + 1, "a força não aumentou");
        check(CosmoData.getTrainingPoints(player) == 1, "sem Training Point");
        MasterDialogue.choose(player, bento.getId(), DialogueOption.ACCEPT.ordinal());
        check(MasterTrials.active(player) == null, "a prova repetiu no mesmo dia");
        MasterDialogue.choose(player, yrsa.getId(), DialogueOption.ACCEPT.ordinal());
        check(MasterTrials.active(player) == null, "o servidor aceitou uma conversa à distância");
        bento.discard();
        yrsa.discard();
        helper.succeed();
    }

    @GameTest(template = ARENA, batch = "viagem", timeoutTicks = 600)
    public static void viagemExigeAstrolabioELiberacao(GameTestHelper helper) {
        ServerPlayer player = joinPlayer(helper, 16, 2, 16);
        ServerLevel home = helper.getLevel();
        Travel.choose(player, Region.SANTUARIO.ordinal());
        check(player.level() == home, "viajou sem Astrolábio");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.ASTROLABE.get()));
        Travel.choose(player, Region.SANTUARIO.ordinal());
        check(player.level() == home, "viajou para região fechada");
        Campaign.unlock(player, Region.SANTUARIO);
        Vec3 before = player.position();
        Travel.choose(player, Region.SANTUARIO.ordinal());
        check(Regions.of(player.level()) == Region.SANTUARIO, "não chegou ao Santuário");
        Travel.choose(player, -1);
        check(player.level() == home, "não voltou");
        check(player.position().distanceTo(before) < 1.0, "voltou para o lugar errado");
        leave(helper, player);
        helper.succeed();
    }

    @GameTest(template = ARENA, batch = "dados")
    public static void receitasESaquesSaoCarregados(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        for (String id : new String[]{"cosmo_shard", "alvorada_helmet", "alvorada_chestplate", "alvorada_leggings", "alvorada_boots"}) {
            check(server.getRecipeManager().byKey(id(id)).isPresent(), "receita ausente: " + id);
        }
        for (Region region : Region.values()) {
            check(server.getLootData().getLootTable(id("chests/" + region.id)) != LootTable.EMPTY, "saque ausente: " + region.id);
        }
        helper.succeed();
    }

    // ---------------------------------------------------------------- apoio

    private static void check(boolean condition, String message) {
        if (!condition) throw new GameTestAssertException(message);
    }

    private static ResourceLocation id(String path) { return new ResourceLocation(CosmoAwakening.MOD_ID, path); }

    private static Item item(String path) { return ForgeRegistries.ITEMS.getValue(id(path)); }

    /** Dimensão da região, carregada e construída. */
    private static ServerLevel built(MinecraftServer server, Region region) {
        ServerLevel level = server.getLevel(Regions.key(region));
        check(level != null, "dimensão ausente: " + region.id);
        for (int cx = -3; cx <= 2; cx++) {
            for (int cz = -3; cz <= 2; cz++) level.setChunkForced(cx, cz, true);
        }
        RegionArchitect.ensureBuilt(level, region);
        return level;
    }

    private static void checkRegion(ServerLevel level, Region region) {
        int floor = RegionData.get(level).floorY();
        check(level.getBlockState(new BlockPos(0, floor + 1, 0)).is(ModBlocks.CHALLENGE_SEAL.get()), "sem selo: " + region.id);
        BlockPos arrival = RegionArchitect.arrival(level, region);
        check(free(level, arrival) && free(level, arrival.above()) && !free(level, arrival.below()),
                "ponto de chegada obstruído: " + region.id);
        MasterType expected = MasterType.forRegion(region);
        AABB area = new AABB(-24, floor - 4, -24, 24, floor + 12, 24);
        check(level.getEntitiesOfClass(MasterEntity.class, area).stream().anyMatch(m -> m.master() == expected),
                "sem mestre: " + region.id);
        BlockEntity chest = level.getBlockEntity(new BlockPos(3, floor + 2, -19));
        check(chest != null, "sem baú: " + region.id);
        String table = chest.saveWithoutMetadata().getString("LootTable");
        check(table.equals(id("chests/" + region.id).toString()), "saque errado no baú: " + region.id);
        // Nas regiões de céu aberto nada pode cobrir a praça (os Elíseos já ficaram soterrados numa ilha).
        if (region == Region.SUBMARINO || region == Region.SUBMUNDO) return;
        for (int[] spot : new int[][]{{0, 16}, {0, 8}, {18, 0}, {-18, 0}}) {
            for (int y = floor + 9; y < level.getMaxBuildHeight(); y++) {
                check(level.getBlockState(new BlockPos(spot[0], y, spot[1])).isAir(), "céu coberto: " + region.id);
            }
        }
    }

    private static boolean free(ServerLevel level, BlockPos pos) {
        return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
    }

    /** Quantos pontos em volta da praça foram testados, quantos têm água, chão válido e aceitam o guerreiro. */
    private record Survey(int tried, int wet, int ground, int accepted) {}

    /** Testa três anéis em volta da praça com as mesmas regras do surgimento natural. */
    private static Survey survey(ServerLevel level, Region region) {
        EntityType<CosmoWarriorEntity> type = ModEntities.WARRIOR.get();
        int floor = RegionData.get(level).floorY();
        // Nos Elíseos só o anel de jardim (até 40 blocos) tem chão garantido.
        int[] radii = region == Region.ELISEOS ? new int[]{29, 35, 37} : new int[]{58, 70, 90};
        int tried = 0;
        int wet = 0;
        int ground = 0;
        int accepted = 0;
        for (int radius : radii) {
            for (int degrees = 0; degrees < 360; degrees += 15) {
                int x = (int) Math.round(Math.cos(Math.toRadians(degrees)) * radius);
                int z = (int) Math.round(Math.sin(Math.toRadians(degrees)) * radius);
                level.getChunk(x >> 4, z >> 4);
                int y = region == Region.SANTUARIO || region == Region.ASGARD
                        ? level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) : floor + 1;
                BlockPos pos = new BlockPos(x, y, z);
                tried++;
                if (!level.getFluidState(pos).isEmpty() || !level.getFluidState(pos.below()).isEmpty()) wet++;
                if (!NaturalSpawner.isSpawnPositionOk(SpawnPlacements.Type.ON_GROUND, level, pos, type)) continue;
                ground++;
                if (acceptsWarrior(level, pos, type)) accepted++;
            }
        }
        return new Survey(tried, wet, ground, accepted);
    }

    private static boolean acceptsWarrior(ServerLevel level, BlockPos pos, EntityType<CosmoWarriorEntity> type) {
        // A regra natural sorteia 1 em 3: várias tentativas tiram o acaso do teste.
        for (int attempt = 0; attempt < 40; attempt++) {
            if (!SpawnPlacements.checkSpawnRules(type, level, MobSpawnType.NATURAL, pos, level.getRandom())) continue;
            CosmoWarriorEntity warrior = type.create(level);
            if (warrior == null) return false;
            warrior.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
            return warrior.checkSpawnRules(level, MobSpawnType.NATURAL) && warrior.checkSpawnObstruction(level);
        }
        return false;
    }

    /** Luta curta com o chefe passando pelas três fases e a entrega da recompensa. */
    private static void duel(GameTestHelper helper, BossType type) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = joinPlayer(helper, 16, 2, 26);
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100000, 3));
        BlockPos seal = helper.absolutePos(new BlockPos(16, 2, 20));
        CosmoBossEntity boss = ChallengeSealBlock.summon(level, seal, type);
        check(boss != null, "o chefe não surgiu");
        check(boss.boss() == type, "chefe errado");
        check(boss.getMaxHealth() == (float) type.health, "vida do chefe " + type.id);
        helper.onEachTick(() -> player.setHealth(player.getMaxHealth()));
        helper.runAfterDelay(200, () -> {
            int bosses = level.getEntitiesOfClass(CosmoBossEntity.class, new AABB(seal).inflate(32.0)).size();
            check(bosses == 1, "esperava um chefe, achei " + bosses);
            boss.setHealth(boss.getMaxHealth() * 0.5F);
        });
        helper.runAfterDelay(400, () -> boss.setHealth(boss.getMaxHealth() * 0.2F));
        helper.runAfterDelay(700, () -> {
            check(boss.isAlive(), "o chefe sumiu durante a luta");
            int shards = player.getInventory().countItem(ModItems.COSMO_SHARD.get());
            int points = CosmoData.getTrainingPoints(player);
            boss.invulnerableTime = 0;
            boss.hurt(level.damageSources().playerAttack(player), 100000.0F);
            check(!boss.isAlive(), "o chefe não morreu");
            check(player.getInventory().countItem(ModItems.COSMO_SHARD.get()) >= shards + 4 + 2 * type.ordinal(),
                    "sem os fragmentos do chefe");
            check(CosmoData.getTrainingPoints(player) == points + 3, "sem os TP do chefe");
            leave(helper, player);
            helper.succeed();
        });
    }

    /** Um jogador de verdade no servidor, em sobrevivência, com a conexão ligada a lugar nenhum. */
    private static ServerPlayer joinPlayer(GameTestHelper helper, int x, int y, int z) {
        ServerLevel level = helper.getLevel();
        MinecraftServer server = level.getServer();
        ServerPlayer player = new ServerPlayer(server, level, new GameProfile(UUID.randomUUID(), "teste"));
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        server.getPlayerList().placeNewPlayer(connection, player);
        player.setGameMode(GameType.SURVIVAL);
        Vec3 at = Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(x, y, z)));
        player.teleportTo(level, at.x, at.y, at.z, 0.0F, 0.0F);
        return player;
    }

    /** Tira o jogador do servidor e apaga o que sobrou da luta. */
    private static void leave(GameTestHelper helper, ServerPlayer player) {
        AABB area = new AABB(helper.absolutePos(BlockPos.ZERO), helper.absolutePos(new BlockPos(32, 8, 32))).inflate(32.0);
        helper.getLevel().getEntitiesOfClass(Mob.class, area).forEach(Entity::discard);
        helper.getLevel().getServer().getPlayerList().remove(player);
    }

    private static void face(ServerPlayer player, float yaw) {
        player.setYRot(yaw);
        player.setXRot(0.0F);
        player.setYHeadRot(yaw);
    }

    private static CosmoWarriorEntity spawnWarrior(GameTestHelper helper, WarriorType type, int x, int z) {
        ServerLevel level = helper.getLevel();
        CosmoWarriorEntity warrior = ModEntities.WARRIOR.get().create(level);
        check(warrior != null, "guerreiro não criado");
        BlockPos at = helper.absolutePos(new BlockPos(x, 2, z));
        warrior.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0.0F, 0.0F);
        warrior.finalizeSpawn(level, level.getCurrentDifficultyAt(at), MobSpawnType.COMMAND, null, null);
        warrior.setWarrior(type);
        level.addFreshEntity(warrior);
        return warrior;
    }

    /** Alvo parado: um guerreiro sem inteligência artificial. */
    private static CosmoWarriorEntity dummy(GameTestHelper helper, int x, int z) {
        CosmoWarriorEntity warrior = spawnWarrior(helper, WarriorType.VIGIA, x, z);
        warrior.setNoAi(true);
        return warrior;
    }

    private static MasterEntity spawnMaster(GameTestHelper helper, MasterType type, int x, int z) {
        ServerLevel level = helper.getLevel();
        MasterEntity master = ModEntities.MASTER.get().create(level);
        check(master != null, "mestre não criado");
        master.setMaster(type);
        BlockPos at = helper.absolutePos(new BlockPos(x, 2, z));
        master.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0.0F, 0.0F);
        level.addFreshEntity(master);
        return master;
    }

    /** Aplica um golpe corpo a corpo do inimigo e devolve quanta vida o jogador perdeu. */
    private static float damageTaken(ServerPlayer player, CosmoWarriorEntity foe, ServerLevel level) {
        player.setHealth(player.getMaxHealth());
        player.invulnerableTime = 0;
        player.hurt(level.damageSources().mobAttack(foe), 10.0F);
        return player.getMaxHealth() - player.getHealth();
    }

    /** Veste o conjunto completo, ou nada quando a técnica não exige armadura. */
    private static void wear(ServerPlayer player, String set) {
        String[] pieces = {"helmet", "chestplate", "leggings", "boots"};
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        for (int i = 0; i < slots.length; i++) {
            player.setItemSlot(slots[i], set.isEmpty() ? ItemStack.EMPTY : new ItemStack(item(set + "_" + pieces[i])));
        }
    }
}
