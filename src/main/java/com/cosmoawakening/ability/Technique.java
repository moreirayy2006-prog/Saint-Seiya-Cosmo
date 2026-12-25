package com.cosmoawakening.ability;

/** Dados das técnicas. Sem dependência do Minecraft. */
public enum Technique {
    METEOR("meteor", "Meteoro de Pégaso", "pegasus_cloth", 2, 5, 30, 100),
    DRAGON("dragon", "Cólera do Dragão", "dragon_cloth", 2, 5, 25, 80),
    NEBULA("nebula", "Corrente Nebulosa", "andromeda_cloth", 2, 5, 35, 140),
    PLASMA("plasma", "Cápsula do Poder", "", 5, 8, 45, 200);

    public final String id;
    public final String label;
    /** Conjunto exigido; vazio quando a técnica não exige armadura. */
    public final String setId;
    public final int awakening;
    public final int trainingCost;
    public final int cosmoCost;
    public final int cooldownTicks;

    Technique(String id, String label, String setId, int awakening, int trainingCost, int cosmoCost, int cooldownTicks) {
        this.id = id;
        this.label = label;
        this.setId = setId;
        this.awakening = awakening;
        this.trainingCost = trainingCost;
        this.cosmoCost = cosmoCost;
        this.cooldownTicks = cooldownTicks;
    }

    public static Technique byId(String id) {
        for (Technique t : values()) if (t.id.equals(id)) return t;
        return null;
    }

    public static Technique byIndex(int index) { return values()[Math.floorMod(index, values().length)]; }
}
