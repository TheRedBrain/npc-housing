package com.github.theredbrain.npchousing.logic.npcstates;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;

public record NPCState(
        boolean should_despawn,
        String uuidString,
        boolean unlocked,
        boolean spawned,
        BlockPos housing_block_pos,
        int despawn_counter
) {

    public static final Codec<NPCState> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.BOOL.optionalFieldOf("should_despawn", false).forGetter(x -> x.should_despawn),
            Codec.STRING.optionalFieldOf("uuid", "").forGetter(x -> x.uuidString),
            Codec.BOOL.optionalFieldOf("unlocked", true).forGetter(x -> x.unlocked),
            Codec.BOOL.optionalFieldOf("spawned", true).forGetter(x -> x.spawned),
            BlockPos.CODEC.optionalFieldOf("housing_block_pos", new BlockPos(0, -100, 0)).forGetter(x -> x.housing_block_pos),
            Codec.INT.optionalFieldOf("despawn_counter", 0).forGetter(x -> x.despawn_counter)
    ).apply(instance, NPCState::new));

    public NPCState(
            boolean should_despawn,
            String uuidString,
            boolean unlocked,
            boolean spawned,
            BlockPos housing_block_pos,
            int despawn_counter
    ) {
        this.should_despawn = should_despawn;
        this.uuidString = uuidString != null ? uuidString : "";
        this.unlocked = unlocked;
        this.spawned = spawned;
        this.housing_block_pos = housing_block_pos != null ? housing_block_pos : new BlockPos(0, -100, 0);
        this.despawn_counter = despawn_counter;
    }

    public boolean isHomeless() {
        return this.housing_block_pos.equals(new BlockPos(0, -100, 0));
    }
}