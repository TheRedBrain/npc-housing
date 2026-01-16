package com.github.theredbrain.npchousing.core.component;

import com.github.theredbrain.npchousing.block.entity.NPCHousingBlockEntity;
import com.mojang.serialization.Codec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record NPCHousingBlockSettingsDataComponent(
        NPCHousingBlockEntity.NPCHousingBlockSettingsData npc_housing_block_settings_data) {
    public static final Codec<NPCHousingBlockSettingsDataComponent> CODEC = NPCHousingBlockEntity.NPCHousingBlockSettingsData.CODEC.xmap(NPCHousingBlockSettingsDataComponent::new, NPCHousingBlockSettingsDataComponent::npc_housing_block_settings_data);
    public static final StreamCodec<RegistryFriendlyByteBuf, NPCHousingBlockSettingsDataComponent> STREAM_CODEC = NPCHousingBlockEntity.NPCHousingBlockSettingsData.STREAM_CODEC
            .map(NPCHousingBlockSettingsDataComponent::new, NPCHousingBlockSettingsDataComponent::npc_housing_block_settings_data);
    public static final NPCHousingBlockSettingsDataComponent DEFAULT = new NPCHousingBlockSettingsDataComponent(NPCHousingBlockEntity.NPCHousingBlockSettingsData.DEFAULT);
}
