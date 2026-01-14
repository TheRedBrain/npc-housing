package com.github.theredbrain.npchousing.logic.npcstates;

import com.github.theredbrain.npchousing.world.level.saveddata.NPCStatesSavedData;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

public class NPCStatesHelper {

    public static void setUnlocked(ServerLevel level, String npcId, boolean unlocked) {
        NPCState oldNpcState = getNPCState(level, npcId);
        updateNPCState(level, npcId, new NPCState(unlocked, oldNpcState.spawned(), oldNpcState.housing_block_pos(), oldNpcState.despawn_counter()));
    }

    public static void setSpawned(ServerLevel level, String npcId, boolean spawned) {
        NPCState oldNpcState = getNPCState(level, npcId);
        updateNPCState(level, npcId, new NPCState(oldNpcState.unlocked(), spawned, oldNpcState.housing_block_pos(), oldNpcState.despawn_counter()));
    }

    public static void setNPCHousingBlockPosition(ServerLevel level, String npcId, BlockPos housingBlockPos) {
        NPCState oldNpcState = getNPCState(level, npcId);
        updateNPCState(level, npcId, new NPCState(oldNpcState.unlocked(), oldNpcState.spawned(), housingBlockPos, oldNpcState.despawn_counter()));
    }

    public static void setDespawnCounter(ServerLevel level, String npcId, int despawnCounter) {
        NPCState oldNpcState = getNPCState(level, npcId);
        updateNPCState(level, npcId, new NPCState(oldNpcState.unlocked(), oldNpcState.spawned(), oldNpcState.housing_block_pos(), despawnCounter));
    }

    /**
     * Returns whether the NPC should be despawned
     */
    public static boolean updateDespawnCounter(ServerLevel level, String npcId) {
        int despawnCounter = getNPCState(level, npcId).despawn_counter();

        // despawnCounter of 0 -> NPC will not despawn
        if (despawnCounter < 1) {
            return false;
        }

        despawnCounter -= 1;

        return despawnCounter < 1;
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

}
