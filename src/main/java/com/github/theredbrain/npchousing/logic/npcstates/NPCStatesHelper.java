package com.github.theredbrain.npchousing.logic.npcstates;

import com.github.theredbrain.npchousing.data.HousedNPC;
import com.github.theredbrain.npchousing.registry.CustomDynamicRegistries;
import com.github.theredbrain.npchousing.world.level.saveddata.NPCStatesSavedData;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class NPCStatesHelper {

    public static void setUnlocked(ServerLevel level, String npcId, boolean unlocked) {
        NPCState oldNpcState = getNPCState(level, npcId);

        if (oldNpcState != null) {
            updateNPCState(level, npcId, new NPCState(
                    oldNpcState.unlock_advancement(),
                    unlocked,
                    oldNpcState.uuid_string(),
                    oldNpcState.first_name(),
                    oldNpcState.dialogue_identifier(),
                    oldNpcState.reserved_housing_block_pos(),
                    oldNpcState.housing_block_pos(),
                    oldNpcState.max_despawn_counter(),
                    oldNpcState.despawn_counter(),
                    oldNpcState.should_despawn(),
                    oldNpcState.canBeAttackedByPlayer(),
                    oldNpcState.defendsThemSelf(),
                    oldNpcState.villagerType(),
                    oldNpcState.villagerProfession()
            ));
        } else {
            resetNPCState(level, npcId);
        }
    }

    public static void setUUIDString(ServerLevel level, String npcId, String uuidString) {
        try {
            UUID.fromString(uuidString);
        } catch (IllegalArgumentException e) {
            uuidString = "";
        }
        NPCState oldNpcState = getNPCState(level, npcId);

        if (oldNpcState != null) {
            updateNPCState(level, npcId, new NPCState(
                    oldNpcState.unlock_advancement(),
                    oldNpcState.unlocked(),
                    uuidString,
                    oldNpcState.first_name(),
                    oldNpcState.dialogue_identifier(),
                    oldNpcState.reserved_housing_block_pos(),
                    oldNpcState.housing_block_pos(),
                    oldNpcState.max_despawn_counter(),
                    oldNpcState.despawn_counter(),
                    oldNpcState.should_despawn(),
                    oldNpcState.canBeAttackedByPlayer(),
                    oldNpcState.defendsThemSelf(),
                    oldNpcState.villagerType(),
                    oldNpcState.villagerProfession()
            ));
        } else {
            resetNPCState(level, npcId);
        }
    }

    public static void setReservedHousingBlockPosition(ServerLevel level, String npcId, BlockPos reservedHousingBlockPos) {
        NPCState oldNpcState = getNPCState(level, npcId);

        if (oldNpcState != null) {
            updateNPCState(level, npcId, new NPCState(
                    oldNpcState.unlock_advancement(),
                    oldNpcState.unlocked(),
                    oldNpcState.uuid_string(),
                    oldNpcState.first_name(),
                    oldNpcState.dialogue_identifier(),
                    reservedHousingBlockPos,
                    oldNpcState.housing_block_pos(),
                    oldNpcState.max_despawn_counter(),
                    oldNpcState.despawn_counter(),
                    oldNpcState.should_despawn(),
                    oldNpcState.canBeAttackedByPlayer(),
                    oldNpcState.defendsThemSelf(),
                    oldNpcState.villagerType(),
                    oldNpcState.villagerProfession()
            ));
        } else {
            resetNPCState(level, npcId);
        }
    }

    public static void setHousingBlockPosition(ServerLevel level, String npcId, BlockPos housingBlockPos) {
        NPCState oldNpcState = getNPCState(level, npcId);

        if (oldNpcState != null) {
            updateNPCState(level, npcId, new NPCState(
                    oldNpcState.unlock_advancement(),
                    oldNpcState.unlocked(),
                    oldNpcState.uuid_string(),
                    oldNpcState.first_name(),
                    oldNpcState.dialogue_identifier(),
                    oldNpcState.reserved_housing_block_pos(),
                    housingBlockPos,
                    oldNpcState.max_despawn_counter(),
                    oldNpcState.despawn_counter(),
                    oldNpcState.should_despawn(),
                    oldNpcState.canBeAttackedByPlayer(),
                    oldNpcState.defendsThemSelf(),
                    oldNpcState.villagerType(),
                    oldNpcState.villagerProfession()
            ));
        } else {
            resetNPCState(level, npcId);
        }
    }

    public static void setDespawnCounter(ServerLevel level, String npcId, int despawnCounter) {
        NPCState oldNpcState = getNPCState(level, npcId);

        if (oldNpcState != null) {
            updateNPCState(level, npcId, new NPCState(
                    oldNpcState.unlock_advancement(),
                    oldNpcState.unlocked(),
                    oldNpcState.uuid_string(),
                    oldNpcState.first_name(),
                    oldNpcState.dialogue_identifier(),
                    oldNpcState.reserved_housing_block_pos(),
                    oldNpcState.housing_block_pos(),
                    oldNpcState.max_despawn_counter(),
                    despawnCounter,
                    oldNpcState.should_despawn(),
                    oldNpcState.canBeAttackedByPlayer(),
                    oldNpcState.defendsThemSelf(),
                    oldNpcState.villagerType(),
                    oldNpcState.villagerProfession()
            ));
        } else {
            resetNPCState(level, npcId);
        }
    }

    public static void updateDespawnCounter(ServerLevel level, String npcId) {
        NPCState oldNpcState = getNPCState(level, npcId);

        if (oldNpcState != null) {
            int despawn_counter = oldNpcState.despawn_counter();
            boolean should_despawn;

            // despawnCounter of 0 -> NPC will not despawn
            if (despawn_counter < 1) {
                should_despawn = false;
            } else {
                despawn_counter -= 1;

                should_despawn = despawn_counter < 1;
            }

            updateNPCState(level, npcId, new NPCState(
                    oldNpcState.unlock_advancement(),
                    oldNpcState.unlocked(),
                    oldNpcState.uuid_string(),
                    oldNpcState.first_name(),
                    oldNpcState.dialogue_identifier(),
                    oldNpcState.reserved_housing_block_pos(),
                    oldNpcState.housing_block_pos(),
                    oldNpcState.max_despawn_counter(),
                    despawn_counter,
                    should_despawn,
                    oldNpcState.canBeAttackedByPlayer(),
                    oldNpcState.defendsThemSelf(),
                    oldNpcState.villagerType(),
                    oldNpcState.villagerProfession()
            ));
        } else {
            resetNPCState(level, npcId);
        }
    }

    public static Object2ObjectOpenHashMap<String, NPCState> getAllNPCStates(ServerLevel level) {
        return NPCStatesSavedData.getNPCStatesSavedData(level).getNPCStates();
    }

    @Nullable
    public static NPCState getNPCState(ServerLevel level, String npcId) {
        return NPCStatesSavedData.getNPCStatesSavedData(level).getNPCStates().get(npcId);
    }

    public static void afterNPCEntityDespawn(ServerLevel level, String npcId) {
        NPCState oldNpcState = getNPCState(level, npcId);

        if (oldNpcState != null) {

            HousedNPC housedNPC;

            Optional<Holder.Reference<HousedNPC>> optionalHousedNPCReference = level.getServer().reloadableRegistries().lookup().lookupOrThrow(CustomDynamicRegistries.HOUSED_NPC_REGISTRY_KEY).get(ResourceKey.create(CustomDynamicRegistries.HOUSED_NPC_REGISTRY_KEY, Identifier.parse(npcId)));
            if (optionalHousedNPCReference.isPresent()) {
                housedNPC = optionalHousedNPCReference.get().value();
            } else {
                housedNPC = HousedNPC.DEFAULT;
            }

            updateNPCState(level, npcId, new NPCState(
                    oldNpcState.unlock_advancement(),
                    oldNpcState.unlocked(),
                    "",
                    getRandomFirstName(level, housedNPC.possibleFirstNames()),
                    oldNpcState.dialogue_identifier(),
                    oldNpcState.reserved_housing_block_pos(),
                    oldNpcState.housing_block_pos(),
                    oldNpcState.max_despawn_counter(),
                    0,
                    false,
                    oldNpcState.canBeAttackedByPlayer(),
                    oldNpcState.defendsThemSelf(),
                    oldNpcState.villagerType(),
                    oldNpcState.villagerProfession()
            ));
        } else {
            resetNPCState(level, npcId);
        }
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
        populateNPCStates(server, level);
    }

    public static void resetNPCState(ServerLevel level, String npcId) {

        NPCStatesSavedData npcStatesSavedData = NPCStatesSavedData.getNPCStatesSavedData(level);
        Object2ObjectOpenHashMap<String, NPCState> npcStates = npcStatesSavedData.getNPCStates();

        npcStates.remove(npcId);

        Optional<Holder.Reference<HousedNPC>> optionalHousedNPCReference = level.getServer().reloadableRegistries().lookup().lookupOrThrow(CustomDynamicRegistries.HOUSED_NPC_REGISTRY_KEY).get(ResourceKey.create(CustomDynamicRegistries.HOUSED_NPC_REGISTRY_KEY, Identifier.parse(npcId)));
        if (optionalHousedNPCReference.isPresent()) {
            npcStates.put(npcId, getInitialNPCState(level, optionalHousedNPCReference.get().value()));
        }

        npcStatesSavedData.setNPCStates(npcStates);
    }

    public static void populateNPCStatesIfNecessary(MinecraftServer server, ServerLevel level) {
        NPCStatesSavedData npcStatesSavedData = NPCStatesSavedData.getNPCStatesSavedData(level);
        if (npcStatesSavedData.getNPCStates().isEmpty()) {
            populateNPCStates(server, level);
        }
    }

    public static void populateNPCStates(MinecraftServer server, @Nullable ServerLevel level) {

        if (level != null) {
            NPCStatesSavedData npcStatesSavedData = NPCStatesSavedData.getNPCStatesSavedData(level);
            Object2ObjectOpenHashMap<String, NPCState> npcStates = npcStatesSavedData.getNPCStates();

            for (Holder.Reference<HousedNPC> housedNPCReference : server.reloadableRegistries().lookup().lookupOrThrow(CustomDynamicRegistries.HOUSED_NPC_REGISTRY_KEY).listElements().toList()) {
                npcStates.put(housedNPCReference.key().identifier().toString(), getInitialNPCState(level, housedNPCReference.value()));
            }
            npcStatesSavedData.setNPCStates(npcStates);
        } else {
            for (ServerLevel serverLevel : server.getAllLevels()) {
                NPCStatesSavedData npcStatesSavedData = NPCStatesSavedData.getNPCStatesSavedData(serverLevel);
                Object2ObjectOpenHashMap<String, NPCState> npcStates = npcStatesSavedData.getNPCStates();

                for (Holder.Reference<HousedNPC> housedNPCReference : server.reloadableRegistries().lookup().lookupOrThrow(CustomDynamicRegistries.HOUSED_NPC_REGISTRY_KEY).listElements().toList()) {
                    npcStates.put(housedNPCReference.key().identifier().toString(), getInitialNPCState(serverLevel, housedNPCReference.value()));
                }
                npcStatesSavedData.setNPCStates(npcStates);
            }
        }
    }

    public static String getRandomFirstName(ServerLevel serverLevel, List<String> possibleFirstNames) {
        return possibleFirstNames.size() > 1 ? possibleFirstNames.get(serverLevel.random.nextInt(possibleFirstNames.size() - 1)) : possibleFirstNames.isEmpty() ? "" : possibleFirstNames.getFirst();
    }

    public static NPCState getInitialNPCState(ServerLevel serverLevel, HousedNPC housedNPC) {
        return new NPCState(
                housedNPC.unlockAdvancement(),
                housedNPC.unlockAdvancement().isEmpty(),
                "",
                getRandomFirstName(serverLevel, housedNPC.possibleFirstNames()),
                housedNPC.dialogueIdentifier(),
                new BlockPos(0, -100, 0),
                new BlockPos(0, -100, 0),
                housedNPC.maxDespawnCounter(),
                0,
                false,
                housedNPC.canBeAttackedByPlayer(),
                housedNPC.defendsThemSelf(),
                housedNPC.villagerType(),
                housedNPC.villagerProfession()
        );
    }
}
