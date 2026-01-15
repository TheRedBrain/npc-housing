package com.github.theredbrain.npchousing.core.component;

import com.github.theredbrain.npchousing.block.entity.NPCHousingBlockEntity;
import com.mojang.serialization.Codec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record NPCHousingBlockDataComponent(NPCHousingBlockEntity.NPCHousingBlockData npc_housing_block_data) {
    public static final Codec<NPCHousingBlockDataComponent> CODEC = NPCHousingBlockEntity.NPCHousingBlockData.CODEC.xmap(NPCHousingBlockDataComponent::new, NPCHousingBlockDataComponent::npc_housing_block_data);
    public static final StreamCodec<RegistryFriendlyByteBuf, NPCHousingBlockDataComponent> STREAM_CODEC = NPCHousingBlockEntity.NPCHousingBlockData.STREAM_CODEC
            .map(NPCHousingBlockDataComponent::new, NPCHousingBlockDataComponent::npc_housing_block_data);
    public static final NPCHousingBlockDataComponent DEFAULT = new NPCHousingBlockDataComponent(NPCHousingBlockEntity.NPCHousingBlockData.DEFAULT);
}
