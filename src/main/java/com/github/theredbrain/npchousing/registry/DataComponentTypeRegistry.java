package com.github.theredbrain.npchousing.registry;

import com.github.theredbrain.npchousing.NPCHousing;
import com.github.theredbrain.npchousing.core.component.NPCHousingBlockSettingsDataComponent;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;

public class DataComponentTypeRegistry {
    static {
        NPCHousing.NPC_HOUSING_BLOCK_SETTINGS_DATA = Registry.register(
                BuiltInRegistries.DATA_COMPONENT_TYPE,
                NPCHousing.identifier("npc_housing_block_settings_data"),
                DataComponentType.<NPCHousingBlockSettingsDataComponent>builder().persistent(NPCHousingBlockSettingsDataComponent.CODEC).networkSynchronized(NPCHousingBlockSettingsDataComponent.STREAM_CODEC).build()
        );
    }

    public static void init() {
    }
}
