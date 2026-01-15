package com.github.theredbrain.npchousing.block.entity;

import com.github.theredbrain.npchousing.NPCHousing;
import com.github.theredbrain.npchousing.core.component.NPCHousingBlockDataComponent;
import com.github.theredbrain.npchousing.registry.EntityRegistry;
import com.github.theredbrain.npchousing.registry.EnvironmentAttributesRegistry;
import com.github.theredbrain.npchousing.registry.Tags;
import com.github.theredbrain.npchousing.world.level.saveddata.ValidNPCHousePositionsSavedData;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class NPCHousingBlockEntity extends BlockEntity {

    private BlockPos npcHomePosition = BlockPos.ZERO;

    private NPCHousingBlockData npcHousingBlockData = NPCHousingBlockData.DEFAULT;

    public NPCHousingBlockEntity(BlockPos pos, BlockState state) {
        super(EntityRegistry.NPC_HOUSING_BLOCK_ENTITY, pos, state);
    }

    @Override
    protected void saveAdditional(ValueOutput valueOutput) {

        if (!this.npcHomePosition.equals(BlockPos.ZERO)) {
            valueOutput.putInt("npcHomePositionX", this.npcHomePosition.getX());
            valueOutput.putInt("npcHomePositionY", this.npcHomePosition.getY());
            valueOutput.putInt("npcHomePositionZ", this.npcHomePosition.getZ());
        } else {
            valueOutput.discard("npcHomePositionX");
            valueOutput.discard("npcHomePositionY");
            valueOutput.discard("npcHomePositionZ");
        }

        valueOutput.store("npcHousingBlockData", NPCHousingBlockData.CODEC, this.npcHousingBlockData);

        super.saveAdditional(valueOutput);
    }

    @Override
    protected void loadAdditional(ValueInput valueInput) {

        this.npcHomePosition = new BlockPos(
                Mth.clamp(valueInput.getIntOr("npcHomePositionX", 0), -48, 48),
                Mth.clamp(valueInput.getIntOr("npcHomePositionY", 0), -48, 48),
                Mth.clamp(valueInput.getIntOr("npcHomePositionZ", 0), -48, 48)
        );

        this.npcHousingBlockData = valueInput.read("npcHousingBlockData", NPCHousingBlockData.CODEC).orElse(NPCHousingBlockData.DEFAULT);

        super.loadAdditional(valueInput);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider provider) {
        return this.saveCustomOnly(provider);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, NPCHousingBlockEntity blockEntity) {
        if (level instanceof ServerLevel serverLevel && level.getGameTime() % 80L == 0L) {
            if (serverLevel.environmentAttributes().getValue(EnvironmentAttributesRegistry.NPCS_TELEPORT_TO_HOUSES, pos)) {
                NPCHousing.info("Teleporting NPC to home position: " + blockEntity.getNpcHomePosition());
            }
        }
    }

    @Override
    public void preRemoveSideEffects(BlockPos blockPos, BlockState blockState) {
        // remove entry from housingMap
        if (this.level instanceof ServerLevel serverLevel) {
            ValidNPCHousePositionsSavedData validNPCHousePositionsSavedData = ValidNPCHousePositionsSavedData.getValidNpcHousePositions(serverLevel);

            List<BlockPos> newList = new ArrayList<>();
            for (BlockPos blockPos1 : validNPCHousePositionsSavedData.getValidNpcHousePositions()) {
                if (blockPos.equals(blockPos1)) {
                    newList.add(blockPos);
                }
            }

            validNPCHousePositionsSavedData.setValidNpcHousePositions(newList);

        }
    }

    public BlockPos getNpcHomePosition() {
        return this.npcHomePosition;
    }

    public void setNpcHomePosition(BlockPos npcHomePosition) {
        this.npcHomePosition = npcHomePosition;
    }

    public NPCHousingBlockData getNpcHousingBlockData() {
        return this.npcHousingBlockData;
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter dataComponentGetter) {
        super.applyImplicitComponents(dataComponentGetter);
        this.npcHousingBlockData = dataComponentGetter.getOrDefault(NPCHousing.NPC_HOUSING_BLOCK_DATA, NPCHousingBlockDataComponent.DEFAULT).npc_housing_block_data();
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder builder) {
        super.collectImplicitComponents(builder);
        builder.set(NPCHousing.NPC_HOUSING_BLOCK_DATA, new NPCHousingBlockDataComponent(this.npcHousingBlockData));
    }

    public record NPCHousingBlockData(
            TagKey<Block> wall_blocks,
            TagKey<Block> floor_blocks,
            TagKey<Block> ceiling_blocks,
            Optional<TagKey<Block>> light_blocks,
            Optional<TagKey<Block>> table_blocks,
            Optional<TagKey<Block>> chair_blocks,
            Optional<TagKey<Block>> home_position_marker_blocks
    ) {

        public static final NPCHousingBlockData DEFAULT = new NPCHousingBlockData(
                Tags.WALL_BLOCKS,
                Tags.FLOOR_BLOCKS,
                Tags.CEILING_BLOCKS,
                Optional.of(Tags.LIGHT_BLOCKS),
                Optional.of(Tags.TABLE_BLOCKS),
                Optional.of(Tags.CHAIR_BLOCKS),
                Optional.of(Tags.HOME_POSITION_MARKER_BLOCKS)
        );

        public static final Codec<NPCHousingBlockData> CODEC = RecordCodecBuilder.create(
                instance -> instance.group(
                                TagKey.hashedCodec(Registries.BLOCK).fieldOf("wall_blocks").forGetter(NPCHousingBlockData::wall_blocks),
                                TagKey.hashedCodec(Registries.BLOCK).fieldOf("floor_blocks").forGetter(NPCHousingBlockData::floor_blocks),
                                TagKey.hashedCodec(Registries.BLOCK).fieldOf("ceiling_blocks").forGetter(NPCHousingBlockData::ceiling_blocks),
                                TagKey.hashedCodec(Registries.BLOCK).optionalFieldOf("light_blocks").forGetter(NPCHousingBlockData::light_blocks),
                                TagKey.hashedCodec(Registries.BLOCK).optionalFieldOf("table_blocks").forGetter(NPCHousingBlockData::table_blocks),
                                TagKey.hashedCodec(Registries.BLOCK).optionalFieldOf("chair_blocks").forGetter(NPCHousingBlockData::chair_blocks),
                                TagKey.hashedCodec(Registries.BLOCK).optionalFieldOf("home_position_marker_blocks").forGetter(NPCHousingBlockData::home_position_marker_blocks)
                        )
                        .apply(instance, NPCHousingBlockData::new)
        );

        public static final StreamCodec<RegistryFriendlyByteBuf, NPCHousingBlockData> STREAM_CODEC = StreamCodec.composite(
                TagKey.streamCodec(Registries.BLOCK),
                NPCHousingBlockData::wall_blocks,
                TagKey.streamCodec(Registries.BLOCK),
                NPCHousingBlockData::floor_blocks,
                TagKey.streamCodec(Registries.BLOCK),
                NPCHousingBlockData::ceiling_blocks,
                TagKey.streamCodec(Registries.BLOCK).apply(ByteBufCodecs::optional),
                NPCHousingBlockData::light_blocks,
                TagKey.streamCodec(Registries.BLOCK).apply(ByteBufCodecs::optional),
                NPCHousingBlockData::table_blocks,
                TagKey.streamCodec(Registries.BLOCK).apply(ByteBufCodecs::optional),
                NPCHousingBlockData::chair_blocks,
                TagKey.streamCodec(Registries.BLOCK).apply(ByteBufCodecs::optional),
                NPCHousingBlockData::home_position_marker_blocks,
                NPCHousingBlockData::new
        );
    }

}
