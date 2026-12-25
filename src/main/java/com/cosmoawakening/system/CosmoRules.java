package com.cosmoawakening.system;

/** Regras numéricas do RPG. Não depende do Minecraft, para poder ser testado isoladamente. */
public final class CosmoRules {
    public static final int BASE_MAX_COSMO = 100;
    public static final int MAX_ATTRIBUTE = 20;
    public static final int MAX_AWAKENING = 8;
    public static final int BASE_MEDITATION_TICKS = 1200;
    public static final int REGEN_INTERVAL_TICKS = 80;
    /** Meditações concluídas necessárias para cada nível de despertar (índice 0 = nível I). */
    private static final int[] AWAKENING_THRESHOLDS = {1, 3, 4, 6, 10, 16, 24, 36};

    private CosmoRules() {}

    public static int clamp(int value, int min, int max) { return Math.max(min, Math.min(max, value)); }

    public static int maxCosmo(int control) { return BASE_MAX_COSMO + 5 * clamp(control, 0, MAX_ATTRIBUTE); }

    public static int regenAmount(int control) { return 1 + clamp(control, 0, MAX_ATTRIBUTE) / 5; }

    /** Cada ponto de Espírito encurta a meditação em 1,5% (até 30%). */
    public static int meditationTicks(int spirit) {
        return BASE_MEDITATION_TICKS - 18 * clamp(spirit, 0, MAX_ATTRIBUTE);
    }

    /** Cada ponto de Espírito aumenta o dano das técnicas em 2% (até 40%). */
    public static float techniqueDamage(float base, int spirit) {
        return base * (1.0F + 0.02F * clamp(spirit, 0, MAX_ATTRIBUTE));
    }

    public static int awakeningFor(int completedMeditations) {
        int level = 0;
        for (int needed : AWAKENING_THRESHOLDS) if (completedMeditations >= needed) level++;
        return level;
    }

    /** Meditações que faltam para o próximo nível; 0 no nível máximo. */
    public static int meditationsToNext(int completedMeditations) {
        for (int needed : AWAKENING_THRESHOLDS) if (completedMeditations < needed) return needed - completedMeditations;
        return 0;
    }

    /** O bônus da armadura só vale quando o despertar alcança o tier dela. */
    public static int effectiveClothTier(int wornTier, int awakening) {
        return awakening >= Math.max(1, wornTier) ? clamp(wornTier, 0, MAX_AWAKENING) : 0;
    }
}
