package com.cosmoawakening.registry;

import com.cosmoawakening.CosmoAwakening;
import com.cosmoawakening.content.ArmorLine;
import net.minecraft.world.item.Item;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CosmoAwakening.MOD_ID);

    public static final RegistryObject<CreativeModeTab> COSMO_TAB = TABS.register("cosmo_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.cosmoawakening.cosmo_tab"))
                    .icon(() -> new ItemStack(ModItems.COSMO_SHARD.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.COSMO_SHARD.get());
                        output.accept(ModItems.PEGASUS_CLOTH_TOKEN.get());
                        output.accept(ModItems.COSMO_FOCUS.get());
                        output.accept(ModItems.ASTROLABE.get());
                        output.accept(ModItems.CHALLENGE_SEAL.get());
                        for (ArmorLine line : ArmorLine.values()) {
                            for (RegistryObject<Item> piece : ModItems.ARMOR_SETS.get(line.id)) output.accept(piece.get());
                        }
                        output.accept(ModItems.DRAGON_CLOTH.get()); output.accept(ModItems.CYGNUS_CLOTH.get());
                        output.accept(ModItems.ANDROMEDA_CLOTH.get()); output.accept(ModItems.PHOENIX_CLOTH.get());
                        output.accept(ModItems.UNICORN_CLOTH.get()); output.accept(ModItems.LIONET_CLOTH.get());
                        output.accept(ModItems.ARIES_CLOTH.get()); output.accept(ModItems.TAURUS_CLOTH.get());
                        output.accept(ModItems.GEMINI_CLOTH.get()); output.accept(ModItems.CANCER_CLOTH.get());
                        output.accept(ModItems.LEO_CLOTH.get()); output.accept(ModItems.VIRGO_CLOTH.get());
                        output.accept(ModItems.LIBRA_CLOTH.get()); output.accept(ModItems.SCORPIO_CLOTH.get());
                        output.accept(ModItems.SAGITTARIUS_CLOTH.get()); output.accept(ModItems.CAPRICORN_CLOTH.get());
                        output.accept(ModItems.AQUARIUS_CLOTH.get()); output.accept(ModItems.PISCES_CLOTH.get());
                        output.accept(ModItems.GOD_ROBE.get()); output.accept(ModItems.MARINER_SCALE.get());
                        output.accept(ModItems.SURPLICE.get()); output.accept(ModItems.GOD_CLOTH.get()); output.accept(ModItems.ATHENA_ARMOR.get());
                    })
                    .build());

    private ModCreativeTabs() {}
}
