package com.odder.loottabledisplay;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import java.util.HashMap;

public class SimRollProgress {
    public final SimRollData data;

    private int currentRoll;
    private final HashMap<ResourceLocation, Integer> counts = new HashMap<>();

    public SimRollProgress(SimRollData data) {
        this.data = data;
        this.currentRoll = 0;
    }

    public HashMap<ResourceLocation, Integer> getCounts() {
        return counts;
    }

    public int getCurrentRoll() {
        return currentRoll;
    }

    public boolean isFinished() {
        return currentRoll >= data.rolls;
    }

    public void runNext() {
        if (isFinished()) return;

        data.tables.forEach(lootTable -> {
            var rollResult = lootTable.getRandomItems(data.params);

            rollResult.forEach(loot -> {
                ResourceLocation loc = BuiltInRegistries.ITEM.getKey(loot.getItem());
                counts.putIfAbsent(loc, 0);
                counts.put(loc, counts.get(loc)+loot.getCount());
            });
        });

        currentRoll += 1;
    }
}
