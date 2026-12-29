package com.cosmoawakening.content;

import com.cosmoawakening.ability.Technique;
import com.cosmoawakening.system.CosmoRules;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/** Testes de consistência da campanha, dos personagens, dos diálogos e das traduções (tarefa contentTest). */
public final class ContentTest {
    private static int checks;

    public static void main(String[] args) throws IOException {
        quests();
        progression();
        walkthrough();
        experience();
        characters();
        dialogue();
        languages();
        keysUsedInCode();
        System.out.println("ContentTest: " + checks + " verificações aprovadas");
    }

    private static void quests() {
        Set<String> ids = new HashSet<>();
        int chapter = 0;
        for (Quest q : QuestBook.QUESTS) {
            check(ids.add(q.id()) && q.id().matches("[a-z_]+"), "id único e válido: " + q.id());
            check(q.chapter() == chapter || q.chapter() == chapter + 1, "capítulos em ordem: " + q.id());
            chapter = q.chapter();
            check(!q.objectives().isEmpty(), "tem objetivo: " + q.id());
            for (Quest.Objective o : q.objectives()) {
                check(o.count() >= 1, "quantidade positiva: " + q.id());
                switch (o.type()) {
                    case KILL_WARRIOR -> check(WarriorType.byId(o.target()) != null, "guerreiro existe: " + o.target());
                    case KILL_BOSS -> check(BossType.byId(o.target()) != null, "chefe existe: " + o.target());
                    case TRAVEL -> check(Region.byId(o.target()) != null, "região existe: " + o.target());
                    default -> check(o.target().isEmpty(), "objetivo sem alvo: " + q.id());
                }
            }
            Quest.Reward r = q.reward();
            check(r.trainingPoints() >= 0 && r.training() >= 0, "recompensa válida: " + q.id());
            check(r.armorSet().isEmpty() || rewardSetTier(r.armorSet()) >= 0, "conjunto existe: " + r.armorSet());
        }
        // O pacote de sincronização leva só dois contadores de objetivo.
        check(QuestBook.maxObjectives() <= 2, "no máximo dois objetivos por missão");
    }


    /** Tier mínimo das recompensas de armadura, incluindo as Cloths herdadas obtidas na campanha. */
    private static int rewardSetTier(String id) {
        ArmorLine line = ArmorLine.byId(id);
        if (line != null) return line.tier;
        return switch (id) {
            case "dragon_cloth", "andromeda_cloth" -> 2;
            default -> -1;
        };
    }

    /** Percorre a campanha na ordem: nenhuma missão pode exigir algo que ainda não foi liberado. */
    private static void progression() {
        int unlocked = 0;
        int meditations = 0; // mínimo de meditações equivalentes acumuladas
        int points = 0;
        boolean astrolabe = false;
        Set<String> armor = new HashSet<>();
        for (Quest q : QuestBook.QUESTS) {
            for (Quest.Objective o : q.objectives()) {
                Region needed = switch (o.type()) {
                    case TRAVEL -> Region.byId(o.target());
                    case KILL_WARRIOR -> WarriorType.byId(o.target()).region;
                    case KILL_BOSS -> BossType.byId(o.target()).region;
                    default -> null;
                };
                if (needed != null) {
                    check(astrolabe, "astrolábio entregue antes de precisar viajar: " + q.id());
                    check((unlocked & needed.bit()) != 0, needed.id + " liberada antes de " + q.id());
                }
                if (o.type() == ObjectiveType.MEDITATE) meditations += o.count();
                if (o.type() == ObjectiveType.KILL_BOSS) points += 3; // prêmio fixo por chefe
            }
            Quest.Reward r = q.reward();
            meditations += r.training();
            points += r.trainingPoints();
            if (r.unlock() != null) {
                check((unlocked & r.unlock().bit()) == 0, "região liberada uma só vez: " + r.unlock().id);
                unlocked |= r.unlock().bit();
            }
            if (!r.armorSet().isEmpty()) {
                check(armor.add(r.armorSet()), "conjunto entregue uma só vez: " + r.armorSet());
                int requiredTier = rewardSetTier(r.armorSet());
                check(CosmoRules.awakeningFor(meditations) >= requiredTier,
                        "despertar suficiente ao receber " + r.armorSet());
            }
            astrolabe |= r.astrolabe();
        }
        check(unlocked == (1 << Region.values().length) - 1, "todas as regiões são liberadas");
        for (ArmorLine line : ArmorLine.values())
            check(armor.contains(line.id), "armadura original entregue: " + line.id);
        check(armor.contains("dragon_cloth") && armor.contains("andromeda_cloth"),
                "Cloths exigidas pelas técnicas são entregues na campanha");
        int treeCost = Arrays.stream(Technique.values()).mapToInt(t -> t.trainingCost).sum();
        check(points >= treeCost, "a campanha paga a árvore inteira: " + points + " de " + treeCost);
        for (Technique t : Technique.values()) {
            check(CosmoRules.awakeningFor(meditations) >= t.awakening, "a campanha alcança o despertar de " + t.id);
        }
    }

