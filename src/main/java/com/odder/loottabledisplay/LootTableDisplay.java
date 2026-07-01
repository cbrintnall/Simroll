package com.odder.loottabledisplay;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(LootTableDisplay.MODID)
public class LootTableDisplay {
    public static final String MODID = "loottabledisplay";
    public static final Logger LOGGER = LogManager.getLogger();

    public static SimRollManager MANAGER = new SimRollManager();

    public LootTableDisplay(IEventBus modEventBus, ModContainer modContainer) {
        NeoForge.EVENT_BUS.addListener(Command::onRegisterCommands);
        NeoForge.EVENT_BUS.addListener(LootTableDisplay::serverTick);
    }

    private static void serverTick(ServerTickEvent.Post ev) {
        MANAGER.tick();
    }
}
