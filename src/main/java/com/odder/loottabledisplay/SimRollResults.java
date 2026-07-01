package com.odder.loottabledisplay;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class SimRollResults {
    private final HashMap<ResourceLocation, Integer> counts = new HashMap<>();
    private final HashMap<ResourceLocation, HashMap<ResourceLocation, Integer>> tableCounts = new HashMap<>();

    /**
     * @return a list sorted in descending order of the counted items
     */
    public HashMap<ResourceLocation, Integer> getCounts() {
        return this.counts.entrySet().stream()
                .sorted(Map.Entry.<ResourceLocation, Integer>comparingByValue().reversed())
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (oldValue, newValue) -> oldValue,
                        LinkedHashMap::new
                ));
    }

    public HashMap<ResourceLocation, HashMap<ResourceLocation, Integer>> getTableCounts() {
        return this.tableCounts;
    }

    public void count(LootTable table, ItemStack item) {
        ResourceLocation loc = BuiltInRegistries.ITEM.getKey(item.getItem());

        counts.putIfAbsent(loc, 0);
        counts.put(loc, counts.get(loc)+item.getCount());

        tableCounts.putIfAbsent(table.getLootTableId(), new HashMap<>());
        tableCounts.get(table.getLootTableId()).putIfAbsent(loc, 0);
        tableCounts.get(table.getLootTableId()).put(loc, tableCounts.get(table.getLootTableId()).get(loc) + item.getCount());
    }
}
