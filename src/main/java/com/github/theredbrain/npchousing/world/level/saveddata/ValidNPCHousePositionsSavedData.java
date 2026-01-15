package com.github.theredbrain.npchousing.world.level.saveddata;

import com.github.theredbrain.npchousing.NPCHousing;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.ArrayList;
import java.util.List;

public class ValidNPCHousePositionsSavedData extends SavedData {

    private final List<BlockPos> valid_npc_house_positions = new ArrayList<>();

    private static final Codec<ValidNPCHousePositionsSavedData> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                            BlockPos.CODEC.listOf().fieldOf("valid_npc_house_positions").forGetter(ValidNPCHousePositionsSavedData::getValidNpcHousePositions)
                    )
                    .apply(instance, ValidNPCHousePositionsSavedData::new)
    );

    private static final SavedDataType<ValidNPCHousePositionsSavedData> TYPE = new SavedDataType<>(
            "valid_npc_house_positions", // The unique name for this saved data.
            ValidNPCHousePositionsSavedData::new, // If there's no 'SavedBlockData', yet create one and refresh fields.
            CODEC, // The codec used for serialization/deserialization.
            null // A data fixer, which is not needed here.
    );

    ValidNPCHousePositionsSavedData() {
    }

    ValidNPCHousePositionsSavedData(List<BlockPos> validNpcHousePositions) {
        this.valid_npc_house_positions.addAll(validNpcHousePositions);
    }

    public List<BlockPos> getValidNpcHousePositions() {
        return this.valid_npc_house_positions;
    }

    public void setValidNpcHousePositions(List<BlockPos> validNpcHousePositions) {
        this.valid_npc_house_positions.clear();
        this.valid_npc_house_positions.addAll(validNpcHousePositions);

        NPCHousing.info("valid_npc_house_positions: " + valid_npc_house_positions);
        this.setDirty();
    }

    public static ValidNPCHousePositionsSavedData getValidNpcHousePositions(ServerLevel level) {

        if (level == null) {
            return new ValidNPCHousePositionsSavedData(); // Return a new instance if the level is null.
        }

        // The first time the following 'computeIfAbsent' function is called, it creates a new 'SavedBlockData'
        // instance and stores it inside the 'DimensionDataStorage'.
        // Subsequent calls to 'computeIfAbsent' returns the saved 'SavedBlockData' NBT on disk to the Codec in our type,
        // using the Codec to decode the NBT into our saved data.
        return level.getDataStorage().computeIfAbsent(TYPE);
    }
}
