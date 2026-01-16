package com.github.theredbrain.npchousing.logic.npc_houses;

import com.github.theredbrain.npchousing.block.entity.NPCHousingBlockEntity;
import com.github.theredbrain.npchousing.registry.BlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.apache.commons.lang3.tuple.Pair;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class NPCHousesHelper {

    /**
     * Returns a {@link BlockPos}, {@link String} pair representing the home position for an NPC staying in the house. BlockPos.ZERO means that either the house is invalid or that no valid home_position was found. The string is used as feedback message.
     *
     * @return a {@code BlockPos} representing the home position for an NPC staying in the house
     */
    public static Pair<BlockPos, String> getValidHomePosition(ServerLevel level, BlockPos blockPos) {
        if (level.getBlockEntity(blockPos) instanceof NPCHousingBlockEntity npcHousingBlockEntity) {

            NPCHousingBlockEntity.NPCHousingBlockSettingsData npcHousingBlockSettingsData = npcHousingBlockEntity.getNpcHousingBlockSettingsData();
            TagKey<Block> wall_blocks = npcHousingBlockSettingsData.wall_blocks();
            TagKey<Block> floor_blocks = npcHousingBlockSettingsData.floor_blocks();
            TagKey<Block> ceiling_blocks = npcHousingBlockSettingsData.ceiling_blocks();
            Optional<TagKey<Block>> light_blocks = npcHousingBlockSettingsData.light_blocks();
            Optional<TagKey<Block>> table_blocks = npcHousingBlockSettingsData.table_blocks();
            Optional<TagKey<Block>> chair_blocks = npcHousingBlockSettingsData.chair_blocks();
            Optional<TagKey<Block>> home_position_marker_blocks = npcHousingBlockSettingsData.home_position_marker_blocks();
            int minX = 0;
            int maxX = 0;
            int minY = 0;
            int maxY = 0;
            int minZ = 0;
            int maxZ = 0;

            // first check for house dimensions
            for (int i = 1; i < 10; i++) {
                if (minX == 0 && level.getBlockState(blockPos.west(i)).is(wall_blocks)) {
                    minX = -i;
                }
                if (maxX == 0 && level.getBlockState(blockPos.east(i)).is(wall_blocks)) {
                    maxX = i;
                }
                if (minY == 0 && level.getBlockState(blockPos.below(i)).is(floor_blocks)) {
                    minY = -i;
                }
                if (maxY == 0 && level.getBlockState(blockPos.above(i)).is(ceiling_blocks)) {
                    maxY = i;
                }
                if (minZ == 0 && level.getBlockState(blockPos.north(i)).is(wall_blocks)) {
                    minZ = -i;
                }
                if (maxZ == 0 && level.getBlockState(blockPos.south(i)).is(wall_blocks)) {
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
            List<BlockPos> markerBlockPositions = new ArrayList<>();

            for (int deltaX = minX; deltaX <= maxX; deltaX++) {
                for (int deltaY = minY; deltaY <= maxY; deltaY++) {
                    for (int deltaZ = minZ; deltaZ <= maxZ; deltaZ++) {
                        BlockPos currentBlockPos = blockPos.offset(deltaX, deltaY, deltaZ);
                        BlockState currentBlockState = level.getBlockState(currentBlockPos);

                        if (home_position_marker_blocks.isPresent() && currentBlockState.is(home_position_marker_blocks.get())) {
                            markerBlockPositions.add(new BlockPos(currentBlockPos));
                        }
                        if ((deltaX == minX || deltaX == maxX) && deltaY > minY && deltaY < maxY && deltaZ > minZ && deltaZ < maxZ) {
                            if (!currentBlockState.is(wall_blocks)) {
                                return Pair.of(BlockPos.ZERO, "invalid wall blocks in east or west wall");
                            }
                        }
                        if (deltaX > minX && deltaX < maxX && deltaZ > minZ && deltaZ < maxZ) {
                            if (deltaY == minY && !currentBlockState.is(floor_blocks)) {
                                return Pair.of(BlockPos.ZERO, "invalid floor blocks");
                            } else if (deltaY == maxY && !currentBlockState.is(ceiling_blocks)) {
                                return Pair.of(BlockPos.ZERO, "invalid ceiling blocks");
                            }
                        }
                        if (deltaX > minX && deltaX < maxX && deltaY > minY && deltaY < maxY && (deltaZ == minZ || deltaZ == maxZ)) {
                            if (!currentBlockState.is(wall_blocks)) {
                                return Pair.of(BlockPos.ZERO, "invalid wall blocks in south or north wall");
                            }
                        }
                        if (deltaX > minX && deltaX < maxX && deltaY > minY && deltaY < maxY && deltaZ > minZ && deltaZ < maxZ) {

                            if (currentBlockState.is(BlockRegistry.NPC_HOUSE_BLOCK) && !blockPos.equals(currentBlockPos)) {
                                return Pair.of(BlockPos.ZERO, "Detected another housing block");
                            }
                            if (light_blocks.isPresent() && currentBlockState.is(light_blocks.get())) {
                                hasLight = true;
                            }
                            if (table_blocks.isPresent() && currentBlockState.is(table_blocks.get())) {
                                hasTable = true;
                            }
                            if (chair_blocks.isPresent() && currentBlockState.is(chair_blocks.get())) {
                                hasChair = true;
                            }
                            if (home_position_marker_blocks.isEmpty() && currentBlockState.isAir() && !hasSpace && level.getBlockState(currentBlockPos.above()).isAir()) {
                                validHomePosition = currentBlockPos.above();
                                hasSpace = true;
                            }
                        }
                    }
                }
            }
            if (!markerBlockPositions.isEmpty()) {
                int index = 0;
                while (validHomePosition.equals(BlockPos.ZERO) && index < markerBlockPositions.size() && !hasSpace) {
                    BlockPos markerBlockPosition = markerBlockPositions.get(index);
                    if (level.getBlockState(markerBlockPosition.above()).isAir() && level.getBlockState(markerBlockPosition.above(2)).isAir()) {
                        validHomePosition = markerBlockPosition.above();
                        hasSpace = true;
                    }
                    index++;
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