    /** Cumpre cada objetivo com os acontecimentos que o jogo registra, como faria um jogador. */
    private static void walkthrough() {
        int[] progress = new int[QuestBook.maxObjectives()];
        for (int index = 0; index < QuestBook.QUESTS.size(); index++) {
            Quest quest = QuestBook.QUESTS.get(index);
            Arrays.fill(progress, 0);
            check(!QuestBook.isComplete(index, progress), "começa incompleta: " + quest.id());
            for (ObjectiveType type : ObjectiveType.values()) {
                if (quest.objectives().stream().noneMatch(o -> o.type() == type)) {
                    check(!QuestBook.apply(index, progress, type, "", 1), "outro acontecimento não conta: " + quest.id());
                }
            }
            for (Quest.Objective o : quest.objectives()) {
                if (!o.target().isEmpty()) {
                    check(!QuestBook.apply(index, progress, o.type(), "outro", 1), "alvo errado não conta: " + quest.id());
                }
            }
            for (Quest.Objective o : quest.objectives()) {
                for (int n = 0; n < o.count(); n++) {
                    check(!QuestBook.isComplete(index, progress), "incompleta antes do fim: " + quest.id());
                    check(QuestBook.apply(index, progress, o.type(), o.target(), 1), "acontecimento conta: " + quest.id());
                }
            }
            check(QuestBook.isComplete(index, progress), "completa: " + quest.id());
            for (Quest.Objective o : quest.objectives()) {
                check(!QuestBook.apply(index, progress, o.type(), o.target(), 1), "não passa do limite: " + quest.id());
            }
        }
        int end = QuestBook.QUESTS.size();
        check(!QuestBook.apply(end, progress, ObjectiveType.MEDITATE, "", 1), "campanha encerrada");
        check(!QuestBook.apply(-1, progress, ObjectiveType.MEDITATE, "", 1), "índice negativo");
        check(!QuestBook.isComplete(end, progress), "não há missão depois da última");
    }

    /** A campanha leva a um nível alto, mas não ao teto: o resto fica para os guerreiros e o conteúdo novo. */
    private static void experience() {
        int xp = 0;
        for (Quest q : QuestBook.QUESTS) {
            xp += CosmoRules.questXp(q.chapter());
            for (Quest.Objective o : q.objectives()) {
                if (o.type() == ObjectiveType.KILL_WARRIOR) {
                    xp += o.count() * CosmoRules.warriorXp(WarriorType.byId(o.target()).health);
                }
                if (o.type() == ObjectiveType.KILL_BOSS) xp += CosmoRules.bossXp(BossType.byId(o.target()).ordinal());
            }
        }
        int level = CosmoRules.levelFor(xp);
        check(level >= 20 && level < CosmoRules.MAX_LEVEL, "nível ao fim da campanha: " + level + " com " + xp + " XP");
    }

