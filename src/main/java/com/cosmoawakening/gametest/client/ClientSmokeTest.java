package com.cosmoawakening.gametest.client;

import com.cosmoawakening.CosmoAwakening;
import com.cosmoawakening.ability.CosmoAbilities;
import com.cosmoawakening.ability.Technique;
import com.cosmoawakening.block.ChallengeSealBlock;
import com.cosmoawakening.campaign.Campaign;
import com.cosmoawakening.campaign.CampaignText;
import com.cosmoawakening.client.ClientCosmoState;
import com.cosmoawakening.client.ClientText;
import com.cosmoawakening.client.CosmoClientSetup;
import com.cosmoawakening.client.screen.CharacterScreen;
import com.cosmoawakening.client.screen.DialogueScreen;
import com.cosmoawakening.client.screen.JournalScreen;
import com.cosmoawakening.client.screen.SkillTreeScreen;
import com.cosmoawakening.client.screen.TravelScreen;
import com.cosmoawakening.content.ArmorLine;
import com.cosmoawakening.content.BossType;
import com.cosmoawakening.content.MasterType;
import com.cosmoawakening.content.Region;
import com.cosmoawakening.content.WarriorType;
import com.cosmoawakening.entity.CosmoBossEntity;
import com.cosmoawakening.entity.CosmoWarriorEntity;
import com.cosmoawakening.entity.MasterEntity;
import com.cosmoawakening.network.CosmoSnapshot;
import com.cosmoawakening.registry.ModEntities;
import com.cosmoawakening.registry.ModItems;
import com.cosmoawakening.system.CosmoData;
import com.cosmoawakening.system.CosmoProgression;
import com.cosmoawakening.system.CosmoRules;
import com.cosmoawakening.world.RegionData;
import com.cosmoawakening.world.Travel;
import com.mojang.logging.LogUtils;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Roteiro que abre o jogo de verdade, cria um mundo, aperta as teclas do mod, abre as telas, veste as
 * armaduras, mostra os personagens, viaja pelas regiões e tira capturas. Só roda na tarefa
 * {@code runClient -PclientTest=true}; não entra no JAR.
 */
@Mod.EventBusSubscriber(modid = CosmoAwakening.MOD_ID, value = Dist.CLIENT)
public final class ClientSmokeTest {
    private static final boolean ACTIVE = Boolean.getBoolean("cosmoawakening.clientTest");
    private static final Logger LOG = LogUtils.getLogger();
    private static final int MAX_TICKS = 20 * 60 * 15;

    private enum Phase { TITLE, LOADING, RUNNING, CLOSING, DONE }

    private static final class Step {
        final String name;
        Runnable start = () -> {};
        BooleanSupplier until = () -> true;
        int minTicks = 10;
        int timeout = 300;
        Runnable end = () -> {};

        Step(String name) { this.name = name; }
        Step start(Runnable action) { start = action; return this; }
        Step until(BooleanSupplier condition) { until = condition; return this; }
        Step ticks(int min) { minTicks = min; timeout = Math.max(timeout, min + 300); return this; }
        Step timeout(int ticks) { timeout = ticks; return this; }
        Step end(Runnable action) { end = action; return this; }
    }

    private static final Deque<Step> STEPS = new ArrayDeque<>();
    private static final List<String> REPORT = Collections.synchronizedList(new ArrayList<>());
    private static final AtomicInteger FAILURES = new AtomicInteger();
    private static Phase phase = Phase.TITLE;
    private static Step current;
    private static int stepTicks;
    private static int stepFrames;
    private static int totalTicks;
    private static int closingTicks;
    private static int strengthBefore;

    private ClientSmokeTest() {}

    // ---------------------------------------------------------------- motor

