package com.odder.loottabledisplay;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import java.util.HashMap;
import java.util.List;

public class SimRollData {
    public final int rolls;
    public final List<LootTable> tables;
    public final ServerPlayer initiator;

    private final HashMap<LootTable, LootParams> lootParamsCache = new HashMap<>();

    public SimRollData(int rolls, List<LootTable> tables, ServerPlayer initiator) {
        this.rolls = rolls;
        this.tables = tables;
        this.initiator = initiator;
    }

    public LootParams getParamsForTable(LootTable table) {
        if (lootParamsCache.containsKey(table)) {
            return lootParamsCache.get(table);
        }

        LootContextParamSet set = table.getParamSet();
        LootParams.Builder builder = new LootParams.Builder(initiator.serverLevel());
        LootParams params;

        if (set == LootContextParamSets.ENTITY) {
            // Most these params were required by Mowzies mobs.. why?
            builder.withOptionalParameter(LootContextParams.THIS_ENTITY, initiator)
                    .withOptionalParameter(LootContextParams.DAMAGE_SOURCE, initiator.damageSources().generic())
                    .withOptionalParameter(LootContextParams.EXPLOSION_RADIUS, 0.0f)
                    .withOptionalParameter(LootContextParams.BLOCK_ENTITY, null)
                    .withOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, initiator)
                    .withOptionalParameter(LootContextParams.ATTACKING_ENTITY, initiator)
                    .withOptionalParameter(LootContextParams.TOOL, initiator.getMainHandItem())
                    .withOptionalParameter(LootContextParams.THIS_ENTITY, initiator) // This is likely wrong, and there isn't a good way to get this information (sources from mowzies mobs Frostmaw)
                    .withOptionalParameter(LootContextParams.BLOCK_STATE, null)
                    .withOptionalParameter(LootContextParams.LAST_DAMAGE_PLAYER, initiator)
                    .withOptionalParameter(LootContextParams.ORIGIN, initiator.position());

            params = builder.create(LootContextParamSets.ENTITY);
        }
        else if (set == LootContextParamSets.BLOCK) {
            builder.withOptionalParameter(LootContextParams.ORIGIN, initiator.position());
            params = builder.create(LootContextParamSets.BLOCK);
        }
        else if (set == LootContextParamSets.FISHING) {
            builder.withOptionalParameter(LootContextParams.THIS_ENTITY, initiator)
                    .withOptionalParameter(LootContextParams.ORIGIN, initiator.position());

            params = builder.create(LootContextParamSets.FISHING);
        }
        else if (set == LootContextParamSets.GIFT) {
            params = builder.create(LootContextParamSets.GIFT);
        } else {
            LootTableDisplay.LOGGER.info("Loot parameter creation fell through, set was: {}.", set.toString());

            if (set.getRequired().size() > 1) {
                LootTableDisplay.LOGGER.error("Returning null loot parameter, we can't supply necessary information.");
                return null;
            }

            params = builder.withOptionalParameter(LootContextParams.ORIGIN, initiator.position()).create(set);
        }

        lootParamsCache.putIfAbsent(table, params);

        return params;
    }
}
