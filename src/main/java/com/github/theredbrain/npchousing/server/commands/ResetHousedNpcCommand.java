package com.github.theredbrain.npchousing.server.commands;

import com.github.theredbrain.npchousing.data.HousedNPC;
import com.github.theredbrain.npchousing.logic.npcstates.NPCStatesHelper;
import com.github.theredbrain.npchousing.registry.CustomDynamicRegistries;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceKeyArgument;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

import java.util.concurrent.CompletableFuture;

public class ResetHousedNpcCommand {
    private static final DynamicCommandExceptionType ERROR_INVALID_DIMENSION = new DynamicCommandExceptionType(
            object -> Component.translatableEscape("commands.reset_housed_npc.dimension_identifier.invalid", object)
    );
    private static final DynamicCommandExceptionType ERROR_INVALID_HOUSED_NPC = new DynamicCommandExceptionType(
            object -> Component.translatableEscape("commands.reset_housed_npc.housed_npc_identifier.invalid", object)
    );

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher, CommandBuildContext commandBuildContext) {
        commandDispatcher.register(
                Commands.literal("reset_housed_npc")
                        .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .then(
                                Commands.literal("all")
                                        .executes(ResetHousedNpcCommand::executeResetHousedNPCAll)
                        )
                        .then(
                                Commands.literal("dimension")
                                        .executes(ResetHousedNpcCommand::executeResetHousedNPCDimension)
                                        .then(
                                                Commands.argument("dimension_identifier", ResourceKeyArgument.key(Registries.DIMENSION))
                                                        .suggests(new LevelSuggestionProvider())
                                                        .executes(ResetHousedNpcCommand::executeResetHousedNPCDimensionWithDimensionId)
                                        )
                        )
                        .then(
                                Commands.literal("specific")
                                        .then(
                                                Commands.argument("dimension_identifier", ResourceKeyArgument.key(Registries.DIMENSION))
                                                        .suggests(new LevelSuggestionProvider())
                                                        .then(
                                                                Commands.argument("housed_npc_identifier", ResourceKeyArgument.key(CustomDynamicRegistries.HOUSED_NPC_REGISTRY_KEY))
                                                                        .suggests(new HousedNPCSuggestionProvider())
                                                                        .executes(ResetHousedNpcCommand::executeResetHousedNPCSpecific)
                                                        )
                                        )
                        )
        );
    }

    private static int executeResetHousedNPCAll(CommandContext<CommandSourceStack> context) {
        context.getSource().sendSuccess(() -> Component.literal("Called /reset_housed_npc all"), false);
        NPCStatesHelper.resetNPCStates(context.getSource().getServer(), null);
        return 1;
    }

    private static int executeResetHousedNPCDimension(CommandContext<CommandSourceStack> context) {
        context.getSource().sendSuccess(() -> Component.literal("Called /reset_housed_npc dimension"), false);
        if (context.getSource().getLevel() instanceof ServerLevel serverLevel) {
            NPCStatesHelper.resetNPCStates(context.getSource().getServer(), serverLevel);
        }
        return 1;
    }

    private static int executeResetHousedNPCDimensionWithDimensionId(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Holder.Reference<Level> value1 = getLevel(context, "dimension_identifier");
        context.getSource().sendSuccess(() -> Component.literal("Called /reset_housed_npc dimension " + value1.key().identifier()), false);
        if (value1.value() instanceof ServerLevel serverLevel) {
            NPCStatesHelper.resetNPCStates(context.getSource().getServer(), serverLevel);
        }
        return 1;
    }

    private static int executeResetHousedNPCSpecific(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Holder.Reference<Level> value1 = getLevel(context, "dimension_identifier");
        Holder.Reference<HousedNPC> value2 = getHousedNPC(context, "housed_npc_identifier");
        context.getSource().sendSuccess(() -> Component.literal("Called /reset_housed_npc specific " + value1.key().identifier() + " " + value2.key().identifier()), false);
        if (value1.value() instanceof ServerLevel serverLevel) {
            NPCStatesHelper.resetNPCState(serverLevel, value2.key().identifier().toString());
        }
        return 1;
    }

    public static Holder.Reference<Level> getLevel(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        ResourceKey<Level> resourceKey2 = ResourceKeyArgument.getRegistryKey(commandContext, string, Registries.DIMENSION, ERROR_INVALID_DIMENSION);

        return getRegistry(commandContext, Registries.DIMENSION)
                .get(resourceKey2)
                .orElseThrow(() -> ERROR_INVALID_DIMENSION.create(resourceKey2.identifier()));
    }

    public static Holder.Reference<HousedNPC> getHousedNPC(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        ResourceKey<HousedNPC> resourceKey2 = ResourceKeyArgument.getRegistryKey(commandContext, string, CustomDynamicRegistries.HOUSED_NPC_REGISTRY_KEY, ERROR_INVALID_HOUSED_NPC);

        return getRegistry(commandContext, CustomDynamicRegistries.HOUSED_NPC_REGISTRY_KEY)
                .get(resourceKey2)
                .orElseThrow(() -> ERROR_INVALID_HOUSED_NPC.create(resourceKey2.identifier()));
    }

    private static <T> Registry<T> getRegistry(CommandContext<CommandSourceStack> commandContext, ResourceKey<? extends Registry<T>> resourceKey) {
        return commandContext.getSource().getServer().registryAccess().lookupOrThrow(resourceKey);
    }

    public static class LevelSuggestionProvider implements SuggestionProvider<CommandSourceStack> {
        @Override
        public CompletableFuture<Suggestions> getSuggestions(CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) throws CommandSyntaxException {

            for (Identifier identifier : getRegistry(context, Registries.DIMENSION).keySet()) {
                builder.suggest(identifier.toString());
            }

            return builder.buildFuture();
        }
    }

    public static class HousedNPCSuggestionProvider implements SuggestionProvider<CommandSourceStack> {
        @Override
        public CompletableFuture<Suggestions> getSuggestions(CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) throws CommandSyntaxException {

            for (Identifier identifier : getRegistry(context, CustomDynamicRegistries.HOUSED_NPC_REGISTRY_KEY).keySet()) {
                builder.suggest(identifier.toString());
            }

            return builder.buildFuture();
        }
    }
}