    @SubscribeEvent
    public static void onRenderTick(TickEvent.RenderTickEvent event) {
        if (ACTIVE && event.phase == TickEvent.Phase.END) stepFrames++;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (!ACTIVE || event.phase != TickEvent.Phase.END || phase == Phase.DONE) return;
        Minecraft mc = Minecraft.getInstance();
        totalTicks++;
        if (phase == Phase.CLOSING) {
            if (++closingTicks > 100) {
                phase = Phase.DONE;
                mc.stop();
            }
            return;
        }
        if (totalTicks > MAX_TICKS) {
            fail("tempo total esgotado em " + (current == null ? phase.name() : current.name));
            finish();
            return;
        }
        switch (phase) {
            case TITLE -> {
                if (mc.getOverlay() != null || mc.screen == null) return;
                if (mc.screen instanceof TitleScreen) {
                    // Marca antes de criar: a criação do mundo processa tiques por dentro.
                    phase = Phase.LOADING;
                    createWorld(mc);
                } else {
                    LOG.info("CLIENTE tela inicial: {}", mc.screen.getClass().getName());
                    if (totalTicks % 40 == 0) mc.setScreen(new TitleScreen());
                }
            }
            case LOADING -> {
                if (mc.level != null && mc.player != null && mc.screen == null && mc.getOverlay() == null) {
                    phase = Phase.RUNNING;
                    LOG.info("CLIENTE mundo carregado, janela {}x{}", mc.getWindow().getWidth(), mc.getWindow().getHeight());
                    script();
                }
            }
            case RUNNING -> runStep();
            default -> { }
        }
    }

    private static void runStep() {
        if (current == null) {
            current = STEPS.poll();
            if (current == null) {
                finish();
                return;
            }
            stepTicks = 0;
            stepFrames = 0;
            LOG.info("CLIENTE passo: {}", current.name);
            safely(current.name, current.start);
            return;
        }
        stepTicks++;
        boolean ready = false;
        if (stepTicks >= current.minTicks && stepFrames >= 3) {
            try {
                ready = current.until.getAsBoolean();
            } catch (RuntimeException e) {
                LOG.error("CLIENTE erro na condição de {}", current.name, e);
            }
        }
        if (!ready && stepTicks < current.timeout) return;
        if (!ready) fail("tempo esgotado: " + current.name);
        safely(current.name, current.end);
        current = null;
    }

