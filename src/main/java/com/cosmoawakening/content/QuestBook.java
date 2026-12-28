package com.cosmoawakening.content;

import com.cosmoawakening.content.Quest.Objective;
import com.cosmoawakening.content.Quest.Reward;

import java.util.List;

/** Campanha original "Os Selos do Firmamento". Os textos ficam nos arquivos de idioma. */
public final class QuestBook {
    public static final List<Quest> QUESTS = List.of(
            quest("primeira_centelha", 0, new Reward(3, 0, "", Region.SANTUARIO, true),
                    on(ObjectiveType.MEDITATE, "", 1)),
            quest("escadaria", 1, new Reward(5, 0, "", null, false),
                    on(ObjectiveType.TRAVEL, "santuario", 1), on(ObjectiveType.KILL_WARRIOR, "renegado", 5)),
            quest("renegado", 1, new Reward(8, 3, "alvorada", Region.ASGARD, false),
                    on(ObjectiveType.KILL_BOSS, "varek", 1)),
            quest("inverno", 2, new Reward(6, 0, "dragon_cloth", null, false),
                    on(ObjectiveType.KILL_WARRIOR, "sentinela", 6), on(ObjectiveType.BLOCK, "", 3)),
            quest("coracao_de_geada", 2, new Reward(10, 4, "geada", Region.SUBMARINO, false),
                    on(ObjectiveType.KILL_BOSS, "hrolf", 1)),
            quest("mare_sobe", 3, new Reward(6, 0, "andromeda_cloth", null, false),
                    on(ObjectiveType.KILL_WARRIOR, "guardiao", 6), on(ObjectiveType.CAST, "", 5)),
            quest("mare_viva", 3, new Reward(12, 5, "mare", Region.SUBMUNDO, false),
                    on(ObjectiveType.KILL_BOSS, "nerida", 1)),
            quest("nomes_esquecidos", 4, new Reward(8, 0, "", null, false),
                    on(ObjectiveType.KILL_WARRIOR, "sombra", 8), on(ObjectiveType.MEDITATE, "", 1)),
            quest("remador", 4, new Reward(14, 6, "eclipse", Region.ELISEOS, false),
                    on(ObjectiveType.KILL_BOSS, "remador", 1)),
            quest("jardim_imovel", 5, new Reward(10, 0, "", null, false),
                    on(ObjectiveType.KILL_WARRIOR, "vigia", 8), on(ObjectiveType.DODGE, "", 10)),
            quest("colecionador", 5, new Reward(30, 10, "firmamento", null, false),
                    on(ObjectiveType.KILL_BOSS, "aster", 1)));

    private QuestBook() {}

    private static Quest quest(String id, int chapter, Reward reward, Objective... objectives) {
        return new Quest(id, chapter, List.of(objectives), reward);
    }

    private static Objective on(ObjectiveType type, String target, int count) {
        return new Objective(type, target, count);
    }

    /** Índice da missão que pede a derrota do chefe. */
    public static int bossQuest(BossType boss) {
        for (int i = 0; i < QUESTS.size(); i++) {
            for (Objective o : QUESTS.get(i).objectives()) {
                if (o.type() == ObjectiveType.KILL_BOSS && o.target().equals(boss.id)) return i;
            }
        }
        return -1;
    }

    public static int maxObjectives() {
        return QUESTS.stream().mapToInt(q -> q.objectives().size()).max().orElse(0);
    }

    /**
     * Aplica um acontecimento à missão atual. Devolve true se o progresso mudou.
     * progress precisa ter pelo menos um espaço por objetivo.
     */
    public static boolean apply(int index, int[] progress, ObjectiveType type, String target, int amount) {
        if (index < 0 || index >= QUESTS.size()) return false;
        List<Objective> objectives = QUESTS.get(index).objectives();
        boolean changed = false;
        for (int i = 0; i < objectives.size(); i++) {
            Objective o = objectives.get(i);
            if (!o.accepts(type, target) || progress[i] >= o.count()) continue;
            progress[i] = Math.min(o.count(), progress[i] + amount);
            changed = true;
        }
        return changed;
    }

    public static boolean isComplete(int index, int[] progress) {
        if (index < 0 || index >= QUESTS.size()) return false;
        List<Objective> objectives = QUESTS.get(index).objectives();
        for (int i = 0; i < objectives.size(); i++) if (progress[i] < objectives.get(i).count()) return false;
        return true;
    }
}
