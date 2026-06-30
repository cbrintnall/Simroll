package com.odder.loottabledisplay;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.List;

public class SimRollData {
    public final int rolls;
    public final List<LootTable> tables;
    public final LootParams params;
    public final ServerPlayer initiator;

    public SimRollData(int rolls, List<LootTable> tables, LootParams params, ServerPlayer initiator) {
        this.rolls = rolls;
        this.tables = tables;
        this.params = params;
        this.initiator = initiator;
    }
}
