package com.github.theredbrain.npchousing.registry;

import com.github.theredbrain.npchousing.NPCHousing;
import com.github.theredbrain.npchousing.block.NPCHousingBlock;
import com.github.theredbrain.npchousing.block.entity.NPCHousingBlockEntity;
import com.github.theredbrain.npchousing.logic.npcstates.NPCState;
import com.github.theredbrain.npchousing.logic.npcstates.NPCStatesHelper;
import com.github.theredbrain.npchousing.world.level.saveddata.NPCStatesSavedData;
import com.github.theredbrain.npchousing.world.level.saveddata.ValidNPCHousePositionsSavedData;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;

public class ServerEventsRegistry {

    public static void initializeEvents() {

        ServerTickEvents.END_WORLD_TICK.register(ServerEventsRegistry::npcHousingLevelLogic);

    }

    public static void npcHousingLevelLogic(ServerLevel serverLevel) {
        if (serverLevel.getGameTime() % 20L == 0L) {// 200L

            boolean bl = true;

            if (bl) NPCHousing.info("############# npcHousingLevelLogic #############");

            if (serverLevel.dimension() == Level.OVERWORLD) {

                if (bl) NPCHousing.info("current dimension: " + serverLevel.dimension());

                NPCStatesSavedData npcStatesSavedData = NPCStatesSavedData.getNPCStatesSavedData(serverLevel);
                if (npcStatesSavedData.getNPCStates().isEmpty()) {

                    if (bl) NPCHousing.info("populate empty npc states data");

                    NPCStatesHelper.populateNPCStates(serverLevel.getServer(), serverLevel);
                }

                ValidNPCHousePositionsSavedData validNPCHousePositionsSavedData = ValidNPCHousePositionsSavedData.getValidNpcHousePositions(serverLevel);

                for (BlockPos blockPos : validNPCHousePositionsSavedData.getValidNpcHousePositions().stream().toList()) {

                    // check if valid npc houses are still valid
                    NPCHousingBlock.updateHousingBlockStatus(serverLevel.getBlockState(blockPos), serverLevel, blockPos, null);

                    BlockState blockState = serverLevel.getBlockState(blockPos);
                    BlockEntity blockEntity = serverLevel.getBlockEntity(blockPos);

                    if (blockState.getValueOrElse(NPCHousingBlock.HAS_VALID_HOUSE, false) &&
                            blockEntity instanceof NPCHousingBlockEntity npcHousingBlockEntity) {

                        NPCHousingBlockEntity.HousedNPCData housedNPCData = npcHousingBlockEntity.getHousedNpcData();
                        String reserved_npc_id = housedNPCData.reserved_npc_id();
                        String new_npc_id = housedNPCData.npc_id();
                        boolean isVacant = housedNPCData.npc_id().isEmpty();

                        // remove outdated reserved_npc_id from housing block
                        if (!reserved_npc_id.isEmpty()) {

                            if (bl) NPCHousing.info("remove outdated reserved_npc_id from housing block");

                            if (!npcStatesSavedData.getNPCStates().get(reserved_npc_id).reserved_housing_block_pos().equals(blockPos)) {
                                reserved_npc_id = "";
                            }
                        }

                        for (Map.Entry<String, NPCState> npcStateEntry : npcStatesSavedData.getNPCStates().entrySet()) {
                            String npcID = npcStateEntry.getKey();
                            NPCState npcState = npcStateEntry.getValue();

                            if (bl) NPCHousing.info("npcID: " + npcID);
                            if (bl) NPCHousing.info("npcState: " + npcState);

                            // update despawn counter
                            NPCStatesHelper.updateDespawnCounter(serverLevel, npcID);

                            if (!npcState.unlocked() || npcState.should_despawn()) {
                                if (bl) NPCHousing.info("!npcState.unlocked() || npcState.should_despawn()");
                                continue;
                            }

                            // check if house is reserved for this npc
                            if (npcState.hasReservedHouse() && npcState.reserved_housing_block_pos().equals(blockPos)) {

                                if (bl) NPCHousing.info("check if house is reserved for this npc");

                                reserved_npc_id = npcID;
                                NPCStatesHelper.setHousingBlockPosition(serverLevel, npcID, blockPos);
                                new_npc_id = npcID;
                                isVacant = false;

                                continue;
                            }

                            // pair homeless npc to this house
                            if (isVacant && npcState.isHomeless() && !npcState.hasReservedHouse() && reserved_npc_id.isEmpty()) {

                                if (bl) NPCHousing.info("pair homeless npc to this house");

                                // assign unlocked npcs
                                NPCStatesHelper.setHousingBlockPosition(serverLevel, npcID, blockPos);
                                new_npc_id = npcID;
                                isVacant = false;
                            }

                        }

                        npcHousingBlockEntity.setHousedNpcData(new NPCHousingBlockEntity.HousedNPCData(housedNPCData.npc_home_position(), reserved_npc_id, new_npc_id, housedNPCData.npc_uuid_string()));
                        serverLevel.sendBlockUpdated(blockPos, blockState, blockState, Block.UPDATE_ALL);
                    }
                }
            }
        }
        // clean up
        if (serverLevel.getGameTime() % 20L == 0L) {// 1200L

            NPCStatesSavedData npcStatesSavedData = NPCStatesSavedData.getNPCStatesSavedData(serverLevel);

            for (Map.Entry<String, NPCState> npcStateEntry : npcStatesSavedData.getNPCStates().entrySet()) {
                NPCState npcState = npcStateEntry.getValue();

                if (!npcState.isHomeless() && npcState.uuidString().isEmpty()) {
                    // has home pos, but has no uuid
                    NPCStatesHelper.setHousingBlockPosition(serverLevel, npcStateEntry.getKey(), new BlockPos(NPCState.DEFAULT_HOUSING_BLOCK_POS));
//                } else if (npcState.isHomeless() && !npcState.uuidString().isEmpty()) {

                }
            }
        }
    }
}
