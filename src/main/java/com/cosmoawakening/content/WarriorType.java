package com.cosmoawakening.content;

/** Inimigos comuns de cada região. */
public enum WarriorType {
    RENEGADO("renegado", "Renegado", Region.SANTUARIO, 24, 4, 0.27, 2),
    SENTINELA("sentinela", "Sentinela Boreal", Region.ASGARD, 32, 5, 0.25, 6),
    GUARDIAO("guardiao", "Guardião das Marés", Region.SUBMARINO, 36, 6, 0.26, 8),
    SOMBRA("sombra", "Sombra Errante", Region.SUBMUNDO, 40, 7, 0.30, 4),
    VIGIA("vigia", "Vigia do Jardim", Region.ELISEOS, 48, 8, 0.29, 10);

    public final String id;
    public final String label;
    public final Region region;
    public final double health;
    public final double damage;
    public final double speed;
    public final double armor;

    WarriorType(String id, String label, Region region, double health, double damage, double speed, double armor) {
        this.id = id;
        this.label = label;
        this.region = region;
        this.health = health;
        this.damage = damage;
        this.speed = speed;
        this.armor = armor;
    }

    /** Cor do Cosmo nos disparos. */
    public int color() {
        return switch (this) {
            case RENEGADO -> 0xC23A2B;
            case SENTINELA -> 0x9FD8F0;
            case GUARDIAO -> 0x2FC4B8;
            case SOMBRA -> 0x8E5BD9;
            case VIGIA -> 0xF2CF66;
        };
    }

    public static WarriorType byIndex(int index) { return values()[Math.floorMod(index, values().length)]; }

    public static WarriorType byId(String id) {
        for (WarriorType w : values()) if (w.id.equals(id)) return w;
        return null;
    }

    public static WarriorType forRegion(Region region) {
        for (WarriorType w : values()) if (w.region == region) return w;
        return RENEGADO;
    }
}
