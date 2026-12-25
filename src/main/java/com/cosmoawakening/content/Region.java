package com.cosmoawakening.content;

/** Regiões que são dimensões próprias do mod. A ordem é usada na máscara de regiões liberadas. */
public enum Region {
    SANTUARIO("santuario", "Santuário"),
    ASGARD("asgard", "Asgard"),
    SUBMARINO("submarino", "Reino Submarino"),
    SUBMUNDO("submundo", "Mundo dos Mortos"),
    ELISEOS("eliseos", "Elíseos");

    public final String id;
    public final String label;

    Region(String id, String label) {
        this.id = id;
        this.label = label;
    }

    public int bit() { return 1 << ordinal(); }

    public static Region byId(String id) {
        for (Region r : values()) if (r.id.equals(id)) return r;
        return null;
    }
}
