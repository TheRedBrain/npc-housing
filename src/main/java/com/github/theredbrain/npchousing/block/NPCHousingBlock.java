package com.github.theredbrain.npchousing.block;

import com.github.theredbrain.npchousing.NPCHousing;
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
        return blockState.getValue(HAS_VALID_HOUSE) ? createTickerHelper(blockEntityType, EntityRegistry.NPC_HOUSING_BLOCK_ENTITY, NPCHousingBlockEntity::validHouseTick) : createTickerHelper(blockEntityType, EntityRegistry.NPC_HOUSING_BLOCK_ENTITY, NPCHousingBlockEntity::invalidHouseTick);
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

    public static boolean updateHousingBlockStatus(BlockState blockState, ServerLevel serverLevel, BlockPos blockPos, @Nullable Player player) {

        NPCHousing.info("############# NPCHousingBlock::updateHousingBlockStatus #############");

        BlockEntity blockEntity = serverLevel.getBlockEntity(blockPos);

        Pair<BlockPos, String> pair = NPCHousesHelper.getValidHomePosition(serverLevel, blockPos);
        ValidNPCHousePositionsSavedData validNPCHousePositionsSavedData = ValidNPCHousePositionsSavedData.getValidNpcHousePositions(serverLevel);

        List<BlockPos> newList = new ArrayList<>(validNPCHousePositionsSavedData.getValidNpcHousePositions());

        boolean listContainsPosition = newList.contains(blockPos);
        boolean houseIsValid;

        if (pair.getLeft() != BlockPos.ZERO) {

            NPCHousing.info("home_pos != BlockPos.ZERO");

            if (!listContainsPosition) {
                NPCHousing.info("listContainsPosition");
                newList.add(blockPos);
                validNPCHousePositionsSavedData.setValidNpcHousePositions(newList);
            }

            houseIsValid = true;
        } else {

            NPCHousing.info("home_pos == BlockPos.ZERO");

            if (listContainsPosition) {
                NPCHousing.info("listContainsPosition");
                newList.remove(blockPos);
                validNPCHousePositionsSavedData.setValidNpcHousePositions(newList);
            }

            houseIsValid = false;
        }

//        if (blockEntity instanceof NPCHousingBlockEntity npcHousingBlockEntity) {
////            NPCHousingBlockEntity.NPCHousingBlockSettingsData npcHousingBlockSettingsData = npcHousingBlockEntity.getNpcHousingBlockSettingsData();
//            NPCHousingBlockEntity.HousedNPCData housedNPCData = npcHousingBlockEntity.getHousedNpcData();
//
////            String default_npc_id = npcHousingBlockSettingsData.default_npc_id();
//            npcHousingBlockEntity.setHousedNpcData(new NPCHousingBlockEntity.HousedNPCData(pair.getLeft(), /*default_npc_id.isEmpty() ? */housedNPCData.reserved_npc_id()/* : default_npc_id*/, housedNPCData.npc_id(), housedNPCData.npc_uuid_string()));
//        }

        BlockState blockState2 = blockState.trySetValue(HAS_VALID_HOUSE, houseIsValid);
        serverLevel.setBlock(blockPos, blockState2, Block.UPDATE_ALL);
//        serverLevel.sendBlockUpdated(blockPos, blockState, blockState, Block.UPDATE_ALL);

        if (player != null) {
            player.displayClientMessage(Component.translatable(pair.getRight() + " " + pair.getLeft()), true);
        } else {
            NPCHousing.info(pair.getRight() + " " + pair.getLeft());
        }
        return houseIsValid;
    }
}
