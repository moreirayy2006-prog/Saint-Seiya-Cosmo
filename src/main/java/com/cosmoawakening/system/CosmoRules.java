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

    public static final int DODGE_COST = 10;
    public static final int DODGE_COOLDOWN_TICKS = 20;
    public static final int DODGE_IFRAME_TICKS = 8;
    public static final int COMBO_WINDOW_TICKS = 40;
    public static final int MAX_COMBO = 5;
    public static final int GUARD_BREAK_TICKS = 60;

    /** Cada acerto seguido soma 5% de dano, até 20% no quinto. */
    public static float comboMultiplier(int combo) { return 1.0F + 0.05F * (clamp(combo, 1, MAX_COMBO) - 1); }

    /** Fração do dano frontal absorvida pela defesa: 60% base, até 80% com Resistência. */
    public static float guardReduction(int resistance) { return 0.6F + 0.01F * clamp(resistance, 0, MAX_ATTRIBUTE); }

    /** Cosmo gasto para segurar um golpe. */
    public static int guardCost(float damage) { return Math.max(2, (int) Math.ceil(damage * 1.5F)); }

    /** O atacante está no arco frontal (cerca de 150 graus) de quem defende. */
    public static boolean isFrontal(double lookX, double lookZ, double toAttackerX, double toAttackerZ) {
        double look = Math.sqrt(lookX * lookX + lookZ * lookZ);
        double to = Math.sqrt(toAttackerX * toAttackerX + toAttackerZ * toAttackerZ);
        if (look < 1.0E-6 || to < 1.0E-6) return true;
        return (lookX * toAttackerX + lookZ * toAttackerZ) / (look * to) >= 0.25;
    }

    // ---------------------------------------------------------------- nível do Cavaleiro

    public static final int MAX_LEVEL = 60;
    public static final int MONSTER_XP = 2;
    public static final int TRIAL_XP = 50;
    public static final int MEDITATION_XP = 10;

    /** XP total para estar no nível: o 2 pede 30 e cada nível seguinte pede 10 a mais que o anterior. */
    public static int xpForLevel(int level) {
        int l = clamp(level, 1, MAX_LEVEL);
        return 5 * (l - 1) * (l + 4);
    }

    public static int levelFor(int totalXp) {
        int level = 1;
        while (level < MAX_LEVEL && totalXp >= xpForLevel(level + 1)) level++;
        return level;
    }

    /** TP ganhos ao subir do nível from para o to: um a cada dois níveis. */
    public static int levelTrainingPoints(int from, int to) {
        return Math.max(0, clamp(to, 1, MAX_LEVEL) / 2 - clamp(from, 1, MAX_LEVEL) / 2);
    }

    /** Vida extra do nível: um coração a cada dez níveis. */
    public static int levelHealth(int level) { return 2 * (clamp(level, 1, MAX_LEVEL) / 10); }

    /** Cada nível acima do primeiro soma 1 ao Cosmo máximo. */
    public static int maxCosmo(int control, int level) { return maxCosmo(control) + clamp(level, 1, MAX_LEVEL) - 1; }

    public static int warriorXp(double health) { return Math.max(1, (int) Math.round(health / 4.0)); }

    public static int bossXp(int bossIndex) { return 150 + 100 * Math.max(0, bossIndex); }

    public static int questXp(int chapter) { return 100 + 50 * Math.max(0, chapter); }

    // ---------------------------------------------------------------- meditação e sentidos

    /** Meditações que ainda dão TP e despertar em cada dia de jogo (24000 ticks). */
    public static final int MEDITATION_REWARDS_PER_DAY = 3;

    public static final int SIXTH_SENSE = 6;
    public static final int SEVENTH_SENSE = 7;
    /** Oitavo Sentido. */
    public static final int ARAYASHIKI = 8;

    public static final int BURN_COST = 50;
    public static final int BURN_DURATION_TICKS = 200;
    public static final int BURN_COOLDOWN_TICKS = 1800;
    public static final float BURN_DAMAGE_MULTIPLIER = 1.35F;

    public static final float REBIRTH_HEALTH_FRACTION = 0.3F;
    public static final int REBIRTH_PROTECTION_TICKS = 60;
    public static final int UNDERWORLD_ARAYASHIKI_REGEN = 2;

    /** O Sexto Sentido (intuição) faz a esquiva recarregar antes e proteger por mais tempo. */
    public static int dodgeCooldownTicks(int awakening) { return awakening >= SIXTH_SENSE ? 15 : DODGE_COOLDOWN_TICKS; }

    public static int dodgeIframeTicks(int awakening) { return awakening >= SIXTH_SENSE ? 12 : DODGE_IFRAME_TICKS; }

    /**
     * Direção horizontal da esquiva a partir do yaw do jogador e das teclas de movimento.
     * forward positivo é para frente e strafe positivo é para a esquerda, como no Minecraft.
     * Sem tecla pressionada, a esquiva é para trás.
     */
    public static double[] dodgeDirection(float yawDegrees, float forward, float strafe) {
        double f = Float.isFinite(forward) ? Math.max(-1, Math.min(1, forward)) : 0;
        double s = Float.isFinite(strafe) ? Math.max(-1, Math.min(1, strafe)) : 0;
        if (Math.abs(f) < 0.01 && Math.abs(s) < 0.01) f = -1;
        double yaw = Math.toRadians(yawDegrees);
        double x = -Math.sin(yaw) * f + Math.cos(yaw) * s;
        double z = Math.cos(yaw) * f + Math.sin(yaw) * s;
        double length = Math.sqrt(x * x + z * z);
        return new double[]{x / length, z / length};
    }
}
