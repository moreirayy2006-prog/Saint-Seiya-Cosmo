package com.cosmoawakening.client;

import com.cosmoawakening.network.CosmoSnapshot;

/**
 * Último estado recebido do servidor. Não importa classes de cliente do Minecraft,
 * então é seguro que o pacote o referencie também no servidor dedicado.
 */
public final class ClientCosmoState {
    private static CosmoSnapshot data = CosmoSnapshot.EMPTY;
    private static boolean received;

    private ClientCosmoState() {}

    public static void accept(CosmoSnapshot snapshot) { data = snapshot; received = true; }
    public static void clear() { data = CosmoSnapshot.EMPTY; received = false; }
    public static boolean hasData() { return received; }
    public static CosmoSnapshot data() { return data; }
}
