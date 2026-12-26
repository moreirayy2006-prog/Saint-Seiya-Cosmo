package com.cosmoawakening.campaign;

import com.cosmoawakening.content.BossType;
import com.cosmoawakening.content.MasterType;
import com.cosmoawakening.content.Quest;
import com.cosmoawakening.content.Region;
import com.cosmoawakening.content.WarriorType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.Locale;

/** Nomes e textos traduzíveis da campanha. Usado no servidor (mensagens) e no cliente (telas). */
public final class CampaignText {
    private CampaignText() {}

    public static MutableComponent region(Region r) {
        return Component.translatableWithFallback("region.cosmoawakening." + r.id, r.label);
    }

    public static MutableComponent warrior(WarriorType w) {
        return Component.translatableWithFallback("warrior.cosmoawakening." + w.id, w.label);
    }

    public static MutableComponent boss(BossType b) {
        return Component.translatableWithFallback("boss.cosmoawakening." + b.id, b.label);
    }

    public static MutableComponent master(MasterType m) {
        return Component.translatableWithFallback("master.cosmoawakening." + m.id, m.label);
    }

    public static MutableComponent quest(Quest q) {
        return Component.translatable("quest.cosmoawakening." + q.id());
    }

    public static MutableComponent questDescription(Quest q) {
        return Component.translatable("quest.cosmoawakening." + q.id() + ".desc");
    }

    public static MutableComponent chapter(int chapter) {
        return Component.translatable("chapter.cosmoawakening." + chapter);
    }

    /** "Derrote Renegado (2/5)". */
    public static MutableComponent objective(Quest.Objective o, int progress) {
        Object subject = switch (o.type()) {
            case KILL_WARRIOR -> warrior(WarriorType.byId(o.target()));
            case KILL_BOSS -> boss(BossType.byId(o.target()));
            case TRAVEL -> region(Region.byId(o.target()));
            default -> o.count();
        };
        return Component.translatable("objective.cosmoawakening." + o.type().name().toLowerCase(Locale.ROOT), subject)
                .append(" (" + Math.min(progress, o.count()) + "/" + o.count() + ")");
    }
}
