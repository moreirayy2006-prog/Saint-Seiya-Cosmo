package com.cosmoawakening.content;

import java.util.List;

/** Missão da campanha. target vazio aceita qualquer alvo do tipo. */
public record Quest(String id, int chapter, List<Objective> objectives, Reward reward) {
    public record Objective(ObjectiveType type, String target, int count) {
        public boolean accepts(ObjectiveType event, String eventTarget) {
            return type == event && (target.isEmpty() || target.equals(eventTarget));
        }
    }

    /**
     * training: meditações equivalentes somadas ao despertar. armorSet: conjunto entregue, ou vazio.
     * unlock: região liberada, ou null.
     */
    public record Reward(int trainingPoints, int training, String armorSet, Region unlock, boolean astrolabe) {}
}
