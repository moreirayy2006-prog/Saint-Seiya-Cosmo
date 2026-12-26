package com.cosmoawakening.campaign;

import com.cosmoawakening.content.DialogueOption;
import com.cosmoawakening.content.MasterType;
import com.cosmoawakening.entity.MasterEntity;
import com.cosmoawakening.network.CosmoNetwork;
import com.cosmoawakening.network.DialoguePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/** Conversas com os mestres. O servidor decide o que cada opção faz e quais podem ser escolhidas. */
public final class MasterDialogue {
    private static final double MAX_DISTANCE = 8.0;

    private MasterDialogue() {}

    public static void open(ServerPlayer player, MasterEntity master) { send(player, master, DialogueOption.HELLO); }

    public static void choose(ServerPlayer player, int entityId, int optionIndex) {
        Entity entity = player.level().getEntity(entityId);
        if (!(entity instanceof MasterEntity master) || !master.isAlive()
                || player.distanceToSqr(master) > MAX_DISTANCE * MAX_DISTANCE) return;
        DialogueOption[] all = DialogueOption.values();
        if (optionIndex < 0 || optionIndex >= all.length) return;
        MasterType type = master.master();
        MasterType active = MasterTrials.active(player);
        boolean here = active == type;
        boolean elsewhere = active != null && !here;
        boolean done = MasterTrials.doneToday(player, type);
        switch (all[optionIndex]) {
            case TRAIN -> send(player, master, DialogueOption.trainingNode(here, elsewhere, done));
            case LORE -> send(player, master, DialogueOption.STORY);
            case ACCEPT -> {
                if (active == null && !done) {
                    MasterTrials.start(player, type);
                    send(player, master, DialogueOption.START);
                } else {
                    send(player, master, DialogueOption.trainingNode(here, elsewhere, done));
                }
            }
            case ABANDON -> {
                MasterTrials.abandon(player);
                send(player, master, DialogueOption.HELLO);
            }
            case BACK -> send(player, master, DialogueOption.HELLO);
            case BYE -> { }
        }
    }

    private static void send(ServerPlayer player, MasterEntity master, String node) {
        MasterType type = master.master();
        MasterType active = MasterTrials.active(player);
        int[] options = DialogueOption.options(node, active == type, active != null && active != type,
                        MasterTrials.doneToday(player, type)).stream()
                .mapToInt(Enum::ordinal).toArray();
        CosmoNetwork.send(player, new DialoguePacket(master.getId(), type.ordinal(), node, options,
                active == null ? type.ordinal() : active.ordinal(), MasterTrials.progress(player)));
    }
}
