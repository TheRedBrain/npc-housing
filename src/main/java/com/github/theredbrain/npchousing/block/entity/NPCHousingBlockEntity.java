package com.github.theredbrain.npchousing.block.entity;

import com.github.theredbrain.npchousing.NPCHousing;
import com.github.theredbrain.npchousing.core.component.NPCHousingBlockSettingsDataComponent;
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

    private NPCHousingBlockSettingsData npcHousingBlockSettingsData = NPCHousingBlockSettingsData.DEFAULT;

    private HousedNPCData housedNpcData = HousedNPCData.DEFAULT;

    public NPCHousingBlockEntity(BlockPos pos, BlockState state) {
        super(EntityRegistry.NPC_HOUSING_BLOCK_ENTITY, pos, state);
    }

    @Override
    protected void saveAdditional(ValueOutput valueOutput) {

        valueOutput.store("npcHousingBlockSettingsData", NPCHousingBlockSettingsData.CODEC, this.npcHousingBlockSettingsData);

        valueOutput.store("npcHousingBlockData", HousedNPCData.CODEC, this.housedNpcData);

        super.saveAdditional(valueOutput);
    }

    @Override
    protected void loadAdditional(ValueInput valueInput) {

        this.npcHousingBlockSettingsData = valueInput.read("npcHousingBlockSettingsData", NPCHousingBlockSettingsData.CODEC).orElse(NPCHousingBlockSettingsData.DEFAULT);

        this.housedNpcData = valueInput.read("npcHousingBlockData", HousedNPCData.CODEC).orElse(HousedNPCData.DEFAULT);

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

    public static void tick(Level level, BlockPos pos, BlockState state, NPCHousingBlockEntity npcHousingBlockEntity) {
        if (level instanceof ServerLevel serverLevel && level.getGameTime() % 80L == 0L) {
            if (serverLevel.environmentAttributes().getValue(EnvironmentAttributesRegistry.NPCS_TELEPORT_TO_HOUSES, pos)) {
                NPCHousing.info("Teleporting NPC to home position: " + npcHousingBlockEntity.getHousedNpcData().npc_home_position());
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

    public HousedNPCData getHousedNpcData() {
        return this.housedNpcData;
    }

    public void setHousedNpcData(HousedNPCData housedNpcData) {
        this.housedNpcData = housedNpcData;
    }

    public NPCHousingBlockSettingsData getNpcHousingBlockSettingsData() {
        return this.npcHousingBlockSettingsData;
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter dataComponentGetter) {
        super.applyImplicitComponents(dataComponentGetter);
        this.npcHousingBlockSettingsData = dataComponentGetter.getOrDefault(NPCHousing.NPC_HOUSING_BLOCK_SETTINGS_DATA, NPCHousingBlockSettingsDataComponent.DEFAULT).npc_housing_block_settings_data();
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder builder) {
        super.collectImplicitComponents(builder);
        builder.set(NPCHousing.NPC_HOUSING_BLOCK_SETTINGS_DATA, new NPCHousingBlockSettingsDataComponent(this.npcHousingBlockSettingsData));
    }

    public record NPCHousingBlockSettingsData(
            TagKey<Block> wall_blocks,
            TagKey<Block> floor_blocks,
            TagKey<Block> ceiling_blocks,
            Optional<TagKey<Block>> light_blocks,
            Optional<TagKey<Block>> table_blocks,
            Optional<TagKey<Block>> chair_blocks,
            Optional<TagKey<Block>> home_position_marker_blocks,
            String default_npc_id
    ) {

        public static final NPCHousingBlockSettingsData DEFAULT = new NPCHousingBlockSettingsData(
                Tags.WALL_BLOCKS,
                Tags.FLOOR_BLOCKS,
                Tags.CEILING_BLOCKS,
                Optional.of(Tags.LIGHT_BLOCKS),
                Optional.of(Tags.TABLE_BLOCKS),
                Optional.of(Tags.CHAIR_BLOCKS),
                Optional.of(Tags.HOME_POSITION_MARKER_BLOCKS),
                ""
        );

        public static final Codec<NPCHousingBlockSettingsData> CODEC = RecordCodecBuilder.create(
                instance -> instance.group(
                                TagKey.hashedCodec(Registries.BLOCK).fieldOf("wall_blocks").forGetter(NPCHousingBlockSettingsData::wall_blocks),
                                TagKey.hashedCodec(Registries.BLOCK).fieldOf("floor_blocks").forGetter(NPCHousingBlockSettingsData::floor_blocks),
                                TagKey.hashedCodec(Registries.BLOCK).fieldOf("ceiling_blocks").forGetter(NPCHousingBlockSettingsData::ceiling_blocks),
                                TagKey.hashedCodec(Registries.BLOCK).optionalFieldOf("light_blocks").forGetter(NPCHousingBlockSettingsData::light_blocks),
                                TagKey.hashedCodec(Registries.BLOCK).optionalFieldOf("table_blocks").forGetter(NPCHousingBlockSettingsData::table_blocks),
                                TagKey.hashedCodec(Registries.BLOCK).optionalFieldOf("chair_blocks").forGetter(NPCHousingBlockSettingsData::chair_blocks),
                                TagKey.hashedCodec(Registries.BLOCK).optionalFieldOf("home_position_marker_blocks").forGetter(NPCHousingBlockSettingsData::home_position_marker_blocks),
                                Codec.STRING.fieldOf("default_npc_id").forGetter(NPCHousingBlockSettingsData::default_npc_id)
                        )
                        .apply(instance, NPCHousingBlockSettingsData::new)
        );

        public static final StreamCodec<RegistryFriendlyByteBuf, NPCHousingBlockSettingsData> STREAM_CODEC = StreamCodec.composite(
                TagKey.streamCodec(Registries.BLOCK),
                NPCHousingBlockSettingsData::wall_blocks,
                TagKey.streamCodec(Registries.BLOCK),
                NPCHousingBlockSettingsData::floor_blocks,
                TagKey.streamCodec(Registries.BLOCK),
                NPCHousingBlockSettingsData::ceiling_blocks,
                TagKey.streamCodec(Registries.BLOCK).apply(ByteBufCodecs::optional),
                NPCHousingBlockSettingsData::light_blocks,
                TagKey.streamCodec(Registries.BLOCK).apply(ByteBufCodecs::optional),
                NPCHousingBlockSettingsData::table_blocks,
                TagKey.streamCodec(Registries.BLOCK).apply(ByteBufCodecs::optional),
                NPCHousingBlockSettingsData::chair_blocks,
                TagKey.streamCodec(Registries.BLOCK).apply(ByteBufCodecs::optional),
                NPCHousingBlockSettingsData::home_position_marker_blocks,
                ByteBufCodecs.STRING_UTF8,
                NPCHousingBlockSettingsData::default_npc_id,
                NPCHousingBlockSettingsData::new
        );
    }

    public record HousedNPCData(
            BlockPos npc_home_position,
            String reserved_npc_id,
            String npc_id,
            String npc_uuid_string
    ) {

        public static final HousedNPCData DEFAULT = new HousedNPCData(
                BlockPos.ZERO,
                "",
                "",
                ""
        );

        public static final Codec<HousedNPCData> CODEC = RecordCodecBuilder.create(
                instance -> instance.group(
                                BlockPos.CODEC.fieldOf("npc_home_position").forGetter(HousedNPCData::npc_home_position),
                                Codec.STRING.fieldOf("reserved_npc_id").forGetter(HousedNPCData::npc_id),
                                Codec.STRING.fieldOf("npc_id").forGetter(HousedNPCData::npc_id),
                                Codec.STRING.fieldOf("npc_uuid_string").forGetter(HousedNPCData::npc_uuid_string)
                        )
                        .apply(instance, HousedNPCData::new)
        );

        public static final StreamCodec<RegistryFriendlyByteBuf, HousedNPCData> STREAM_CODEC = StreamCodec.composite(
                BlockPos.STREAM_CODEC,
                HousedNPCData::npc_home_position,
                ByteBufCodecs.STRING_UTF8,
                HousedNPCData::reserved_npc_id,
                ByteBufCodecs.STRING_UTF8,
                HousedNPCData::npc_id,
                ByteBufCodecs.STRING_UTF8,
                HousedNPCData::npc_uuid_string,
                HousedNPCData::new
        );
    }

}
