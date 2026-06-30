package com.odder.loottabledisplay;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Command {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        dispatcher.register(
            Commands.literal("simroll")
                .requires(source -> source.hasPermission(2))
                    .then(Commands.argument("table", StringArgumentType.string())
                            .suggests((ctx, builder) -> {
                                var tables = ctx.getSource()
                                        .getServer()
                                        .reloadableRegistries()
                                        .getKeys(Registries.LOOT_TABLE);

                                return SharedSuggestionProvider.suggestResource(tables, builder);
                            })
                            .then(Commands.argument("rolls", IntegerArgumentType.integer(1, 10000))
                            .executes(Command::executeRolls))
                    )
        );
    }

    private static int executeRolls(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();

        var table = context.getArgument("table", String.class);
        var registries = source
                .getServer()
                .reloadableRegistries();
        var matchingTables = registries
                .getKeys(Registries.LOOT_TABLE)
                .stream()
                .filter(loc -> loc.toString().matches(table));
        var rolls = IntegerArgumentType.getInteger(context, "rolls");

        List<LootTable> validTables = matchingTables
                .map(resourceLocation -> registries.getLootTable(ResourceKey.create(Registries.LOOT_TABLE, resourceLocation)))
                .filter(lootTable -> lootTable != LootTable.EMPTY)
                .toList();

        LootParams params = new LootParams.Builder(source.getLevel())
                .withOptionalParameter(LootContextParams.ORIGIN, source.getPosition())
                .withOptionalParameter(LootContextParams.THIS_ENTITY, source.getEntity())
                .create(LootContextParamSets.EMPTY);

        HashMap<ResourceLocation, Integer> counts = new HashMap<>();
        for (int i = 0; i <= rolls; i++) {
            validTables.forEach(lootTable -> {
                var rollResult = lootTable.getRandomItems(params);

                rollResult.forEach(loot -> {
                    ResourceLocation loc = BuiltInRegistries.ITEM.getKey(loot.getItem());
                    counts.putIfAbsent(loc, 0);
                    counts.put(loc, counts.get(loc)+loot.getCount());
                });
            });
        }

        var sortedDrops = counts.entrySet().stream()
                .sorted(Map.Entry.<ResourceLocation, Integer>comparingByValue().reversed())
                .collect(Collectors.toMap(
                    Map.Entry::getKey,
                    Map.Entry::getValue,
                    (oldValue, newValue) -> oldValue,
                    LinkedHashMap::new
            ));

        Path savePath = saveJsonToRoot(GSON.toJsonTree(sortedDrops).getAsJsonObject());
        source.sendSuccess(() -> {
            Component pathComponent = Component.literal(savePath.getFileName().toString())
                    .withStyle(Style.EMPTY
                            .withColor(0x55FF55)
                            .withUnderlined(true)
                            .withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_FILE, savePath.toString()))
                            .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("Open in file explorer")))
                    );

            return Component.literal("Results saved to ").append(pathComponent);
        }, false);

        return 1;
    }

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
}
