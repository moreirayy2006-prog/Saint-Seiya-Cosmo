package com.cosmoawakening.content;

/** Armaduras originais do mod, com modelo 3D próprio. O id também identifica o conjunto e a textura. */
public enum ArmorLine {
    ALVORADA("alvorada", "da Alvorada", 2),
    GEADA("geada", "da Geada", 3),
    MARE("mare", "da Maré", 5),
    ECLIPSE("eclipse", "do Eclipse", 6),
    FIRMAMENTO("firmamento", "do Firmamento", 7);

    public final String id;
    public final String label;
    /** Também é o despertar necessário para o bônus do conjunto. */
    public final int tier;

    ArmorLine(String id, String label, int tier) {
        this.id = id;
        this.label = label;
        this.tier = tier;
    }

    public static ArmorLine byId(String id) {
        for (ArmorLine line : values()) if (line.id.equals(id)) return line;
        return null;
    }
}
