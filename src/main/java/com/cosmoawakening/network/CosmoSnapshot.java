package com.cosmoawakening.network;

/** Fotografia do estado exibido no HUD e nas telas. Sem dependência do Minecraft. */
public record CosmoSnapshot(int cosmo, int maxCosmo, int awakening, int trainingPoints,
                            int meditationTicks, int meditationGoal, int technique,
                            boolean techniqueUnlocked, int cooldownTicks, int unlockedMask,
                            int strength, int resistance, int speed, int control, int spirit,
                            int combo, boolean guarding,
                            int quest, int questFirst, int questSecond, int regions, int trial, int trialProgress,
                            int level, int levelXp, int levelXpSize, int burnTicks, boolean rebirthReady) {
    public static final CosmoSnapshot EMPTY = new CosmoSnapshot(0, 100, 0, 0, 0, 0, 0, false, 0, 0, 0, 0, 0, 0, 0,
            0, false, 0, 0, 0, 0, -1, 0, 1, 0, 30, 0, false);

    public boolean isUnlocked(int techniqueIndex) { return (unlockedMask & 1 << techniqueIndex) != 0; }

    /** Progresso do objetivo da missão pelo índice. */
    public int questProgress(int index) { return index == 0 ? questFirst : questSecond; }

    /** Valor do atributo pelo índice do enum Stat. */
    public int stat(int index) {
        return switch (index) { case 0 -> strength; case 1 -> resistance; case 2 -> speed; case 3 -> control; default -> spirit; };
    }
}
