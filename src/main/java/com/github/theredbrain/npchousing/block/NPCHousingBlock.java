package com.github.theredbrain.npchousing.block;

import com.github.theredbrain.npchousing.block.entity.NPCHousingBlockEntity;
import com.github.theredbrain.npchousing.logic.npc_houses.NPCHousesHelper;
import com.github.theredbrain.npchousing.registry.EntityRegistry;
import com.github.theredbrain.npchousing.world.level.saveddata.ValidNPCHousePositionsSavedData;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.apache.commons.lang3.tuple.Pair;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class NPCHousingBlock extends BaseEntityBlock {
    public static final MapCodec<NPCHousingBlock> CODEC = simpleCodec(NPCHousingBlock::new);
    public static final BooleanProperty HAS_VALID_HOUSE = BooleanProperty.create("has_valid_house");

    public NPCHousingBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(HAS_VALID_HOUSE, false));
    }

    @Override
    public MapCodec<NPCHousingBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HAS_VALID_HOUSE);
    }

    @Override
    public @org.jspecify.annotations.Nullable BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new NPCHousingBlockEntity(blockPos, blockState);
    }

    public <T extends BlockEntity> @org.jspecify.annotations.Nullable BlockEntityTicker<T> getTicker(Level level, BlockState blockState, BlockEntityType<T> blockEntityType) {
        return blockState.getValue(HAS_VALID_HOUSE) ? createTickerHelper(blockEntityType, EntityRegistry.NPC_HOUSING_BLOCK_ENTITY, NPCHousingBlockEntity::tick) : null;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState blockState, Level level, BlockPos blockPos, Player player, BlockHitResult blockHitResult) {
        if (level instanceof ServerLevel serverLevel) {
            updateHousingBlockStatus(blockState, serverLevel, blockPos, player);
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    protected void onPlace(BlockState blockState, Level level, BlockPos blockPos, BlockState blockState2, boolean bl) {
        if (!blockState2.is(blockState.getBlock())) {
            if (level instanceof ServerLevel serverLevel) {
                updateHousingBlockStatus(blockState, serverLevel, blockPos, null);
            }
        }
        super.onPlace(blockState, level, blockPos, blockState2, bl);
    }

    public static void updateHousingBlockStatus(BlockState blockState, ServerLevel serverLevel, BlockPos blockPos, @Nullable Player player) {
        BlockEntity blockEntity = serverLevel.getBlockEntity(blockPos);

        Pair<BlockPos, String> pair = NPCHousesHelper.getValidHomePosition(serverLevel, blockPos);
        ValidNPCHousePositionsSavedData validNPCHousePositionsSavedData = ValidNPCHousePositionsSavedData.getValidNpcHousePositions(serverLevel);

        List<BlockPos> newList = new ArrayList<>(validNPCHousePositionsSavedData.getValidNpcHousePositions());

        boolean listContainsPosition = newList.contains(blockPos);

        if (pair.getLeft() != BlockPos.ZERO) {

            if (!listContainsPosition) {
                newList.add(blockPos);
                validNPCHousePositionsSavedData.setValidNpcHousePositions(newList);
            }

            serverLevel.setBlock(blockPos, blockState.trySetValue(HAS_VALID_HOUSE, true), 2);
        } else {

            if (listContainsPosition) {
                newList.remove(blockPos);
                validNPCHousePositionsSavedData.setValidNpcHousePositions(newList);
            }

            serverLevel.setBlock(blockPos, blockState.trySetValue(HAS_VALID_HOUSE, false), 2);
        }

        if (blockEntity instanceof NPCHousingBlockEntity npcHousingBlockEntity) {
            NPCHousingBlockEntity.HousedNPCData housedNPCData = npcHousingBlockEntity.getHousedNpcData();

            npcHousingBlockEntity.setHousedNpcData(new NPCHousingBlockEntity.HousedNPCData(pair.getLeft(), housedNPCData.reserved_npc_id(), housedNPCData.npc_id(), housedNPCData.npc_uuid_string()));
        }

        if (player != null) {
            player.displayClientMessage(Component.translatable(pair.getRight() + " " + pair.getLeft()), true);
        }
    }
}
