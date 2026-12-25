package com.cosmoawakening.content;

/** Atributos treináveis. A ordem é usada nos pacotes de rede. */
public enum Stat {
    STRENGTH("strength", "Força"),
    RESISTANCE("resistance", "Resistência"),
    SPEED("speed", "Velocidade"),
    CONTROL("control", "Controle de Cosmo"),
    SPIRIT("spirit", "Espírito");

    public final String id;
    public final String label;

    Stat(String id, String label) {
        this.id = id;
        this.label = label;
    }

    public static Stat byId(String id) {
        for (Stat s : values()) if (s.id.equals(id)) return s;
        return null;
    }
}
