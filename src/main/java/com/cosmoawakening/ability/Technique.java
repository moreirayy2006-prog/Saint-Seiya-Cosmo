package com.cosmoawakening.ability;

/** Dados das técnicas e posição na árvore. Sem dependência do Minecraft. */
public enum Technique {
    // A ordem é gravada no NBT (técnica selecionada): técnicas novas entram sempre no fim.
    METEOR("meteor", "Meteoro de Pégaso", "pegasus_cloth", 2, 5, 30, 100, Shape.AROUND, 4.5, 7.0F, null, 0, 0, 0x8FD3FF),
    DRAGON("dragon", "Cólera do Dragão", "dragon_cloth", 2, 5, 25, 80, Shape.FORWARD, 4.0, 9.0F, null, 1, 0, 0x5BE38A),
    NEBULA("nebula", "Corrente Nebulosa", "andromeda_cloth", 2, 5, 35, 140, Shape.AROUND, 6.0, 6.0F, null, 2, 0, 0xFF7AD9),
    PLASMA("plasma", "Cápsula do Poder", "", 5, 8, 45, 200, Shape.AROUND, 7.0, 12.0F, null, 3, 0, 0xFFE26B),
    DAWN_LANCE("dawn_lance", "Lança da Alvorada", "alvorada", 2, 4, 20, 60, Shape.LINE, 10.0, 8.0F, null, 4, 0, 0xFFB347),
    AEGIS("aegis", "Muralha de Cosmo", "", 4, 5, 30, 400, Shape.SELF, 0.0, 0.0F, "dragon", 1, 1, 0xB0E0FF),
    STAR_FALL("star_fall", "Queda Estelar", "", 3, 5, 30, 120, Shape.STARFALL, 3.0, 8.0F, "meteor", 0, 1, 0xFFF3B0),
    SILENCE("silence", "Círculo do Silêncio", "", 5, 6, 40, 300, Shape.FIELD, 5.0, 4.0F, "nebula", 2, 1, 0xC9A6FF),
    NOVA("nova", "Supernova", "", 7, 10, 80, 800, Shape.AROUND, 10.0, 18.0F, "plasma", 3, 1, 0xFF8A65),
    FROST_CROWN("frost_crown", "Coroa de Geada", "geada", 3, 6, 35, 160, Shape.AROUND, 5.0, 7.0F, "dawn_lance", 4, 1, 0xBFEFFF),
    TIDE_GRASP("tide_grasp", "Abraço da Maré", "mare", 4, 6, 35, 180, Shape.PULL, 9.0, 7.0F, "frost_crown", 4, 2, 0x3FC1C9),
    ECLIPSE_STEP("eclipse_step", "Passo do Eclipse", "eclipse", 5, 7, 30, 100, Shape.DASH, 8.0, 10.0F, "tide_grasp", 4, 3, 0x8A6BD1),
    FIRMAMENT_RAIN("firmament_rain", "Chuva do Firmamento", "firmamento", 6, 10, 60, 500, Shape.STARFALL, 8.0, 14.0F, "star_fall", 0, 2, 0x9FB4FF);

    /** Como a técnica escolhe os alvos. */
    public enum Shape { AROUND, FORWARD, LINE, STARFALL, FIELD, SELF, PULL, DASH }

    public final String id;
    public final String label;
    /** Conjunto exigido; vazio quando a técnica não exige armadura. */
    public final String setId;
    public final int awakening;
    public final int trainingCost;
    public final int cosmoCost;
    public final int cooldownTicks;
    public final Shape shape;
    public final double range;
    public final float damage;
    private final String prerequisiteId;
    public final int column;
    public final int row;
    public final int color;

    Technique(String id, String label, String setId, int awakening, int trainingCost, int cosmoCost, int cooldownTicks,
              Shape shape, double range, float damage, String prerequisiteId, int column, int row, int color) {
        this.id = id;
        this.label = label;
        this.setId = setId;
        this.awakening = awakening;
        this.trainingCost = trainingCost;
        this.cosmoCost = cosmoCost;
        this.cooldownTicks = cooldownTicks;
        this.shape = shape;
        this.range = range;
        this.damage = damage;
        this.prerequisiteId = prerequisiteId;
        this.column = column;
        this.row = row;
        this.color = color;
    }

    /** Técnica que precisa ser desbloqueada antes, ou null. */
    public Technique prerequisite() { return prerequisiteId == null ? null : byId(prerequisiteId); }

    public static Technique byId(String id) {
        for (Technique t : values()) if (t.id.equals(id)) return t;
        return null;
    }

    public static Technique byIndex(int index) { return values()[Math.floorMod(index, values().length)]; }

    /** Próxima técnica desbloqueada na máscara; sem nenhuma, avança uma posição. */
    public static Technique nextUnlocked(Technique current, int unlockedMask) {
        for (int step = 1; step <= values().length; step++) {
            Technique candidate = byIndex(current.ordinal() + step);
            if ((unlockedMask & 1 << candidate.ordinal()) != 0) return candidate;
        }
        return byIndex(current.ordinal() + 1);
    }
}
