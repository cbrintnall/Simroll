package com.odder.loottabledisplay;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.List;

public class Command {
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
                    .then(Commands.literal("cancel").executes(Command::executeCancel))
                    .then(Commands.literal("progress").executes(Command::executeProgress))
        );
    }

    private static int executeProgress(CommandContext<CommandSourceStack> ctx) {
        float progress = LootTableDisplay.MANAGER.getProgress();
        ctx.getSource().sendSuccess(() -> Component.literal(String.format("The current simroll is %.1f%% complete", progress)), false);
        return 1;
    }

    private static int executeCancel(CommandContext<CommandSourceStack> context) {
        if (LootTableDisplay.MANAGER.tryCancel()) {
            context.getSource().sendSuccess(() -> Component.literal("Canceled current simroll"), false);
        } else {
            context.getSource().sendFailure(Component.literal("No simroll to cancel"));
        }

        return 1;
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

        SimRollData data = new SimRollData(rolls, validTables, params, source.getPlayer());

        if (LootTableDisplay.MANAGER.tryRun(data)) {
            source.sendSuccess(() -> Component.literal(String.format("Queued loot simulation against %d tables with %d rolls", validTables.size(), rolls)), false);
            return 1;
        } else {
            source.sendFailure(Component.literal("Simroll failed, simulation already queued!"));
            return 0;
        }
    }
}
