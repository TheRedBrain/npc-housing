package com.github.theredbrain.npchousing.logic.npc_houses;

import com.github.theredbrain.npchousing.block.entity.NPCHousingBlockEntity;
import com.github.theredbrain.npchousing.registry.BlockRegistry;
import com.github.theredbrain.npchousing.registry.Tags;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import org.apache.commons.lang3.tuple.Pair;

public class NPCHousesHelper {

    /**
     * Returns a {@link BlockPos}, {@link String} pair representing the home position for an NPC staying in the house. BlockPos.ZERO means that either the house is invalid or that no valid home_position was found. The string is used as feedback message.
     *
     * @return a {@code BlockPos} representing the home position for an NPC staying in the house
     */
    public static Pair<BlockPos, String> getValidHomePosition(ServerLevel level, BlockPos blockPos) {
        if (level.getBlockEntity(blockPos) instanceof NPCHousingBlockEntity npcHousingBlockEntity) {
            int minX = 0;
            int maxX = 0;
            int minY = 0;
            int maxY = 0;
            int minZ = 0;
            int maxZ = 0;

            // first check for house dimensions
            for (int i = 1; i < 10; i++) {
                if (minX == 0 && level.getBlockState(blockPos.west(i)).is(Tags.WALL_BLOCKS)) {
                    minX = -i;
                }
                if (maxX == 0 && level.getBlockState(blockPos.east(i)).is(Tags.WALL_BLOCKS)) {
                    maxX = i;
                }
                if (minY == 0 && level.getBlockState(blockPos.below(i)).is(Tags.FLOOR_BLOCKS)) {
                    minY = -i;
                }
                if (maxY == 0 && level.getBlockState(blockPos.above(i)).is(Tags.FLOOR_BLOCKS)) {
                    maxY = i;
                }
                if (minZ == 0 && level.getBlockState(blockPos.north(i)).is(Tags.WALL_BLOCKS)) {
                    minZ = -i;
                }
                if (maxZ == 0 && level.getBlockState(blockPos.south(i)).is(Tags.WALL_BLOCKS)) {
                    maxZ = i;
                }
            }

            // check if more checks are necessary
            if (minX == 0 || maxX == 0 || minY == 0 || maxY == 0 || minZ == 0 || maxZ == 0) {

                // for now this is an exclusion criterion
                return Pair.of(BlockPos.ZERO, "dimension check failed");
            }

            boolean hasLight = false;
            boolean hasTable = false;
            boolean hasChair = false;
            boolean hasSpace = false;
            BlockPos validHomePosition = BlockPos.ZERO;

            for (int deltaX = minX; deltaX <= maxX; deltaX++) {
                for (int deltaY = minY; deltaY <= maxY; deltaY++) {
                    for (int deltaZ = minZ; deltaZ <= maxZ; deltaZ++) {
                        BlockPos currentBlockPos = blockPos.offset(deltaX, deltaY, deltaZ);
                        BlockState currentBlockState = level.getBlockState(currentBlockPos);
                        if ((deltaX == minX || deltaX == maxX) && deltaY > minY && deltaY < maxY && deltaZ > minZ && deltaZ < maxZ) {
                            if (!currentBlockState.is(Tags.WALL_BLOCKS)) {
                                return Pair.of(BlockPos.ZERO, "invalid wall blocks in east or west wall");
                            }
                        }
                        if (deltaX > minX && deltaX < maxX && (deltaY == minY || deltaY == maxY) && deltaZ > minZ && deltaZ < maxZ) {
                            if (!currentBlockState.is(Tags.FLOOR_BLOCKS)) {
                                return Pair.of(BlockPos.ZERO, "invalid wall blocks in floor or ceiling");
                            }
                        }
                        if (deltaX > minX && deltaX < maxX && deltaY > minY && deltaY < maxY && (deltaZ == minZ || deltaZ == maxZ)) {
                            if (!currentBlockState.is(Tags.WALL_BLOCKS)) {
                                return Pair.of(BlockPos.ZERO, "invalid wall blocks in south or north wall");
                            }
                        }
                        if (deltaX > minX && deltaX < maxX && deltaY > minY && deltaY < maxY && deltaZ > minZ && deltaZ < maxZ) {

                            if (currentBlockState.is(BlockRegistry.NPC_HOUSE_BLOCK) && !blockPos.equals(currentBlockPos)) {
                                return Pair.of(BlockPos.ZERO, "Detected another housing block");
                            }
                            if (currentBlockState.is(Tags.LIGHT_BLOCKS)) {
                                hasLight = true;
                            }
                            if (currentBlockState.is(Tags.TABLE_BLOCKS)) {
                                hasTable = true;
                            }
                            if (currentBlockState.is(Tags.CHAIR_BLOCKS)) {
                                hasChair = true;
                            }
                            if (currentBlockState.isAir() && !hasSpace && level.getBlockState(currentBlockPos.above()).isAir()) {
                                validHomePosition = currentBlockPos.above();
                                hasSpace = true;
                            }
                        }
                    }
                }
            }
            if (!hasLight) {
                return Pair.of(BlockPos.ZERO, "light is missing");
            }
            if (!hasTable) {
                return Pair.of(BlockPos.ZERO, "table is missing");
            }
            if (!hasChair) {
                return Pair.of(BlockPos.ZERO, "chair is missing");
            }
            if (!hasSpace) {
                return Pair.of(BlockPos.ZERO, "not enough space");
            }
            return Pair.of(validHomePosition, "House is valid!");
        }
        return Pair.of(BlockPos.ZERO, "not a npc housing block");
    }
}
