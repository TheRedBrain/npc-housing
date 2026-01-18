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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;
import java.util.UUID;

public class ServerEventsRegistry {

    public static void initializeEvents() {

        ServerTickEvents.END_WORLD_TICK.register(ServerEventsRegistry::npcHousingLevelLogic);

    }

    public static void npcHousingLevelLogic(ServerLevel serverLevel) {

        // main npc housing logic
        if (serverLevel.getGameTime() % 200L == 0L) {

            if (serverLevel.dimension() == Level.OVERWORLD) {

                NPCStatesSavedData npcStatesSavedData = NPCStatesSavedData.getNPCStatesSavedData(serverLevel);
                if (npcStatesSavedData.getNPCStates().isEmpty()) {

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
//                        boolean isVacant = housedNPCData.npc_id().isEmpty();

                        // remove outdated reserved_npc_id from housing block
                        if (!reserved_npc_id.isEmpty()) {

                            if (!npcStatesSavedData.getNPCStates().get(reserved_npc_id).reserved_housing_block_pos().equals(blockPos)) {
                                reserved_npc_id = "";

                                NPCHousing.sendDebuggingMessage("remove outdated reserved_npc_id from housing block", null);

                            }
                        }

                        for (Map.Entry<String, NPCState> npcStateEntry : npcStatesSavedData.getNPCStates().entrySet()) {
                            String npcID = npcStateEntry.getKey();
                            NPCState npcState = npcStateEntry.getValue();

                            // check if house is reserved for this npc
                            if (npcState.hasReservedHouse() && npcState.reserved_housing_block_pos().equals(blockPos)) {

                                reserved_npc_id = npcID;
                                NPCStatesHelper.setHousingBlockPosition(serverLevel, npcID, blockPos);
                                new_npc_id = npcID;
//                                isVacant = false;

                                break;
                            }

                            // pair homeless npc to this house
                            if (/*isVacant && */npcState.isHomeless() && !npcState.hasReservedHouse() && reserved_npc_id.isEmpty()) {

                                NPCStatesHelper.setHousingBlockPosition(serverLevel, npcID, blockPos);
                                new_npc_id = npcID;
//                                isVacant = false;
                                break;
                            }

                        }

                        npcHousingBlockEntity.setHousedNpcData(new NPCHousingBlockEntity.HousedNPCData(housedNPCData.npc_home_position(), reserved_npc_id, new_npc_id, housedNPCData.npc_uuid_string()));
                        serverLevel.sendBlockUpdated(blockPos, blockState, blockState, Block.UPDATE_ALL);
                    }
                }
            }
        }

        // clean up
        if (serverLevel.getGameTime() % 300L == 0L) {// 1200L

            NPCStatesSavedData npcStatesSavedData = NPCStatesSavedData.getNPCStatesSavedData(serverLevel);

            for (Map.Entry<String, NPCState> npcStateEntry : npcStatesSavedData.getNPCStates().entrySet()) {
                NPCState npcState = npcStateEntry.getValue();

                NPCHousing.info(npcStateEntry.getKey() + ": " + npcState);
//                if (!npcState.unlocked() || npcState.should_despawn()) {
//                    continue;
//                }

//                if (!npcState.isHomeless() && npcState.uuid_string().isEmpty()) {
//                    // has home pos, but has no uuid
//                    NPCStatesHelper.setHousingBlockPosition(serverLevel, npcStateEntry.getKey(), new BlockPos(NPCState.DEFAULT_HOUSING_BLOCK_POS));
//
//                    NPCHousing.sendDebuggingMessage("cleaned up housing position for npc: " + npcStateEntry.getKey(), null);
//
//                }

                if (!npcState.uuid_string().isEmpty()) {
                    Entity entity = serverLevel.getEntity(UUID.fromString(npcState.uuid_string()));
                    if (entity == null) {
                        NPCStatesHelper.setUUIDString(serverLevel, npcStateEntry.getKey(), "");

                        NPCHousing.sendDebuggingMessage("cleaned up uuid string for npc: " + npcStateEntry.getKey(), null);

                    }
                }

                if (npcState.isHomeless() && !npcState.uuid_string().isEmpty() && npcState.despawn_counter() < 1 && npcState.max_despawn_counter() > 0 && !npcState.should_despawn()) {

                    NPCStatesHelper.setDespawnCounter(serverLevel, npcStateEntry.getKey(), npcState.max_despawn_counter());

                    NPCHousing.sendDebuggingMessage("set despawn counter of " + npcState.max_despawn_counter() + " for: " + npcStateEntry.getKey(), null);
                }
            }
        }

        // daily updates

        // beginning of night
//        if (serverLevel.getGameTime() % 24000L == 12600L) {
        if (serverLevel.getGameTime() % 600L == 0L) {

            NPCStatesSavedData npcStatesSavedData = NPCStatesSavedData.getNPCStatesSavedData(serverLevel);

            for (Map.Entry<String, NPCState> npcStateEntry : npcStatesSavedData.getNPCStates().entrySet()) {
                NPCState npcState = npcStateEntry.getValue();

                if (npcState.despawn_counter() > 0) {
                    NPCStatesHelper.updateDespawnCounter(serverLevel, npcStateEntry.getKey());

                    NPCHousing.sendDebuggingMessage("updated despawn counter for " + npcStateEntry.getKey(), null);
                }
            }
        }
    }
}
