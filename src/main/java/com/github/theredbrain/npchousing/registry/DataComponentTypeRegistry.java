package com.github.theredbrain.npchousing.registry;

import com.github.theredbrain.npchousing.NPCHousing;
import com.github.theredbrain.npchousing.core.component.NPCHousingBlockDataComponent;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;

public class DataComponentTypeRegistry {
    static {
        NPCHousing.NPC_HOUSING_BLOCK_DATA = Registry.register(
                BuiltInRegistries.DATA_COMPONENT_TYPE,
                NPCHousing.identifier("npc_housing_block_data"),
                DataComponentType.<NPCHousingBlockDataComponent>builder().persistent(NPCHousingBlockDataComponent.CODEC).networkSynchronized(NPCHousingBlockDataComponent.STREAM_CODEC).build()
        );
    }

    public static void init() {
    }
}
