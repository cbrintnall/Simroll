package com.odder.loottabledisplay;

public class SimRollProgress {
    public final SimRollData data;

    private int currentRoll;
    private final SimRollResults results;

    public SimRollProgress(SimRollData data) {
        this.data = data;
        this.currentRoll = 0;
        this.results = new SimRollResults();
    }

    public void forceFinish() {
        this.currentRoll = data.rolls+1;
    }

    public int getCurrentRoll() {
        return currentRoll;
    }

    public SimRollResults getResults() {
        return this.results;
    }

    public boolean isFinished() {
        return currentRoll >= data.rolls;
    }

    public void runNext() {
        if (isFinished()) return;

        data.tables.forEach(lootTable -> {
            var params = data.getParamsForTable(lootTable);

            if (params == null) {
                LootTableDisplay.LOGGER.info("Loot context parameters were null -- skipping table {}", lootTable.getLootTableId());
                return;
            }

            var rollResult = lootTable.getRandomItems(params);

            rollResult.forEach(loot -> {
                this.results.count(lootTable, loot);
            });
        });

        currentRoll += 1;
    }
}
