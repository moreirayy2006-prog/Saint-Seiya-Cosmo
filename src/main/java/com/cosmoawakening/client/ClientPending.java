package com.cosmoawakening.client;

import com.cosmoawakening.network.DialoguePacket;
import com.cosmoawakening.network.TravelMenuPacket;

/**
 * Telas pedidas pelo servidor, abertas no próximo tique do cliente. Não importa classes de cliente
 * do Minecraft, para os pacotes poderem referenciá-la também no servidor dedicado.
 */
public final class ClientPending {
    private static DialoguePacket dialogue;
    private static TravelMenuPacket travel;

    private ClientPending() {}

    public static void dialogue(DialoguePacket packet) { dialogue = packet; }
    public static void travel(TravelMenuPacket packet) { travel = packet; }

    public static DialoguePacket takeDialogue() {
        DialoguePacket packet = dialogue;
        dialogue = null;
        return packet;
    }

    public static TravelMenuPacket takeTravel() {
        TravelMenuPacket packet = travel;
        travel = null;
        return packet;
    }

    public static void clear() {
        dialogue = null;
        travel = null;
    }
}