    private static void characters() {
        Set<Stat> taught = EnumSet.noneOf(Stat.class);
        for (Region region : Region.values()) {
            check(Region.byId(region.id) == region, "busca de região " + region.id);
            check(Arrays.stream(BossType.values()).filter(b -> b.region == region).count() == 1, "um chefe em " + region.id);
            check(Arrays.stream(WarriorType.values()).filter(w -> w.region == region).count() == 1, "um guerreiro em " + region.id);
            check(Arrays.stream(MasterType.values()).filter(m -> m.region == region).count() == 1, "um mestre em " + region.id);
        }
        Set<ObjectiveType> trials = EnumSet.of(ObjectiveType.MELEE_HIT, ObjectiveType.BLOCK, ObjectiveType.CAST,
                ObjectiveType.MEDITATE, ObjectiveType.DODGE);
        for (MasterType m : MasterType.values()) {
            check(MasterType.byId(m.id) == m, "busca de mestre " + m.id);
            check(m.trialGoal > 0 && trials.contains(m.trial), "prova possível: " + m.id);
            taught.add(m.stat);
        }
        check(taught.size() == Stat.values().length, "todo atributo tem um mestre");
        for (WarriorType w : WarriorType.values()) {
            check(WarriorType.byId(w.id) == w, "busca de guerreiro " + w.id);
            check(w.health > 0 && w.damage > 0 && w.speed > 0 && w.speed < 0.4 && w.armor >= 0, "números de " + w.id);
        }
        BossType previous = null;
        for (BossType b : BossType.values()) {
            check(BossType.byId(b.id) == b, "busca de chefe " + b.id);
            if (previous != null) {
                check(b.health > previous.health && b.damage >= previous.damage, "dificuldade cresce em " + b.id);
                check(QuestBook.bossQuest(b) > QuestBook.bossQuest(previous), "ordem dos chefes na campanha: " + b.id);
            }
            check(QuestBook.bossQuest(b) >= 0, "missão do chefe " + b.id);
            for (int phase = 1; phase <= 3; phase++) {
                List<BossType.Attack> attacks = Arrays.asList(b.attacks(phase));
                check(attacks.contains(BossType.Attack.SUMMON) == (phase == 3), "reforços só na fase 3: " + b.id);
                check(phase == 1 || attacks.containsAll(Arrays.asList(b.attacks(phase - 1))), "fases acumulam ataques: " + b.id);
            }
            previous = b;
        }
        check(BossType.phaseFor(1.0F) == 1 && BossType.phaseFor(0.67F) == 1, "fase 1");
        check(BossType.phaseFor(0.66F) == 2 && BossType.phaseFor(0.34F) == 2, "fase 2");
        check(BossType.phaseFor(0.33F) == 3 && BossType.phaseFor(0.0F) == 3, "fase 3");
        check(BossType.byIndex(-1) == BossType.ASTER && MasterType.byIndex(5) == MasterType.BENTO
                && WarriorType.byIndex(6) == WarriorType.SENTINELA, "índices fora da faixa dão a volta");
    }

    private static void dialogue() {
        String[] nodes = {DialogueOption.HELLO, DialogueOption.TRIAL, DialogueOption.PROGRESS, DialogueOption.RESTED,
                DialogueOption.START, DialogueOption.STORY, DialogueOption.BUSY};
        for (String node : nodes) {
            for (int mask = 0; mask < 8; mask++) {
                boolean here = (mask & 1) != 0, elsewhere = (mask & 2) != 0, done = (mask & 4) != 0;
                List<DialogueOption> options = DialogueOption.options(node, here, elsewhere, done);
                check(options.get(options.size() - 1) == DialogueOption.BYE, "sempre dá para sair: " + node);
                check(new HashSet<>(options).size() == options.size(), "sem opção repetida: " + node);
                boolean accept = node.equals(DialogueOption.TRIAL) && !here && !elsewhere && !done;
                check(options.contains(DialogueOption.ACCEPT) == accept, "aceitar só quando a prova está livre: " + node);
                String expected = here ? DialogueOption.PROGRESS : elsewhere ? DialogueOption.BUSY
                        : done ? DialogueOption.RESTED : DialogueOption.TRIAL;
                check(DialogueOption.trainingNode(here, elsewhere, done).equals(expected), "tela de treino " + mask);
            }
        }
    }

