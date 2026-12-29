package com.cosmoawakening.system;

import com.cosmoawakening.ability.Technique;
import com.cosmoawakening.content.ArmorLine;

/** Testes das regras puras, executados pela tarefa Gradle coreTest. */
public final class CosmoRulesTest {
    private static int checks;

    public static void main(String[] args) {
        equal(100, CosmoRules.maxCosmo(0), "cosmo base");
        equal(200, CosmoRules.maxCosmo(20), "cosmo máximo");
        equal(200, CosmoRules.maxCosmo(99), "controle limitado");
        equal(1, CosmoRules.regenAmount(0), "regen base");
        equal(5, CosmoRules.regenAmount(20), "regen máxima");
        equal(1200, CosmoRules.meditationTicks(0), "meditação base");
        equal(840, CosmoRules.meditationTicks(20), "meditação mínima");
        equal(14, Math.round(CosmoRules.techniqueDamage(10, 20)), "dano com espírito");

        int[][] levels = {{0, 0}, {1, 1}, {2, 1}, {3, 2}, {4, 3}, {6, 4}, {10, 5}, {16, 6}, {24, 7}, {35, 7}, {36, 8}, {500, 8}};
        for (int[] l : levels) equal(l[1], CosmoRules.awakeningFor(l[0]), "despertar com " + l[0]);
        equal(1, CosmoRules.meditationsToNext(0), "falta para I");
        equal(0, CosmoRules.meditationsToNext(36), "nível máximo");

        equal(0, CosmoRules.effectiveClothTier(5, 4), "armadura acima do despertar");
        equal(5, CosmoRules.effectiveClothTier(5, 5), "armadura liberada");
        equal(0, CosmoRules.effectiveClothTier(1, 0), "sem despertar");

        for (Technique t : Technique.values()) {
            check(Technique.byId(t.id) == t, "busca por id " + t.id);
            check(t.cosmoCost > 0 && t.cosmoCost <= CosmoRules.BASE_MAX_COSMO, "custo alcançável " + t.id);
            check(t.cooldownTicks > 0, "recarga " + t.id);
        }
        check(Technique.byId("x") == null, "id inexistente");
        check(Technique.byIndex(Technique.values().length) == Technique.METEOR, "ciclo de técnicas");
        combat();
        tree();
        armorLines();
        levels();
        senses();
        System.out.println("CosmoRulesTest: " + checks + " verificações aprovadas");
    }

    private static void combat() {
        near(1.0F, CosmoRules.comboMultiplier(1), "primeiro golpe");
        near(1.2F, CosmoRules.comboMultiplier(5), "combo máximo");
        near(1.2F, CosmoRules.comboMultiplier(99), "combo limitado");
        near(0.6F, CosmoRules.guardReduction(0), "defesa base");
        near(0.8F, CosmoRules.guardReduction(50), "defesa máxima");
        equal(2, CosmoRules.guardCost(0.5F), "custo mínimo da defesa");
        equal(15, CosmoRules.guardCost(10), "custo da defesa");
        check(CosmoRules.isFrontal(0, 1, 0, 5), "atacante à frente");
        check(!CosmoRules.isFrontal(0, 1, 0, -5), "atacante atrás");
        check(!CosmoRules.isFrontal(0, 1, 5, 0), "atacante de lado");
        direction(0, 1, 0, 0, 1, "frente olhando para o sul");
        direction(0, 0, 1, 1, 0, "esquerda olhando para o sul");
        direction(90, 1, 0, -1, 0, "frente olhando para o oeste");
        direction(0, 0, 0, 0, -1, "sem tecla vai para trás");
        direction(0, Float.NaN, Float.POSITIVE_INFINITY, 0, -1, "entrada inválida vai para trás");
    }

    /** A árvore precisa ser desbloqueável: sem ciclos, sem sobreposição e dentro da grade da tela. */
    private static void tree() {
        java.util.Set<Integer> cells = new java.util.HashSet<>();
        check(Technique.values().length <= 31, "máscara de desbloqueio cabe num int");
        for (Technique t : Technique.values()) {
            check(cells.add(t.column * 100 + t.row), "célula livre para " + t.id);
            check(t.column >= 0 && t.column < 5 && t.row >= 0 && t.row < 4, "dentro da grade " + t.id);
            Technique before = t.prerequisite();
            if (before != null) check(before.row < t.row && before.column == t.column, "pré-requisito acima de " + t.id);
            check(t.awakening >= 1 && t.awakening <= CosmoRules.MAX_AWAKENING, "despertar alcançável " + t.id);
            check(t.shape == Technique.Shape.SELF || t.damage > 0, "dano " + t.id);
        }
        check(Technique.nextUnlocked(Technique.METEOR, 1 << Technique.NOVA.ordinal()) == Technique.NOVA, "pula bloqueadas");
        check(Technique.nextUnlocked(Technique.METEOR, 0) == Technique.DRAGON, "sem desbloqueio avança uma");
    }

    /** Toda técnica com armadura precisa apontar para um conjunto que existe. */
    private static void armorLines() {
        java.util.Set<String> sets = new java.util.HashSet<>(java.util.List.of("pegasus_cloth", "dragon_cloth", "andromeda_cloth"));
        for (ArmorLine line : ArmorLine.values()) {
            sets.add(line.id);
            check(ArmorLine.byId(line.id) == line, "busca da linha " + line.id);
            check(line.tier >= 1 && line.tier <= CosmoRules.MAX_AWAKENING, "tier da linha " + line.id);
        }
        for (Technique t : Technique.values()) check(t.setId.isEmpty() || sets.contains(t.setId), "conjunto de " + t.id);
    }

