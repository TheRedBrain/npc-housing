package com.github.theredbrain.npchousing.world.level.saveddata;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NPCStatesSavedData extends SavedData {

    // TODO change string to identifier?
    private Object2ObjectOpenHashMap<String, NPCState> npc_states = new Object2ObjectOpenHashMap<>();

    public static final Codec<NPCStatesSavedData> CODEC = Codec.unboundedMap(Codec.STRING, NPCState.CODEC)
            .xmap(map -> new NPCStatesSavedData(new Object2ObjectOpenHashMap<>(map)), npcStatesSavedData -> npcStatesSavedData.npc_states);

    private static final SavedDataType<NPCStatesSavedData> TYPE = new SavedDataType<>(
            "npc_states", // The unique name for this saved data.
            NPCStatesSavedData::new, // If there's no 'SavedBlockData', yet create one and refresh fields.
            CODEC, // The codec used for serialization/deserialization.
            null // A data fixer, which is not needed here.
    );

    public NPCStatesSavedData() {

    }

    public NPCStatesSavedData(Object2ObjectOpenHashMap<String, NPCState> npc_states) {
        this.npc_states = npc_states;
    }

    public Object2ObjectOpenHashMap<String, NPCState> getNPCStates() {
        return this.npc_states;
    }

    public void setNPCStates(Object2ObjectOpenHashMap<String, NPCState> npc_states) {
        this.npc_states = npc_states;

        this.setDirty();
    }

    public static NPCStatesSavedData getNPCStates(ServerLevel level) {

        if (level == null) {
            return new NPCStatesSavedData(); // Return a new instance if the level is null.
        }

        // The first time the following 'computeIfAbsent' function is called, it creates a new 'SavedBlockData'
        // instance and stores it inside the 'DimensionDataStorage'.
        // Subsequent calls to 'computeIfAbsent' returns the saved 'SavedBlockData' NBT on disk to the Codec in our type,
        // using the Codec to decode the NBT into our saved data.
        return level.getDataStorage().computeIfAbsent(TYPE);
    }

    public record NPCState(
            boolean unlocked,
            boolean spawned,
            BlockPos housingBlockPos,
            int despawnCounter
    ) {

        public static final Codec<NPCState> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.BOOL.optionalFieldOf("unlocked", true).forGetter(x -> x.unlocked),
                Codec.BOOL.optionalFieldOf("spawned", true).forGetter(x -> x.spawned),
                BlockPos.CODEC.optionalFieldOf("housingBlockPos", new BlockPos(0, -100, 0)).forGetter(x -> x.housingBlockPos),
                Codec.INT.optionalFieldOf("despawnCounter", 0).forGetter(x -> x.despawnCounter)
        ).apply(instance, NPCState::new));

        public NPCState(
                boolean unlocked,
                boolean spawned,
                BlockPos housingBlockPos,
                int despawnCounter
        ) {
            this.unlocked = unlocked;
            this.spawned = spawned;
            this.housingBlockPos = housingBlockPos != null ? housingBlockPos : new BlockPos(0, -100, 0);
            this.despawnCounter = despawnCounter;
        }
    }

}
