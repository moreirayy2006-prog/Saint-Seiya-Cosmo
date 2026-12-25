package com.cosmoawakening.system;

import com.cosmoawakening.ability.Technique;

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
        System.out.println("CosmoRulesTest: " + checks + " verificações aprovadas");
    }

    private static void equal(int expected, int actual, String what) {
        check(expected == actual, what + ": esperado " + expected + ", obtido " + actual);
    }
    private static void check(boolean ok, String what) {
        checks++;
        if (!ok) throw new AssertionError(what);
    }
}
