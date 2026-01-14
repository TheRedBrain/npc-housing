package com.github.theredbrain.npchousing.logic.npcstates;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;

public record NPCState(
        boolean unlocked,
        boolean spawned,
        BlockPos housing_block_pos,
        int despawn_counter
) {

    public static final Codec<NPCState> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.BOOL.optionalFieldOf("unlocked", true).forGetter(x -> x.unlocked),
            Codec.BOOL.optionalFieldOf("spawned", true).forGetter(x -> x.spawned),
            BlockPos.CODEC.optionalFieldOf("housing_block_pos", new BlockPos(0, -100, 0)).forGetter(x -> x.housing_block_pos),
            Codec.INT.optionalFieldOf("despawn_counter", 0).forGetter(x -> x.despawn_counter)
    ).apply(instance, NPCState::new));

    public NPCState(
            boolean unlocked,
            boolean spawned,
            BlockPos housing_block_pos,
            int despawn_counter
    ) {
        this.unlocked = unlocked;
        this.spawned = spawned;
        this.housing_block_pos = housing_block_pos != null ? housing_block_pos : new BlockPos(0, -100, 0);
        this.despawn_counter = despawn_counter;
    }
}