    /** As duas traduções têm as mesmas chaves e cobrem todo texto montado a partir dos dados acima. */
    private static void languages() throws IOException {
        Map<String, String> portuguese = language("pt_br");
        Map<String, String> english = language("en_us");
        Set<String> difference = new LinkedHashSet<>(portuguese.keySet());
        difference.addAll(english.keySet());
        difference.removeIf(key -> portuguese.containsKey(key) && english.containsKey(key));
        check(difference.isEmpty(), "chaves presentes em um idioma só: " + difference);
        for (String key : portuguese.keySet()) {
            check(placeholders(portuguese.get(key)) == placeholders(english.get(key)), "mesmos espaços em " + key);
        }
        List<String> needed = new ArrayList<>();
        for (Quest q : QuestBook.QUESTS) {
            needed.add("quest.cosmoawakening." + q.id());
            needed.add("quest.cosmoawakening." + q.id() + ".desc");
            needed.add("chapter.cosmoawakening." + q.chapter());
            for (Quest.Objective o : q.objectives()) {
                needed.add("objective.cosmoawakening." + o.type().name().toLowerCase(Locale.ROOT));
            }
        }
        for (Region r : Region.values()) needed.add("region.cosmoawakening." + r.id);
        for (WarriorType w : WarriorType.values()) needed.add("warrior.cosmoawakening." + w.id);
        for (BossType b : BossType.values()) needed.add("boss.cosmoawakening." + b.id);
        for (MasterType m : MasterType.values()) {
            needed.add("master.cosmoawakening." + m.id);
            needed.add("trial.cosmoawakening." + m.id);
            for (String part : new String[]{".hello", ".lore", ".trial"}) needed.add("dialogue.cosmoawakening." + m.id + part);
        }
        for (String part : new String[]{"start", "progress", "busy", "rested"}) needed.add("dialogue.cosmoawakening." + part);
        for (DialogueOption o : DialogueOption.values()) {
            needed.add("dialogue.cosmoawakening.option." + o.name().toLowerCase(Locale.ROOT));
        }
        for (Stat s : Stat.values()) needed.add("stat.cosmoawakening." + s.id);
        for (ArmorLine line : ArmorLine.values()) {
            needed.add("set.cosmoawakening." + line.id);
            needed.add("tooltip.cosmoawakening.set." + line.id);
        }
        for (Technique t : Technique.values()) {
            needed.add("technique.cosmoawakening." + t.id);
            needed.add("technique.cosmoawakening." + t.id + ".desc");
            if (!t.setId.isEmpty()) needed.add("set.cosmoawakening." + t.setId);
        }
        for (String key : needed) check(portuguese.containsKey(key), "tradução ausente: " + key);
    }

    /** Toda chave de texto escrita no código existe nas duas traduções. */
    private static void keysUsedInCode() throws IOException {
        Map<String, String> portuguese = language("pt_br");
        Map<String, String> english = language("en_us");
        // Ignora o começo de chaves montadas em tempo de execução ("...sense" + nível).
        Pattern literal = Pattern.compile("\"((?:msg|key)\\.cosmoawakening\\.[a-z0-9_.]+)\"(?!\\s*\\+)");
        Path sources = Path.of("src/main/java");
        check(Files.isDirectory(sources), "o teste precisa rodar na pasta do projeto");
        int found = 0;
        try (Stream<Path> files = Files.walk(sources)) {
            for (Path file : files.filter(f -> f.toString().endsWith(".java")).toList()) {
                Matcher matcher = literal.matcher(Files.readString(file, StandardCharsets.UTF_8));
                while (matcher.find()) {
                    String key = matcher.group(1);
                    check(portuguese.containsKey(key) && english.containsKey(key), "tradução ausente: " + key);
                    found++;
                }
            }
        }
        check(found >= 40, "poucas chaves encontradas no código: " + found);
        for (int sense = CosmoRules.SIXTH_SENSE; sense <= CosmoRules.ARAYASHIKI; sense++) {
            check(portuguese.containsKey("msg.cosmoawakening.sense" + sense), "tradução ausente do sentido " + sense);
        }
    }

    private static Map<String, String> language(String name) throws IOException {
        String path = "/assets/cosmoawakening/lang/" + name + ".json";
        try (InputStream stream = ContentTest.class.getResourceAsStream(path)) {
            if (stream == null) throw new AssertionError("arquivo não encontrado no classpath: " + path);
            String json = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
            Matcher matcher = Pattern.compile("\"((?:[^\"\\\\]|\\\\.)*)\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"").matcher(json);
            Map<String, String> entries = new HashMap<>();
            while (matcher.find()) check(entries.put(matcher.group(1), matcher.group(2)) == null, "chave repetida: " + matcher.group(1));
            return entries;
        }
    }

    private static int placeholders(String text) {
        Matcher matcher = Pattern.compile("%(\\d+\\$)?s").matcher(text.replace("%%", ""));
        int count = 0;
        while (matcher.find()) count++;
        return count;
    }

    private static void check(boolean condition, String what) {
        if (!condition) throw new AssertionError(what);
        checks++;
    }
}
