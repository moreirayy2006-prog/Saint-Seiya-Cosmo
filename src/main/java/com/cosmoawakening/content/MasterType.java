package com.cosmoawakening.content;

/** Mestres originais: cada um mora numa região, treina um atributo e tem uma prova própria. */
public enum MasterType {
    BENTO("bento", "Mestre Bento", Region.SANTUARIO, Stat.STRENGTH, ObjectiveType.MELEE_HIT, 20),
    YRSA("yrsa", "Mestra Yrsa", Region.ASGARD, Stat.RESISTANCE, ObjectiveType.BLOCK, 5),
    ANSELMO("anselmo", "Mestre Anselmo", Region.SUBMARINO, Stat.CONTROL, ObjectiveType.CAST, 6),
    CELESTE("celeste", "Mestra Celeste", Region.SUBMUNDO, Stat.SPIRIT, ObjectiveType.MEDITATE, 1),
    ILAN("ilan", "Mestre Ilan", Region.ELISEOS, Stat.SPEED, ObjectiveType.DODGE, 8);

    public final String id;
    public final String label;
    public final Region region;
    public final Stat stat;
    public final ObjectiveType trial;
    public final int trialGoal;

    MasterType(String id, String label, Region region, Stat stat, ObjectiveType trial, int trialGoal) {
        this.id = id;
        this.label = label;
        this.region = region;
        this.stat = stat;
        this.trial = trial;
        this.trialGoal = trialGoal;
    }

    public static MasterType byIndex(int index) { return values()[Math.floorMod(index, values().length)]; }

    public static MasterType byId(String id) {
        for (MasterType m : values()) if (m.id.equals(id)) return m;
        return null;
    }

    public static MasterType forRegion(Region region) {
        for (MasterType m : values()) if (m.region == region) return m;
        return BENTO;
    }
}
