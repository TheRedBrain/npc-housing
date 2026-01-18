package com.github.theredbrain.npchousing.registry;

import com.github.theredbrain.npchousing.server.commands.ResetHousedNpcCommand;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

public class CommandRegistry {

    public static void registerCommands() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            ResetHousedNpcCommand.register(dispatcher, registryAccess);
        });
    }
}
