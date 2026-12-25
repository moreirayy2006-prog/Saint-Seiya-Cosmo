package com.cosmoawakening.quest;

import java.util.List;

public final class StarterQuests {
    public static final QuestDefinition FIRST_TRAINING = new QuestDefinition(
            "first_training",
            "O início do treinamento",
            "Aprenda a sentir a energia que existe dentro de você.",
            List.of("Derrote 5 criaturas hostis", "Alcance 20 pontos de Cosmo"),
            25,
            1
    );

    public static final QuestDefinition PEGASUS_TRIAL = new QuestDefinition(
            "pegasus_trial",
            "O teste de Pégaso",
            "Prove sua determinação para conquistar a Armadura de Pégaso.",
            List.of("Alcance o despertar II", "Obtenha um Token da Armadura de Pégaso"),
            50,
            1
    );

    private StarterQuests() {}
}
