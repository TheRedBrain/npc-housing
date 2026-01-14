package com.github.theredbrain.npchousing.block.entity;

import com.github.theredbrain.npchousing.NPCHousing;
import com.github.theredbrain.npchousing.registry.EntityRegistry;
import com.github.theredbrain.npchousing.registry.EnvironmentAttributesRegistry;
import com.github.theredbrain.npchousing.world.level.saveddata.ValidNPCHousePositionsSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.ArrayList;
import java.util.List;

public class NPCHousingBlockEntity extends BlockEntity {

    private BlockPos npcHomePosition = BlockPos.ZERO;

    // TODO add block tags that define wall/ceiling/floor/chair/table/light blocks

    public NPCHousingBlockEntity(BlockPos pos, BlockState state) {
        super(EntityRegistry.NPC_HOUSING_BLOCK_ENTITY, pos, state);
    }

    @Override
    protected void saveAdditional(ValueOutput valueOutput) {

        if (!this.npcHomePosition.equals(BlockPos.ZERO)) {
            valueOutput.putInt("npcHomePositionX", this.npcHomePosition.getX());
            valueOutput.putInt("npcHomePositionY", this.npcHomePosition.getY());
            valueOutput.putInt("npcHomePositionZ", this.npcHomePosition.getZ());
        } else {
            valueOutput.discard("npcHomePositionX");
            valueOutput.discard("npcHomePositionY");
            valueOutput.discard("npcHomePositionZ");
        }

        super.saveAdditional(valueOutput);
    }

    @Override
    protected void loadAdditional(ValueInput valueInput) {

        this.npcHomePosition = new BlockPos(
                Mth.clamp(valueInput.getIntOr("npcHomePositionX", 0), -48, 48),
                Mth.clamp(valueInput.getIntOr("npcHomePositionY", 0), -48, 48),
                Mth.clamp(valueInput.getIntOr("npcHomePositionZ", 0), -48, 48)
        );

        super.loadAdditional(valueInput);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider provider) {
        return this.saveCustomOnly(provider);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, NPCHousingBlockEntity blockEntity) {
        if (level instanceof ServerLevel serverLevel && level.getGameTime() % 80L == 0L) {
            if (serverLevel.environmentAttributes().getValue(EnvironmentAttributesRegistry.NPCS_TELEPORT_TO_HOUSES, pos)) {
                NPCHousing.info("Teleporting NPC to home position: " + blockEntity.npcHomePosition);
            }
        }
    }

    @Override
    public void preRemoveSideEffects(BlockPos blockPos, BlockState blockState) {
        // remove entry from housingMap
        if (this.level instanceof ServerLevel serverLevel) {
            ValidNPCHousePositionsSavedData validNPCHousePositionsSavedData = ValidNPCHousePositionsSavedData.getValidNpcHousePositions(serverLevel);

            List<BlockPos> newList = new ArrayList<>();
            for (BlockPos blockPos1 : validNPCHousePositionsSavedData.getValidNpcHousePositions()) {
                if (blockPos.equals(blockPos1)) {
                    newList.add(blockPos);
                }
            }

            validNPCHousePositionsSavedData.setValidNpcHousePositions(newList);

        }
    }

    public BlockPos getNpcHomePosition() {
        return this.npcHomePosition;
    }

    public void setNpcHomePosition(BlockPos npcHomePosition) {
        this.npcHomePosition = npcHomePosition;
    }
}
