package com.github.theredbrain.npchousing;

import com.github.theredbrain.npchousing.core.component.NPCHousingBlockSettingsDataComponent;
import com.github.theredbrain.npchousing.registry.BlockRegistry;
import com.github.theredbrain.npchousing.registry.CustomDynamicRegistries;
import com.github.theredbrain.npchousing.registry.DataComponentTypeRegistry;
import com.github.theredbrain.npchousing.registry.EntityRegistry;
import com.github.theredbrain.npchousing.registry.EnvironmentAttributesRegistry;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NPCHousing implements ModInitializer {
    public static final String MOD_ID = "npchousing";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static DataComponentType<NPCHousingBlockSettingsDataComponent> NPC_HOUSING_BLOCK_SETTINGS_DATA;

    @Override
    public void onInitialize() {
        LOGGER.info("Housing your NPCs since 2026!");

        BlockRegistry.init();
        CustomDynamicRegistries.init();
        DataComponentTypeRegistry.init();
        EntityRegistry.init();
        EnvironmentAttributesRegistry.init();
    }

    public static Identifier identifier(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static void info(String message) {
        LOGGER.info("[" + MOD_ID + "] [info]: " + message);
    }

}