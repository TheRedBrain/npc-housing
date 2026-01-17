package com.github.theredbrain.npchousing.logic.npcstates;

import com.github.theredbrain.npchousing.data.HousedNPC;
import com.github.theredbrain.npchousing.registry.CustomDynamicRegistries;
import com.github.theredbrain.npchousing.world.level.saveddata.NPCStatesSavedData;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import org.jspecify.annotations.Nullable;

import java.util.UUID;

public class NPCStatesHelper {

    public static void setUnlocked(ServerLevel level, String npcId, boolean unlocked) {
        NPCState oldNpcState = getNPCState(level, npcId);
        updateNPCState(level, npcId, new NPCState(oldNpcState.should_despawn(), oldNpcState.uuidString(), unlocked, oldNpcState.reserved_housing_block_pos(), oldNpcState.housing_block_pos(), oldNpcState.despawn_counter()));
    }

    public static void setUUIDString(ServerLevel level, String npcId, String uuidString) {
        try {
            UUID.fromString(uuidString);
        } catch (IllegalArgumentException e) {
            uuidString = "";
        }
        NPCState oldNpcState = getNPCState(level, npcId);
        updateNPCState(level, npcId, new NPCState(oldNpcState.should_despawn(), uuidString, oldNpcState.unlocked(), oldNpcState.reserved_housing_block_pos(), oldNpcState.housing_block_pos(), oldNpcState.despawn_counter()));
    }

    public static void setReservedHousingBlockPosition(ServerLevel level, String npcId, BlockPos reservedHousingBlockPos) {
        NPCState oldNpcState = getNPCState(level, npcId);

        updateNPCState(level, npcId, new NPCState(oldNpcState.should_despawn(), oldNpcState.uuidString(), oldNpcState.unlocked(), reservedHousingBlockPos, oldNpcState.housing_block_pos(), oldNpcState.despawn_counter()));
    }

    public static void setHousingBlockPosition(ServerLevel level, String npcId, BlockPos housingBlockPos) {
        NPCState oldNpcState = getNPCState(level, npcId);

        updateNPCState(level, npcId, new NPCState(oldNpcState.should_despawn(), oldNpcState.uuidString(), oldNpcState.unlocked(), oldNpcState.reserved_housing_block_pos(), housingBlockPos, oldNpcState.despawn_counter()));
    }

    public static void setDespawnCounter(ServerLevel level, String npcId, int despawnCounter) {
        NPCState oldNpcState = getNPCState(level, npcId);
        updateNPCState(level, npcId, new NPCState(oldNpcState.should_despawn(), oldNpcState.uuidString(), oldNpcState.unlocked(), oldNpcState.reserved_housing_block_pos(), oldNpcState.housing_block_pos(), despawnCounter));
    }

    /**
     * Returns whether the NPC should be despawned
     */
    public static void updateDespawnCounter(ServerLevel level, String npcId) {
        NPCState oldNpcState = getNPCState(level, npcId);
        int despawn_counter = oldNpcState.despawn_counter();
        boolean should_despawn;

//        NPCHousing.info("update despawn counter");

        // despawnCounter of 0 -> NPC will not despawn
        if (despawn_counter < 1) {
            should_despawn = false;
        } else {
            despawn_counter -= 1;

            should_despawn = despawn_counter < 1;
        }

        updateNPCState(level, npcId, new NPCState(should_despawn, oldNpcState.uuidString(), oldNpcState.unlocked(), oldNpcState.reserved_housing_block_pos(), oldNpcState.housing_block_pos(), despawn_counter));
    }

    public static NPCState getNPCState(ServerLevel level, String npcId) {
        return NPCStatesSavedData.getNPCStatesSavedData(level).getNPCStates().get(npcId);
    }

    public static void updateNPCState(ServerLevel level, String npcId, NPCState npcState) {
        NPCStatesSavedData npcStatesSavedData = NPCStatesSavedData.getNPCStatesSavedData(level);
        Object2ObjectOpenHashMap<String, NPCState> npcStates = npcStatesSavedData.getNPCStates();

        npcStates.put(npcId, npcState);

        npcStatesSavedData.setNPCStates(npcStates);
    }

    public static void resetNPCStates(MinecraftServer server, @Nullable ServerLevel level) {
        if (level != null) {
            NPCStatesSavedData npcStatesSavedData = NPCStatesSavedData.getNPCStatesSavedData(level);
            Object2ObjectOpenHashMap<String, NPCState> npcStates = npcStatesSavedData.getNPCStates();

            npcStates.clear();

            npcStatesSavedData.setNPCStates(npcStates);
        } else {
            for (ServerLevel serverLevel : server.getAllLevels()) {
                NPCStatesSavedData npcStatesSavedData = NPCStatesSavedData.getNPCStatesSavedData(serverLevel);
                Object2ObjectOpenHashMap<String, NPCState> npcStates = npcStatesSavedData.getNPCStates();

                npcStates.clear();

                npcStatesSavedData.setNPCStates(npcStates);
            }
        }
    }

    public static void populateNPCStates(MinecraftServer server, @Nullable ServerLevel level) {

        server.reloadableRegistries().lookup().lookupOrThrow(CustomDynamicRegistries.HOUSED_NPC_REGISTRY_KEY).listElements();

        if (level != null) {
            NPCStatesSavedData npcStatesSavedData = NPCStatesSavedData.getNPCStatesSavedData(level);
            Object2ObjectOpenHashMap<String, NPCState> npcStates = npcStatesSavedData.getNPCStates();

            for (Holder.Reference<HousedNPC> housedNPCReference : server.reloadableRegistries().lookup().lookupOrThrow(CustomDynamicRegistries.HOUSED_NPC_REGISTRY_KEY).listElements().toList()) {
                npcStates.put(housedNPCReference.key().identifier().toString(), new NPCState(
                        false,
                        "",
                        housedNPCReference.value().unlockAdvancement().isEmpty(),
                        new BlockPos(0, -100, 0),
                        new BlockPos(0, -100, 0),
                        0
                ));
            }
        } else {
            for (ServerLevel serverLevel : server.getAllLevels()) {
                NPCStatesSavedData npcStatesSavedData = NPCStatesSavedData.getNPCStatesSavedData(serverLevel);
                Object2ObjectOpenHashMap<String, NPCState> npcStates = npcStatesSavedData.getNPCStates();

                for (Holder.Reference<HousedNPC> housedNPCReference : server.reloadableRegistries().lookup().lookupOrThrow(CustomDynamicRegistries.HOUSED_NPC_REGISTRY_KEY).listElements().toList()) {
                    npcStates.put(housedNPCReference.key().identifier().toString(), new NPCState(
                            false,
                            "",
                            housedNPCReference.value().unlockAdvancement().isEmpty(),
                            new BlockPos(0, -100, 0),
                            new BlockPos(0, -100, 0),
                            0
                    ));
                }
            }
        }
    }
}