    /** Curva de nível: cada nível pede 10 de XP a mais que o anterior, com teto. */
    private static void levels() {
        equal(0, CosmoRules.xpForLevel(1), "XP do nível 1");
        equal(30, CosmoRules.xpForLevel(2), "XP do nível 2");
        equal(70, CosmoRules.xpForLevel(3), "XP do nível 3");
        equal(630, CosmoRules.xpForLevel(10), "XP do nível 10");
        equal(18880, CosmoRules.xpForLevel(CosmoRules.MAX_LEVEL), "XP do nível máximo");
        equal(18880, CosmoRules.xpForLevel(CosmoRules.MAX_LEVEL + 5), "não há nível acima do teto");
        for (int level = 1; level < CosmoRules.MAX_LEVEL; level++) {
            int start = CosmoRules.xpForLevel(level);
            int next = CosmoRules.xpForLevel(level + 1);
            equal(30 + 10 * (level - 1), next - start, "tamanho do nível " + level);
            equal(level, CosmoRules.levelFor(start), "primeiro XP do nível " + level);
            equal(level, CosmoRules.levelFor(next - 1), "último XP do nível " + level);
        }
        equal(1, CosmoRules.levelFor(-5), "XP negativo");
        equal(CosmoRules.MAX_LEVEL, CosmoRules.levelFor(Integer.MAX_VALUE), "XP sem limite");

        int points = 0;
        for (int level = 1; level < CosmoRules.MAX_LEVEL; level++) {
            points += CosmoRules.levelTrainingPoints(level, level + 1);
        }
        equal(30, points, "TP somando nível a nível");
        equal(30, CosmoRules.levelTrainingPoints(1, CosmoRules.MAX_LEVEL), "TP de uma vez só");
        equal(0, CosmoRules.levelTrainingPoints(10, 5), "nunca tira TP");

        equal(0, CosmoRules.levelHealth(9), "vida antes do nível 10");
        equal(2, CosmoRules.levelHealth(10), "vida no nível 10");
        equal(12, CosmoRules.levelHealth(CosmoRules.MAX_LEVEL), "vida no nível máximo");
        equal(100, CosmoRules.maxCosmo(0, 1), "Cosmo no nível 1");
        equal(109, CosmoRules.maxCosmo(0, 10), "Cosmo no nível 10");
        equal(259, CosmoRules.maxCosmo(CosmoRules.MAX_ATTRIBUTE, CosmoRules.MAX_LEVEL), "Cosmo no máximo");

        equal(13, CosmoRules.warriorXp(50), "XP de guerreiro");
        equal(1, CosmoRules.warriorXp(0), "XP mínimo de guerreiro");
        equal(150, CosmoRules.bossXp(0), "XP do primeiro chefe");
        equal(550, CosmoRules.bossXp(4), "XP do quinto chefe");
        equal(100, CosmoRules.questXp(0), "XP do prólogo");
        equal(350, CosmoRules.questXp(5), "XP do capítulo 5");
    }

    private static void senses() {
        equal(CosmoRules.DODGE_COOLDOWN_TICKS, CosmoRules.dodgeCooldownTicks(5), "recarga antes do Sexto Sentido");
        equal(CosmoRules.DODGE_IFRAME_TICKS, CosmoRules.dodgeIframeTicks(5), "proteção antes do Sexto Sentido");
        equal(15, CosmoRules.dodgeCooldownTicks(CosmoRules.SIXTH_SENSE), "recarga com o Sexto Sentido");
        equal(12, CosmoRules.dodgeIframeTicks(CosmoRules.SIXTH_SENSE), "proteção com o Sexto Sentido");
        check(CosmoRules.dodgeIframeTicks(CosmoRules.MAX_AWAKENING) < CosmoRules.dodgeCooldownTicks(CosmoRules.MAX_AWAKENING),
                "a esquiva nunca protege sem parar");
        check(CosmoRules.SIXTH_SENSE < CosmoRules.SEVENTH_SENSE && CosmoRules.SEVENTH_SENSE < CosmoRules.ARAYASHIKI
                && CosmoRules.ARAYASHIKI == CosmoRules.MAX_AWAKENING, "ordem dos sentidos");
        check(CosmoRules.BURN_COST <= CosmoRules.BASE_MAX_COSMO, "queimar o Cosmo é alcançável");
        check(CosmoRules.BURN_DURATION_TICKS < CosmoRules.BURN_COOLDOWN_TICKS, "a recarga é maior que a duração");
        check(CosmoRules.BURN_DAMAGE_MULTIPLIER > 1.0F, "queimar aumenta o dano");
        check(CosmoRules.REBIRTH_HEALTH_FRACTION > 0.0F && CosmoRules.REBIRTH_HEALTH_FRACTION < 1.0F,
                "o Arayashiki devolve parte da vida");
        check(CosmoRules.MEDITATION_REWARDS_PER_DAY >= 1, "há recompensa diária de meditação");
    }

    private static void near(float expected, float actual, String what) {
        check(Math.abs(expected - actual) < 1.0E-4F, what + ": esperado " + expected + ", obtido " + actual);
    }

    private static void direction(float yaw, float forward, float strafe, double x, double z, String what) {
        double[] d = CosmoRules.dodgeDirection(yaw, forward, strafe);
        check(Math.abs(d[0] - x) < 1.0E-6 && Math.abs(d[1] - z) < 1.0E-6, what + ": " + d[0] + ", " + d[1]);
    }

    private static void equal(int expected, int actual, String what) {
        check(expected == actual, what + ": esperado " + expected + ", obtido " + actual);
    }
    private static void check(boolean ok, String what) {
        checks++;
        if (!ok) throw new AssertionError(what);
    }
}
