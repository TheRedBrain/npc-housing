package com.github.theredbrain.npchousing.block.entity;

import com.github.theredbrain.npchousing.NPCHousing;
import com.github.theredbrain.npchousing.block.NPCHousingBlock;
import com.github.theredbrain.npchousing.core.component.NPCHousingBlockSettingsDataComponent;
import com.github.theredbrain.npchousing.data.HousedNPC;
import com.github.theredbrain.npchousing.logic.npcstates.NPCState;
import com.github.theredbrain.npchousing.logic.npcstates.NPCStatesHelper;
import com.github.theredbrain.npchousing.registry.EntityRegistry;
import com.github.theredbrain.npchousing.registry.Tags;
import com.github.theredbrain.npchousing.world.entity.passive.HousedNPCEntity;
import com.github.theredbrain.npchousing.world.level.saveddata.ValidNPCHousePositionsSavedData;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public class NPCHousingBlockEntity extends BlockEntity {

    private static final Logger LOGGER = LogUtils.getLogger();

    private NPCHousingBlockSettingsData npcHousingBlockSettingsData = NPCHousingBlockSettingsData.DEFAULT;

    private HousedNPCData housedNpcData = HousedNPCData.DEFAULT;

    private HousedNPC housedNPC = HousedNPC.DEFAULT;

    private CompoundTag entityTypeCompound;

    public NPCHousingBlockEntity(BlockPos pos, BlockState state) {
        super(EntityRegistry.NPC_HOUSING_BLOCK_ENTITY, pos, state);
        CompoundTag compoundTag = new CompoundTag();
        compoundTag.putString("id", BuiltInRegistries.ENTITY_TYPE.getKey(EntityRegistry.HOUSED_NPC_ENTITY_TYPE).toString());
        this.entityTypeCompound = compoundTag;
    }

    @Override
    protected void saveAdditional(ValueOutput valueOutput) {

        valueOutput.store("npcHousingBlockSettingsData", NPCHousingBlockSettingsData.CODEC, this.npcHousingBlockSettingsData);

        valueOutput.store("npcHousingBlockData", HousedNPCData.CODEC, this.housedNpcData);

        valueOutput.store("EntityTypeCompound", CompoundTag.CODEC, this.entityTypeCompound);

        super.saveAdditional(valueOutput);
    }

    @Override
    protected void loadAdditional(ValueInput valueInput) {

        this.npcHousingBlockSettingsData = valueInput.read("npcHousingBlockSettingsData", NPCHousingBlockSettingsData.CODEC).orElse(NPCHousingBlockSettingsData.DEFAULT);

        this.housedNpcData = valueInput.read("npcHousingBlockData", HousedNPCData.CODEC).orElse(HousedNPCData.DEFAULT);

        this.entityTypeCompound = valueInput.read("EntityTypeCompound", CompoundTag.CODEC).orElse(new CompoundTag());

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

    public static void invalidHouseTick(Level level, BlockPos pos, BlockState state, NPCHousingBlockEntity npcHousingBlockEntity) {
        if (level instanceof ServerLevel serverLevel && level.getGameTime() % 80L == 0L) {

            NPCHousing.info("############# NPCHousingBlockEntity::invalidHouseTick #############");

            NPCHousingBlock.updateHousingBlockStatus(state, serverLevel, pos, null);
        }
    }

    public static void validHouseTick(Level level, BlockPos pos, BlockState state, NPCHousingBlockEntity npcHousingBlockEntity) {
        if (level instanceof ServerLevel serverLevel && level.getGameTime() % 80L == 0L) {

            // check if house is still valid
            if (!NPCHousingBlock.updateHousingBlockStatus(state, serverLevel, pos, null)) {
                return;
            }

            NPCHousing.info("############# NPCHousingBlockEntity::validHouseTick #############");

            HousedNPCData housedNPCData = npcHousingBlockEntity.getHousedNpcData();

            NPCHousing.info("housedNPCData: " + housedNPCData);

            // house is vacant
            if (housedNPCData.npc_id().isEmpty()) {
                NPCHousing.info("house is vacant");
            } else {

                NPCHousing.info("house has owner");

//                if (serverLevel.environmentAttributes().getValue(EnvironmentAttributesRegistry.NPCS_TELEPORT_TO_HOUSES, pos)) {

                NPCState npcState = NPCStatesHelper.getNPCState(serverLevel, housedNPCData.npc_id());

                if (npcState.uuidString().isEmpty()) {
                    // TODO spawn npc at home position
                    NPCHousing.info("relevant npc has not spawned yet");
                    if (npcHousingBlockEntity.spawnEntity()) {
                        NPCHousing.info("spawning successful");
                    } else {
                        NPCHousing.info("spawning unsuccessful");
                    }
                } else {
                    try {
                        UUID uuid = UUID.fromString(npcState.uuidString());
                        Entity entity = serverLevel.getEntity(uuid);
                        if (entity instanceof HousedNPCEntity housedNPCEntity) {
                            BlockPos npcHomePosition = npcHousingBlockEntity.getHousedNpcData().npc_home_position();
                            housedNPCEntity.teleportTo(serverLevel, npcHomePosition.getX() + 0.5, npcHomePosition.getY(), npcHomePosition.getZ() + 0.5, Set.of(), 0.0F, 0.0F, true);
                            NPCHousing.info("Teleporting NPC to home position: " + npcHousingBlockEntity.getHousedNpcData().npc_home_position());
                        } else if (entity != null) {
                            NPCHousing.info("NPC House referenced a non-HousedNPC entity. It will be discarded!");
                            entity.discard();
                            NPCStatesHelper.setUUIDString(serverLevel, housedNPCData.npc_id(), "");
                        }
                    } catch (IllegalArgumentException illegalArgumentException) {
                        NPCStatesHelper.setUUIDString(serverLevel, housedNPCData.npc_id(), "");
                        NPCHousing.info("Invalid UUID found in a NPC State! This should not have happened!");
                    }
                }
//                }
            }
        }
    }

    @Override
    public void preRemoveSideEffects(BlockPos blockPos, BlockState blockState) {
        if (this.level instanceof ServerLevel serverLevel) {

            // remove entry from housingMap
            ValidNPCHousePositionsSavedData validNPCHousePositionsSavedData = ValidNPCHousePositionsSavedData.getValidNpcHousePositions(serverLevel);
            List<BlockPos> newList = new ArrayList<>();
            for (BlockPos blockPos1 : validNPCHousePositionsSavedData.getValidNpcHousePositions()) {
                if (blockPos.equals(blockPos1)) {
                    newList.add(blockPos);
                }
            }
            validNPCHousePositionsSavedData.setValidNpcHousePositions(newList);

            // remove home_pos from housed npc
            if (!this.getHousedNpcData().npc_id().isEmpty()) {
                NPCStatesHelper.setHousingBlockPosition(serverLevel, this.getHousedNpcData().npc_id(), new BlockPos(NPCState.DEFAULT_HOUSING_BLOCK_POS));
            }
        }
    }

    protected boolean spawnEntity() {
        if (this.level instanceof ServerLevel serverLevel) {
//            Optional<EntityType<?>> optional = EntityType.fromNbt(this.entityTypeCompound);
//            if (optional.isEmpty()) {
//                return false;

            NPCHousing.info("############# NPCHousingBlockEntity::spawnEntity #############");

            RandomSource randomSource = serverLevel.getRandom();

            try (ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(this::toString, LOGGER)) {
                ValueInput valueInput = TagValueInput.create(scopedCollector, serverLevel.registryAccess(), this.entityTypeCompound);
                Optional<EntityType<?>> optional = EntityType.by(valueInput);
                if (optional.isEmpty()) {

                    NPCHousing.info("optional.isEmpty()");

                    return false;
                }
                BlockPos blockPos = this.getHousedNpcData().npc_home_position();

//            if (serverLevel.getBlockEntity(blockPos) instanceof EntranceDelegationBlockEntity entranceDelegationBlockEntity) {
//                MutablePair<BlockPos, MutablePair<Double, Double>> entrance = entranceDelegationBlockEntity.getTargetEntrance(serverLevel);
//
//                blockPos = entrance.getLeft();
//                yaw = entrance.getRight().getLeft();
//                pitch = entrance.getRight().getRight();
//            }
                double d = (double) blockPos.getX() + 0.5;
                double e = (double) blockPos.getY();
                double f = (double) blockPos.getZ() + 0.5;

                if (!serverLevel.noCollision(EntityRegistry.HOUSED_NPC_ENTITY_TYPE.getSpawnAABB(d, e, f))) return false;
                blockPos = BlockPos.containing(d, e, f);
                Entity entity = EntityType.loadEntityRecursive(valueInput, serverLevel, EntitySpawnReason.SPAWNER, entity1 -> {
                    entity1.snapTo(d, e, f, entity1.getYRot(), entity1.getXRot());
                    return entity1;
                });
                if (entity == null) {

                    NPCHousing.info("entity == null");

                    return false;
                }
//            entity.setBodyYaw((float) yaw);
//            entity.setHeadYaw((float) yaw);
                entity.snapTo(entity.getX(), entity.getY(), entity.getZ(), randomSource.nextFloat() * 360.0F, (float) entity.getXRot());
                if (entity instanceof Mob) {
                    if (this.entityTypeCompound.contains("id")) {
                        ((Mob) entity).finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(entity.blockPosition()), EntitySpawnReason.SPAWNER, null);
                    }

                    // equipment
//                    if (equipment_loot_table resourceKey != null) {
//                        ((Mob) entity).equip(new EquipmentTable(equipment_loot_table, 0.0F));
//                    }
                }
                if (!serverLevel.tryAddFreshEntityWithPassengers(entity)) {

                    NPCHousing.info("!serverLevel.tryAddFreshEntityWithPassengers(entity)");

                    return false;
                }
                serverLevel.levelEvent(2004, blockPos, 0);
                serverLevel.gameEvent(entity, GameEvent.ENTITY_PLACE, blockPos);

                if (entity instanceof HousedNPCEntity housedNPCEntity) {

                    NPCHousing.info("entity instanceof HousedNPCEntity");

                    housedNPCEntity.setVillagerData(new VillagerData(
                            this.housedNPC.villagerType(),
                            this.housedNPC.villagerProfession(),
                            1
                    ));

                    String uuidString = housedNPCEntity.getStringUUID();
                    this.setHousedNpcData(new HousedNPCData(this.getHousedNpcData().npc_home_position(), this.getHousedNpcData().reserved_npc_id(), this.getHousedNpcData().npc_id(), uuidString));
                    NPCStatesHelper.setUUIDString(serverLevel, this.getHousedNpcData().npc_id(), uuidString);

                    // attribute modifiers

//                    this.boundEntityUuid = ((LivingEntity) entity).getUuid();
//
//                    if (!this.entityAttributeModifiers.isEmpty()) {
//                        AttributeContainer attributeContainer = ((LivingEntity) entity).getAttributes();
//                        this.entityAttributeModifiers.forEach((attribute, attributeModifier) -> {
//                            EntityAttributeInstance entityAttributeInstance = attributeContainer.getCustomInstance(attribute);
//                            if (entityAttributeInstance != null) {
//                                entityAttributeInstance.removeModifier(attributeModifier);
//                                entityAttributeInstance.addPersistentModifier(attributeModifier);
//                            }
//                            if (attribute == EntityAttributes.GENERIC_MAX_HEALTH) {
//                                ((LivingEntity) entity).setHealth((float) ((LivingEntity) entity).getAttributes().getValue(EntityAttributes.GENERIC_MAX_HEALTH));
//                            }
//                        });
//                    }
//                    if (entity instanceof MobEntity mobEntity) {
//                        ((MobEntity) entity).playSpawnEffects(); // TODO make optional
//
//                        if (this.spawningMode == SpawningMode.BOUND || this.spawningMode == SpawningMode.BOUND_RESPAWN) {
//                            mobEntity.setPersistent();
//                            ((DuckMobEntityMixin) mobEntity).scriptblocks$setControllerBlockPos(this.pos);
//                        }
//
//                        if (!this.useRelayBlockPositionOffset.equals(POSITION_OFFSET_DEFAULT)) {
//                            ((DuckMobEntityMixin) mobEntity).scriptblocks$setUseRelayBlockPos(this.pos.add(this.useRelayBlockPositionOffset));
//                        }
//                    }
                    housedNPCEntity.spawnAnim();
                    housedNPCEntity.setPersistenceRequired();
                }
                return true;
            }
        }
        return false;
    }

    public HousedNPCData getHousedNpcData() {
        return this.housedNpcData;
    }

    public void setHousedNpcData(HousedNPCData housedNpcData) {
        this.housedNpcData = housedNpcData;
        this.setChanged();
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

    // TODO rework default npcs -> what happens when multiple blocks have the same default npc id?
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
