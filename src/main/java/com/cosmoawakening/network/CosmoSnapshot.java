package com.cosmoawakening.network;

/** Fotografia do estado exibido no HUD. Sem dependência do Minecraft. */
public record CosmoSnapshot(int cosmo, int maxCosmo, int awakening, int trainingPoints,
                            int meditationTicks, int meditationGoal, int technique,
                            boolean techniqueUnlocked, int cooldownTicks) {
    public static final CosmoSnapshot EMPTY = new CosmoSnapshot(0, 100, 0, 0, 0, 0, 0, false, 0);
}
