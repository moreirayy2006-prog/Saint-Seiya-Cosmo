package com.cosmoawakening.content;

import java.util.ArrayList;
import java.util.List;

/** Falas que o jogador pode escolher. O servidor calcula quais valem em cada momento. */
public enum DialogueOption {
    TRAIN, ACCEPT, ABANDON, LORE, BACK, BYE;

    public static final String HELLO = "hello", TRIAL = "trial", PROGRESS = "progress", RESTED = "rested",
            START = "start", STORY = "lore", BUSY = "busy";

    /**
     * Opções de cada tela. activeHere: a prova deste mestre está em andamento; activeElsewhere: outra prova
     * em andamento; doneToday: a prova deste mestre já foi concluída hoje.
     */
    public static List<DialogueOption> options(String node, boolean activeHere, boolean activeElsewhere, boolean doneToday) {
        List<DialogueOption> out = new ArrayList<>();
        switch (node) {
            case HELLO -> { out.add(TRAIN); out.add(LORE); }
            case TRIAL -> { if (!activeHere && !activeElsewhere && !doneToday) out.add(ACCEPT); out.add(BACK); }
            case PROGRESS, BUSY -> { out.add(ABANDON); out.add(BACK); }
            case RESTED, STORY -> out.add(BACK);
            default -> { }
        }
        out.add(BYE);
        return out;
    }

    /** Tela que se abre quando o jogador pede treino. */
    public static String trainingNode(boolean activeHere, boolean activeElsewhere, boolean doneToday) {
        if (activeHere) return PROGRESS;
        if (activeElsewhere) return BUSY;
        return doneToday ? RESTED : TRIAL;
    }
}
