package com.cosmoawakening.client;

import com.cosmoawakening.ability.Technique;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** Textos traduzíveis usados pelo HUD e pelas telas. */
public final class ClientText {
    private ClientText() {}

    public static MutableComponent technique(Technique t) {
        return Component.translatableWithFallback("technique.cosmoawakening." + t.id, t.label);
    }

    public static MutableComponent screen(String key, Object... args) {
        return Component.translatable("screen.cosmoawakening." + key, args);
    }
}
