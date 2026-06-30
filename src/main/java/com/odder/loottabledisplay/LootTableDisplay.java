package com.odder.loottabledisplay;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.common.NeoForge;

@Mod(LootTableDisplay.MODID)
public class LootTableDisplay {
    public static final String MODID = "loottabledisplay";

    public LootTableDisplay(IEventBus modEventBus, ModContainer modContainer) {
        NeoForge.EVENT_BUS.addListener(Command::onRegisterCommands);
    }
}
