package com.github.theredbrain.npchousing;

import com.github.theredbrain.npchousing.config.ServerConfig;
import com.github.theredbrain.npchousing.core.component.NPCHousingBlockSettingsDataComponent;
import com.github.theredbrain.npchousing.registry.BlockRegistry;
import com.github.theredbrain.npchousing.registry.CommandRegistry;
import com.github.theredbrain.npchousing.registry.CustomDynamicRegistries;
import com.github.theredbrain.npchousing.registry.DataComponentTypeRegistry;
import com.github.theredbrain.npchousing.registry.EntityRegistry;
import com.github.theredbrain.npchousing.registry.EnvironmentAttributesRegistry;
import com.github.theredbrain.npchousing.registry.ServerEventsRegistry;
import me.fzzyhmstrs.fzzy_config.api.ConfigApiJava;
import me.fzzyhmstrs.fzzy_config.api.RegisterType;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NPCHousing implements ModInitializer {
    public static final String MOD_ID = "npchousing";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static ServerConfig SERVER_CONFIG;

    public static DataComponentType<NPCHousingBlockSettingsDataComponent> NPC_HOUSING_BLOCK_SETTINGS_DATA;

    @Override
    public void onInitialize() {
        LOGGER.info("Housing your NPCs since 2026!");

        // Config
        SERVER_CONFIG = ConfigApiJava.registerAndLoadConfig(ServerConfig::new, RegisterType.BOTH);

        BlockRegistry.init();
        CommandRegistry.registerCommands();
        CustomDynamicRegistries.init();
        DataComponentTypeRegistry.init();
        EntityRegistry.init();
        EnvironmentAttributesRegistry.init();
        ServerEventsRegistry.initializeEvents();
    }

    public static Identifier identifier(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static void info(String message) {
        LOGGER.info("[" + MOD_ID + "] [info]: " + message);
    }

    public static void sendDebuggingMessage(String message, @Nullable Player player) {
        if (SERVER_CONFIG.enable_debug_console_logging) {
            info(message);
        }
        if (SERVER_CONFIG.enable_debug_messages && player != null) {
            player.displayClientMessage(Component.literal("[" + MOD_ID + "] [info]: " + message), false);
        }
    }
}