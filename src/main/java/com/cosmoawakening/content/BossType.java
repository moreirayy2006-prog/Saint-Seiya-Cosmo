package com.cosmoawakening.content;

/** Chefes originais, um por região. Os ataques ficam disponíveis conforme a fase. */
public enum BossType {
    VAREK("varek", "Varek, o Renegado", Region.SANTUARIO, 200, 8, 0xE0662F, Attack.CHARGE, Attack.SHOCKWAVE),
    HROLF("hrolf", "Hrolf, Coração de Geada", Region.ASGARD, 280, 10, 0x9FE0FF, Attack.SHOCKWAVE, Attack.VOLLEY),
    NERIDA("nerida", "Nerida, a Maré Viva", Region.SUBMARINO, 360, 11, 0x2FC4B8, Attack.PULL, Attack.VOLLEY),
    REMADOR("remador", "O Remador sem Nome", Region.SUBMUNDO, 440, 12, 0x8E5BD9, Attack.CHARGE, Attack.STARFALL),
    ASTER("aster", "Aster, o Colecionador de Estrelas", Region.ELISEOS, 560, 14, 0xFFE27A, Attack.STARFALL, Attack.VOLLEY);

    /** Todos os ataques são anunciados com partículas antes de acertar. */
    public enum Attack { CHARGE, SHOCKWAVE, VOLLEY, PULL, STARFALL, SUMMON }

    public final String id;
    public final String label;
    public final Region region;
    public final double health;
    public final double damage;
    public final int color;
    private final Attack first;
    private final Attack second;

    BossType(String id, String label, Region region, double health, double damage, int color, Attack first, Attack second) {
        this.id = id;
        this.label = label;
        this.region = region;
        this.health = health;
        this.damage = damage;
        this.color = color;
        this.first = first;
        this.second = second;
    }

    /** Fase 1 acima de 66% de vida, fase 2 acima de 33%, fase 3 abaixo disso. */
    public static int phaseFor(float healthFraction) {
        return healthFraction > 0.66F ? 1 : healthFraction > 0.33F ? 2 : 3;
    }

    /** Ataques da fase: a primeira usa um, a segunda dois e a terceira também chama reforços. */
    public Attack[] attacks(int phase) {
        if (phase <= 1) return new Attack[]{first};
        if (phase == 2) return new Attack[]{first, second};
        return new Attack[]{first, second, Attack.SUMMON};
    }

    public static BossType byIndex(int index) { return values()[Math.floorMod(index, values().length)]; }

    public static BossType byId(String id) {
        for (BossType b : values()) if (b.id.equals(id)) return b;
        return null;
    }

    public static BossType forRegion(Region region) {
        for (BossType b : values()) if (b.region == region) return b;
        return VAREK;
    }
}
