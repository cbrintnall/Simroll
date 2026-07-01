package com.odder.loottabledisplay;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.neoforged.fml.loading.FMLPaths;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class SimRollManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private int rollsPerTick = 1;

    private SimRollProgress progress;

    private static Path saveJsonToRoot(JsonObject data) {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
        String timestamp = now.format(formatter);
        String savePath = String.format("rolls/simrolls-result-%s.json", timestamp);

        Path rootDir = FMLPaths.GAMEDIR.get();
        Path targetFile = rootDir.resolve(savePath);

        try {

            if (targetFile.getParent() != null) {
                Files.createDirectories(targetFile.getParent());
            }

            try (FileWriter writer = new FileWriter(targetFile.toFile())) {
                GSON.toJson(data, writer);
            }

            return targetFile.toAbsolutePath();

        } catch (IOException e) {
            e.printStackTrace();
        }

        return null;
    }

    public boolean tryForceFinish() {
        if (this.progress != null) {
            this.progress.forceFinish();
            return true;
        }

        return false;
    }

    public void setRollsPerTick(int rollsPerTick) {
        this.rollsPerTick = Math.max(rollsPerTick, 1);
    }

    public float getProgress() {
        if (progress == null) return 0.0f;

        return ((float) progress.getCurrentRoll() / progress.data.rolls)*100.0f;
    }

    public boolean tryRun(SimRollData data) {
        if (progress != null) return false;

        progress = new SimRollProgress(data);

        return true;
    }

    public boolean tryCancel() {
        if (progress != null) {
            progress = null;
            return true;
        }
        return false;
    }

    public void tick() {
        if (progress != null) {
            for (int i = 0; i < Math.min(this.rollsPerTick, progress.data.rolls) && !progress.isFinished(); i++) {
                progress.runNext();
            }

            if (progress.isFinished()) {
                var output = new JsonObject();
                var results = progress.getResults();

                output.add("counts", GSON.toJsonTree(results.getCounts()).getAsJsonObject());
                output.add("tableCount", GSON.toJsonTree(results.getTableCounts()).getAsJsonObject());

                Path savePath = saveJsonToRoot(output);

                Component pathComponent = Component.literal(savePath.getFileName().toString())
                        .withStyle(Style.EMPTY
                                .withColor(0x55FF55)
                                .withUnderlined(true)
                                .withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_FILE, savePath.toString()))
                                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("Open in file explorer")))
                        );

                Component notification = Component.literal("Simroll finished, results saved to: ").append(pathComponent);
                progress.data.initiator.sendSystemMessage(notification);
                progress = null;
            }
        }
    }
}