    private static void safely(String name, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException e) {
            LOG.error("CLIENTE erro no passo {}", name, e);
            fail(name + ": " + e);
        }
    }

    private static void finish() {
        Minecraft mc = Minecraft.getInstance();
        String text = String.join("\n", REPORT) + "\nfalhas: " + FAILURES.get() + "\n";
        LOG.info("CLIENTE-FIM falhas={}", FAILURES.get());
        try {
            Files.writeString(new File(mc.gameDirectory, "roteiro.txt").toPath(), text, StandardCharsets.UTF_8);
            if (FAILURES.get() == 0) {
                Files.writeString(new File(mc.gameDirectory, "roteiro-ok.txt").toPath(), text, StandardCharsets.UTF_8);
            }
        } catch (IOException e) {
            LOG.error("CLIENTE não gravou o relatório", e);
        }
        phase = Phase.CLOSING;
    }

    private static void createWorld(Minecraft mc) {
        LOG.info("CLIENTE criando o mundo de teste");
        LevelSettings settings = new LevelSettings("cosmo-teste", GameType.SURVIVAL, false, Difficulty.EASY, true,
                new GameRules(), WorldDataConfiguration.DEFAULT);
        mc.createWorldOpenFlows().createFreshLevel("cosmo-teste", settings, new WorldOptions(20261226L, false, false),
                registries -> registries.registryOrThrow(Registries.WORLD_PRESET)
                        .getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions());
    }

    // ---------------------------------------------------------------- roteiro

    private static Step step(String name) {
        Step step = new Step(name);
        STEPS.add(step);
        return step;
    }

    private static void script() {
        Minecraft mc = Minecraft.getInstance();
        step("preparar o mundo").ticks(100).start(() -> server(player -> {
            ServerLevel level = player.serverLevel();
            MinecraftServer server = level.getServer();
            level.setDayTime(6000L);
            level.setWeatherParameters(120000, 0, false, false);
            level.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, server);
            level.getGameRules().getRule(GameRules.RULE_WEATHER_CYCLE).set(false, server);
            level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false, server);
            player.getAbilities().invulnerable = true;
            player.onUpdateAbilities();
            stand(player, 0.0F, 8.0F);
        })).end(() -> check(ClientCosmoState.hasData(), "o servidor sincroniza os dados com o cliente"));

        step("HUD").ticks(40).start(() -> {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            mc.options.fov().set(70);
        }).end(() -> shot("01-hud"));

        basics(mc);
        techniques(mc);
        armors(mc);
        characters(mc);
        travel(mc);
    }

    /** Teclas e telas. */
    private static void basics(Minecraft mc) {
        step("tecla M").ticks(60).start(() -> press(CosmoClientSetup.MEDITATE))
                .until(() -> data().meditationGoal() > 0)
                .end(() -> {
                    check(data().meditationGoal() > 0, "M começa a meditação");
                    shot("02-meditando");
                });
        step("tecla M de novo").ticks(20).start(() -> press(CosmoClientSetup.MEDITATE))
                .until(() -> data().meditationGoal() == 0)
                .end(() -> check(data().meditationGoal() == 0, "M de novo para a meditação"));

        step("tecla K").ticks(20).start(() -> press(CosmoClientSetup.CHARACTER))
                .until(() -> mc.screen instanceof CharacterScreen)
                .end(() -> {
                    check(mc.screen instanceof CharacterScreen, "K abre a ficha");
                    server(player -> CosmoData.addTrainingPoints(player, 10));
                });
        step("botão + da ficha").ticks(30).until(() -> data().trainingPoints() >= 10).end(() -> {
            clean(true);
            shot("03-ficha");
            strengthBefore = data().stat(0);
            check(click("+"), "o botão + existe e está ativo");
        });
        step("atributo aplicado").ticks(20).until(() -> data().stat(0) > strengthBefore).end(() -> {
            check(data().stat(0) == strengthBefore + 1, "o botão + aumenta a força");
            shot("04-ficha-com-ponto");
        });
        step("árvore de técnicas").ticks(30)
                .start(() -> check(click(ClientText.screen("tree").getString()), "o botão da árvore existe"))
                .until(() -> mc.screen instanceof SkillTreeScreen)
                .end(() -> {
                    check(mc.screen instanceof SkillTreeScreen, "a ficha abre a árvore de técnicas");
                    shot("05-arvore");
                    mc.setScreen(null);
                });
        step("tecla J").ticks(30).start(() -> press(CosmoClientSetup.JOURNAL))
                .until(() -> mc.screen instanceof JournalScreen)
                .end(() -> {
                    check(mc.screen instanceof JournalScreen, "J abre o diário");
                    shot("06-diario");
                    mc.setScreen(null);
                });
    }

    /** Técnicas, esquiva e defesa pelas teclas. */
    private static void techniques(Minecraft mc) {
        step("preparar as técnicas").ticks(40).start(() -> server(player -> {
            stand(player, 0.0F, 8.0F);
            wear(player, "alvorada");
            CosmoData.setAwakening(player, 7);
            CosmoData.addTrainingPoints(player, 200);
            CosmoAbilities.unlock(player, Technique.PLASMA);
            CosmoAbilities.unlock(player, Technique.DAWN_LANCE); // fica selecionada
            CosmoData.setCosmo(player, 100);
            dummy(player, 0.0, 5.0);
        })).until(() -> data().technique() == Technique.DAWN_LANCE.ordinal() && data().cosmo() == 100);
        step("tecla R").ticks(6).start(() -> {
            clean(true);
            press(CosmoClientSetup.CAST);
        }).until(() -> data().cooldownTicks() > 0).end(() -> {
            check(data().cooldownTicks() > 0 && data().cosmo() < 100, "R usa a técnica: gasta Cosmo e entra em recarga");
            shot("07-tecnica-lanca");
        });
        step("dano no alvo").ticks(30).end(() -> {
            LivingEntity target = nearest(CosmoWarriorEntity.class, e -> true);
            check(target == null || target.getHealth() < target.getMaxHealth(), "a técnica fere o alvo");
        });
        step("tecla V").ticks(10).start(() -> press(CosmoClientSetup.NEXT))
                .until(() -> data().technique() == Technique.PLASMA.ordinal())
                .end(() -> check(data().technique() == Technique.PLASMA.ordinal(), "V troca de técnica"));
        step("segunda técnica").ticks(20).start(() -> {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            server(player -> CosmoData.setCosmo(player, 100));
        }).until(() -> data().cosmo() == 100).end(() -> press(CosmoClientSetup.CAST));
        step("efeito da segunda técnica").ticks(5).end(() -> {
            shot("08-tecnica-capsula");
            mc.options.setCameraType(CameraType.FIRST_PERSON);
        });

        step("encher o Cosmo").ticks(20).start(() -> server(player -> {
            clearMobs(player);
            stand(player, 0.0F, 8.0F);
            CosmoData.setCosmo(player, 100);
        })).until(() -> data().cosmo() == 100);
        step("tecla G").ticks(6).start(() -> press(CosmoClientSetup.DODGE))
                .until(() -> data().cosmo() < 100)
                .end(() -> check(data().cosmo() < 100, "G esquiva e gasta Cosmo"));
        step("segurar H").ticks(12).start(() -> {
            server(player -> CosmoData.setCosmo(player, 100));
            KeyMapping.set(CosmoClientSetup.GUARD.getKey(), true);
        }).until(() -> data().guarding()).end(() -> {
            check(data().guarding(), "segurar H mantém a defesa");
            shot("09-defesa");
            KeyMapping.set(CosmoClientSetup.GUARD.getKey(), false);
        });
        step("soltar H").ticks(12).until(() -> !data().guarding())
                .end(() -> check(!data().guarding(), "soltar H encerra a defesa"));

        // Nível sincronizado com o cliente e o Sétimo Sentido pela tecla (o despertar já é 7).
        step("ganhar XP").ticks(20).start(() -> {
            clean(true);
            server(player -> CosmoProgression.addXp(player, CosmoRules.xpForLevel(5)));
        }).until(() -> data().level() >= 5).end(() -> {
            check(data().level() == 5 && data().maxCosmo() == 104, "o cliente recebe o nível e o Cosmo máximo");
            shot("09a-nivel");
        });
        step("Cosmo cheio para queimar").ticks(10).start(() -> server(player -> CosmoData.setCosmo(player, 100)))
                .until(() -> data().cosmo() >= 100);
        step("tecla B").ticks(6).start(() -> {
            clean(true);
            press(CosmoClientSetup.BURN);
        }).until(() -> data().burnTicks() > 0).end(() -> {
            check(data().burnTicks() > 0 && data().cosmo() < 100, "B queima o Cosmo");
            shot("09b-queimando");
        });
    }

    /** As cinco armaduras de frente e de costas. */
    private static void armors(Minecraft mc) {
        step("preparar as armaduras").ticks(30).start(() -> {
            mc.player.getInventory().selected = 8;
            server(player -> {
                clearMobs(player);
                stand(player, 0.0F, 5.0F);
            });
        });
        for (ArmorLine line : ArmorLine.values()) {
            String file = (10 + line.ordinal()) + "-armadura-" + line.id;
            step("armadura " + line.id + " de frente").ticks(40).start(() -> {
                server(player -> wear(player, line.id));
                clean(false);
                mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
            }).end(() -> shot(file + "-frente"));
            step("armadura " + line.id + " de costas").ticks(20)
                    .start(() -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK))
                    .end(() -> shot(file + "-costas"));
        }
    }

    /** Mestres, conversa, guerreiros e chefes. */
    private static void characters(Minecraft mc) {
        step("mestres").ticks(60).start(() -> {
            clean(false);
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            mc.options.fov().set(60);
            server(player -> {
                clearMobs(player);
                wear(player, "");
                stand(player, 0.0F, 8.0F);
                int i = 0;
                for (MasterType type : MasterType.values()) master(player, type, (i++ - 2) * 2.0, 5.0);
            });
        }).end(() -> {
            check(count(MasterEntity.class) == MasterType.values().length, "os cinco mestres aparecem no cliente");
            shot("20-mestres");
        });

        step("só o Bento").ticks(30).start(() -> server(player -> {
            clearMobs(player);
            master(player, MasterType.BENTO, 0.0, 2.5);
        }));
        step("interagir com o Bento").ticks(20).start(() -> {
            clean(true);
            Entity bento = nearest(MasterEntity.class, e -> true);
            if (bento == null) fail("o mestre não apareceu no cliente");
            else mc.gameMode.interact(mc.player, bento, InteractionHand.MAIN_HAND);
        }).until(() -> mc.screen instanceof DialogueScreen).end(() -> {
            check(mc.screen instanceof DialogueScreen, "clicar no mestre abre a conversa");
            shot("21-conversa");
        });
        option(mc, "lore", "22-conversa-historia");
        option(mc, "back", null);
        option(mc, "train", "23-conversa-prova");
        option(mc, "accept", "24-conversa-aceita");
        step("prova ativa").ticks(20).start(() -> mc.setScreen(null)).until(() -> data().trial() == MasterType.BENTO.ordinal())
                .end(() -> {
                    check(data().trial() == MasterType.BENTO.ordinal(), "aceitar na tela começa a prova no servidor");
                    shot("25-hud-com-prova");
                });

        step("guerreiros").ticks(60).start(() -> {
            clean(false);
            server(player -> {
                clearMobs(player);
                stand(player, 0.0F, 8.0F);
                int i = 0;
                for (WarriorType type : WarriorType.values()) warrior(player, type, (i++ - 2) * 2.0, 5.0);
            });
        }).end(() -> {
            check(count(CosmoWarriorEntity.class) == WarriorType.values().length, "os cinco guerreiros aparecem");
            shot("30-guerreiros");
        });

        step("chefes").ticks(60).start(() -> {
            clean(true);
            server(player -> {
                clearMobs(player);
                stand(player, 0.0F, 3.0F);
                int i = 0;
                for (BossType type : BossType.values()) boss(player, type, (i++ - 2) * 3.0, 8.0);
            });
        }).end(() -> {
            check(count(CosmoBossEntity.class) == BossType.values().length, "os cinco chefes aparecem");
            shot("31-chefes-com-barras");
            clean(false);
        });
        step("chefes de perto").ticks(10).start(() -> server(player -> stand(player, 0.0F, 3.0F, 0.0, 2.0)))
                .end(() -> shot("32-chefes"));
        step("retirar os chefes").ticks(20).start(() -> server(ClientSmokeTest::clearMobs));
    }

    private static void option(Minecraft mc, String option, String shotName) {
        String label = Component.translatable("dialogue.cosmoawakening.option." + option).getString();
        step("conversa: " + option).ticks(20)
                .start(() -> check(click(label), "a opção " + option + " aparece na conversa"))
                .until(() -> mc.screen instanceof DialogueScreen)
                .end(() -> { if (shotName != null) shot(shotName); });
    }

    /** Astrolábio: mapa, as cinco regiões, volta e uma luta. */
    private static void travel(Minecraft mc) {
        step("preparar a viagem").ticks(30).start(() -> {
            mc.options.fov().set(70);
            mc.player.getInventory().selected = 0;
            server(player -> {
                player.getInventory().setItem(0, new ItemStack(ModItems.ASTROLABE.get()));
                for (Region region : Region.values()) Campaign.unlock(player, region);
                stand(player, 0.0F, 8.0F);
            });
        });
        int index = 0;
        for (Region region : Region.values()) {
            String file = String.valueOf(50 + index++);
            step("mapa para " + region.id).ticks(20)
                    .start(() -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND))
                    .until(() -> mc.screen instanceof TravelScreen)
                    .end(() -> {
                        check(mc.screen instanceof TravelScreen, "o Astrolábio abre o mapa");
                        if (region == Region.SANTUARIO) shot("40-mapa");
                        check(click(CampaignText.region(region).getString()), "o mapa oferece " + region.id);
                    });
            step("chegada em " + region.id).ticks(200).timeout(2400)
                    .until(() -> mc.screen == null && inRegion(region))
                    .end(() -> {
                        check(inRegion(region), "a viagem chega em " + region.id);
                        clean(true);
                        shot(file + "-" + region.id + "-chegada");
                    });
            step("vista do alto de " + region.id).ticks(100).start(() -> {
                clean(false);
                server(player -> {
                    ServerLevel level = player.serverLevel();
                    int floor = RegionData.get(level).floorY();
                    fly(player, true);
                    player.teleportTo(level, 0.5, floor + 24, 40.5, 180.0F, 32.0F);
                });
            }).end(() -> {
                shot(file + "-" + region.id + "-do-alto");
                server(player -> fly(player, false));
            });
            step("pousar em " + region.id).ticks(20).start(() -> server(player -> {
                ServerLevel level = player.serverLevel();
                int floor = RegionData.get(level).floorY();
                player.teleportTo(level, 0.5, floor + 1, 16.5, 180.0F, 0.0F);
            }));
        }
        step("mapa para voltar").ticks(20).start(() -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND))
                .until(() -> mc.screen instanceof TravelScreen)
                .end(() -> check(click(ClientText.screen("travel_back").getString()), "o mapa tem o botão de voltar"));
        step("de volta").ticks(100).timeout(1200)
                .until(() -> mc.screen == null && mc.level.dimension().location().getPath().equals("overworld"))
                .end(() -> check(mc.level.dimension().location().getPath().equals("overworld"), "voltar leva ao mundo de origem"));

        step("ir ao Santuário para lutar").ticks(200).timeout(1200)
                .start(() -> server(player -> Travel.travelTo(player, Region.SANTUARIO)))
                .until(() -> mc.screen == null && inRegion(Region.SANTUARIO));
        step("chamar o chefe").ticks(20).start(() -> {
            clean(true);
            server(player -> {
                ServerLevel level = player.serverLevel();
                int floor = RegionData.get(level).floorY();
                // Jogador invulnerável nem é visto pelos monstros: para a luta, só muito resistente.
                player.getAbilities().invulnerable = false;
                player.onUpdateAbilities();
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 20 * 60, 4));
                player.teleportTo(level, 0.5, floor + 1, 14.5, 180.0F, 6.0F);
                ChallengeSealBlock.summon(level, new BlockPos(0, floor + 1, 0), BossType.VAREK);
            });
        }).end(() -> shot("60-luta"));
        step("o chefe se aproxima").ticks(40).timeout(300).until(() -> bossWithin(6.0)).end(() -> {
            check(bossWithin(6.0), "o chefe vem atrás do jogador");
            shot("61-luta");
        });
        step("mais um momento da luta").ticks(45).end(() -> {
            check(count(CosmoBossEntity.class) == 1, "o chefe está na arena");
            shot("62-luta");
        });
        step("fim da luta").ticks(10).start(() -> server(ClientSmokeTest::clearMobs));
    }

    // ---------------------------------------------------------------- apoio no cliente

    private static CosmoSnapshot data() { return ClientCosmoState.data(); }

    private static void press(KeyMapping key) { KeyMapping.click(key.getKey()); }

    private static void check(boolean ok, String what) {
        if (ok) {
            LOG.info("CLIENTE-OK: {}", what);
            REPORT.add("OK     " + what);
        } else {
            fail(what);
        }
    }

    private static void fail(String what) {
        FAILURES.incrementAndGet();
        LOG.error("CLIENTE-FALHA: {}", what);
        REPORT.add("FALHA  " + what);
    }

    private static void clean(boolean hud) {
        Minecraft mc = Minecraft.getInstance();
        mc.getToasts().clear();
        mc.gui.getChat().clearMessages(false);
        mc.options.hideGui = !hud;
    }

    private static void shot(String name) {
        Minecraft mc = Minecraft.getInstance();
        Screenshot.grab(mc.gameDirectory, name + ".png", mc.getMainRenderTarget(),
                message -> LOG.info("CLIENTE captura {}: {}", name, message.getString()));
    }

    /** Aperta o primeiro botão ativo com este texto na tela aberta. */
    private static boolean click(String label) {
        Screen screen = Minecraft.getInstance().screen;
        if (screen == null) return false;
        for (GuiEventListener child : screen.children()) {
            if (child instanceof Button button && button.active && button.getMessage().getString().equals(label)) {
                button.onPress();
                return true;
            }
        }
        return false;
    }

    private static <T extends Entity> T nearest(Class<T> type, Predicate<T> filter) {
        Minecraft mc = Minecraft.getInstance();
        T best = null;
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (!type.isInstance(entity) || !filter.test(type.cast(entity))) continue;
            if (best == null || entity.distanceToSqr(mc.player) < best.distanceToSqr(mc.player)) best = type.cast(entity);
        }
        return best;
    }

    private static int count(Class<? extends Entity> type) {
        int total = 0;
        for (Entity entity : Minecraft.getInstance().level.entitiesForRendering()) {
            if (type.isInstance(entity) && entity.isAlive()) total++;
        }
        return total;
    }

    private static boolean bossWithin(double distance) {
        CosmoBossEntity boss = nearest(CosmoBossEntity.class, e -> true);
        return boss != null && boss.distanceTo(Minecraft.getInstance().player) < distance;
    }

    private static boolean inRegion(Region region) {
        return Minecraft.getInstance().level.dimension().location().getPath().equals(region.id);
    }

    // ---------------------------------------------------------------- apoio no servidor

    /** Roda no servidor integrado, com o jogador de lá. */
    private static void server(Consumer<ServerPlayer> action) {
        Minecraft mc = Minecraft.getInstance();
        MinecraftServer server = mc.getSingleplayerServer();
        UUID id = mc.player.getUUID();
        server.execute(() -> {
            try {
                action.accept(server.getPlayerList().getPlayer(id));
            } catch (RuntimeException e) {
                LOG.error("CLIENTE erro no servidor", e);
                fail("erro no servidor: " + e);
            }
        });
    }

    private static void stand(ServerPlayer player, float yaw, float pitch) { stand(player, yaw, pitch, 0.0, 0.0); }

    /** Põe o jogador no chão do mundo plano, perto do ponto zero. */
    private static void stand(ServerPlayer player, float yaw, float pitch, double dx, double dz) {
        ServerLevel level = player.serverLevel();
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, 0, 0);
        player.teleportTo(level, 0.5 + dx, y, 0.5 + dz, yaw, pitch);
    }

    private static void fly(ServerPlayer player, boolean on) {
        player.getAbilities().mayfly = on;
        player.getAbilities().flying = on;
        player.onUpdateAbilities();
    }

    private static void wear(ServerPlayer player, String set) {
        String[] pieces = {"helmet", "chestplate", "leggings", "boots"};
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        for (int i = 0; i < slots.length; i++) {
            Item item = set.isEmpty() ? null
                    : ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation(CosmoAwakening.MOD_ID, set + "_" + pieces[i]));
            player.setItemSlot(slots[i], item == null ? ItemStack.EMPTY : new ItemStack(item));
        }
    }

    private static void clearMobs(ServerPlayer player) {
        AABB area = player.getBoundingBox().inflate(48.0);
        player.serverLevel().getEntitiesOfClass(Mob.class, area).forEach(Entity::discard);
    }

    /** Coloca a criatura parada, virada para o sul do mundo de onde o jogador olha. */
    private static void place(ServerPlayer player, Mob mob, double dx, double dz) {
        ServerLevel level = player.serverLevel();
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, 0, 0);
        mob.moveTo(0.5 + dx, y, 0.5 + dz, 180.0F, 0.0F);
        mob.setYBodyRot(180.0F);
        mob.setYHeadRot(180.0F);
        mob.setNoAi(true);
        mob.setPersistenceRequired();
        level.addFreshEntity(mob);
    }

    private static void master(ServerPlayer player, MasterType type, double dx, double dz) {
        MasterEntity master = ModEntities.MASTER.get().create(player.serverLevel());
        master.setMaster(type);
        place(player, master, dx, dz);
    }

    private static void warrior(ServerPlayer player, WarriorType type, double dx, double dz) {
        CosmoWarriorEntity warrior = ModEntities.WARRIOR.get().create(player.serverLevel());
        warrior.setWarrior(type);
        place(player, warrior, dx, dz);
    }

    private static void dummy(ServerPlayer player, double dx, double dz) {
        warrior(player, WarriorType.VIGIA, dx, dz);
    }

    private static void boss(ServerPlayer player, BossType type, double dx, double dz) {
        CosmoBossEntity boss = ModEntities.BOSS.get().create(player.serverLevel());
        boss.setBoss(type);
        place(player, boss, dx, dz);
    }
}
