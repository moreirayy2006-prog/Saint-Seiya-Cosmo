package com.cosmoawakening;

import com.cosmoawakening.registry.ModCreativeTabs;
import com.cosmoawakening.registry.ModItems;
import com.cosmoawakening.command.CosmoCommands;
import com.cosmoawakening.network.CosmoNetwork;
import com.cosmoawakening.system.CosmoCombat;
import com.cosmoawakening.system.CosmoEvents;
import com.cosmoawakening.system.CosmoNpcSystem;
import com.cosmoawakening.system.CosmoSetBonuses;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(CosmoAwakening.MOD_ID)
public class CosmoAwakening {
    public static final String MOD_ID = "cosmoawakening";

    public CosmoAwakening() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.ITEMS.register(modBus);
        ModCreativeTabs.TABS.register(modBus);
        CosmoNetwork.register();
        MinecraftForge.EVENT_BUS.register(new CosmoEvents());
        MinecraftForge.EVENT_BUS.register(new CosmoCombat());
        MinecraftForge.EVENT_BUS.register(new CosmoSetBonuses());
        MinecraftForge.EVENT_BUS.register(new CosmoNpcSystem());
        MinecraftForge.EVENT_BUS.register(new CosmoCommands());
    }
}
