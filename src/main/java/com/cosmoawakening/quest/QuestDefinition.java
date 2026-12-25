package com.cosmoawakening.quest;

import java.util.List;

/** Modelo de dados simples para as missões. A camada de persistência/objetivos será expandida. */
public record QuestDefinition(String id, String title, String description, List<String> objectives,
                              int cosmoReward, int awakeningReward) {}
