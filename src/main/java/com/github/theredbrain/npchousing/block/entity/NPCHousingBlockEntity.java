package com.github.theredbrain.npchousing.block.entity;

import com.github.theredbrain.npchousing.registry.EntityRegistry;
import com.github.theredbrain.npchousing.world.level.saveddata.npchouses.ValidNPCHousePositionsSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BoundingBoxRenderable;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class NPCHousingBlockEntity extends BlockEntity implements BoundingBoxRenderable/*RotatedBlockEntity*/ {

    private boolean showInfluenceArea = true;
    private Vec3i influenceAreaDimensions_DEFAULT = new Vec3i(5, 3, 5);//Vec3i.ZERO;
    private Vec3i influenceAreaDimensions;// = new Vec3i(5, 3, 5);//Vec3i.ZERO;
    private BlockPos influenceAreaPositionOffset_DEFAULT = new BlockPos(0, 1, 0);
    private BlockPos influenceAreaPositionOffset = new BlockPos(0, 1, 0);

    public NPCHousingBlockEntity(BlockPos pos, BlockState state) {
        super(EntityRegistry.NPC_HOUSING_BLOCK_ENTITY, pos, state);
        this.influenceAreaDimensions = this.influenceAreaDimensions_DEFAULT;
        this.influenceAreaPositionOffset = this.influenceAreaPositionOffset_DEFAULT;
    }

    @Override
    protected void saveAdditional(ValueOutput valueOutput) {

        valueOutput.putBoolean("showInfluenceArea", this.showInfluenceArea);

        valueOutput.putInt("influenceAreaDimensionsX", this.influenceAreaDimensions.getX());
        valueOutput.putInt("influenceAreaDimensionsY", this.influenceAreaDimensions.getY());
        valueOutput.putInt("influenceAreaDimensionsZ", this.influenceAreaDimensions.getZ());

        valueOutput.putInt("influenceAreaPositionOffsetX", this.influenceAreaPositionOffset.getX());
        valueOutput.putInt("influenceAreaPositionOffsetY", this.influenceAreaPositionOffset.getY());
        valueOutput.putInt("influenceAreaPositionOffsetZ", this.influenceAreaPositionOffset.getZ());

        super.saveAdditional(valueOutput);
    }

    @Override
    protected void loadAdditional(ValueInput valueInput) {

        this.showInfluenceArea = valueInput.getBooleanOr("showInfluenceArea", true);

        int i = Mth.clamp(valueInput.getIntOr("influenceAreaDimensionsX", influenceAreaDimensions_DEFAULT.getX()), 0, 48);
        int j = Mth.clamp(valueInput.getIntOr("influenceAreaDimensionsY", influenceAreaDimensions_DEFAULT.getY()), 0, 48);
        int k = Mth.clamp(valueInput.getIntOr("influenceAreaDimensionsZ", influenceAreaDimensions_DEFAULT.getZ()), 0, 48);
        this.influenceAreaDimensions = new Vec3i(i, j, k);

        int l = Mth.clamp(valueInput.getIntOr("influenceAreaPositionOffsetX", influenceAreaPositionOffset_DEFAULT.getX()), -48, 48);
        int m = Mth.clamp(valueInput.getIntOr("influenceAreaPositionOffsetY", influenceAreaPositionOffset_DEFAULT.getY()), -48, 48);
        int n = Mth.clamp(valueInput.getIntOr("influenceAreaPositionOffsetZ", influenceAreaPositionOffset_DEFAULT.getZ()), -48, 48);
        this.influenceAreaPositionOffset = new BlockPos(l, m, n);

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
        if (!level.isClientSide() && level.getGameTime() % 20L == 0L) {
//			if (blockEntity.hasWorld() && !blockEntity.isOwnerSet && blockEntity.ownerMode == OwnerMode.DIMENSION_OWNER) {
//				blockEntity.ownerUuid = initOwner(blockEntity.world);
//				if (UUIDUtilities.isStringValidUUID(blockEntity.ownerUuid)) {
//					ScriptBlocksMod.info(blockEntity.ownerUuid);
//					blockEntity.isOwnerSet = true;
//				}
//			}

            AABB box = new AABB(
                    pos.getX() + blockEntity.influenceAreaPositionOffset.getX(),
                    pos.getY() + blockEntity.influenceAreaPositionOffset.getY(),
                    pos.getZ() + blockEntity.influenceAreaPositionOffset.getZ(),
                    pos.getX() + blockEntity.influenceAreaPositionOffset.getX() + blockEntity.influenceAreaDimensions.getX(),
                    pos.getY() + blockEntity.influenceAreaPositionOffset.getY() + blockEntity.influenceAreaDimensions.getY(),
                    pos.getZ() + blockEntity.influenceAreaPositionOffset.getZ() + blockEntity.influenceAreaDimensions.getZ()
            );
//			List<PlayerEntity> list = world.getNonSpectatingEntities(PlayerEntity.class, box);
//			Iterator var11 = list.iterator();
//
//			PlayerEntity playerEntity;
//			while (var11.hasNext()) {
//				playerEntity = (PlayerEntity) var11.next();
//
//				String playerName = playerEntity.getName().getString();
//				String playerUuid = playerEntity.getUuidAsString();
//				if (Objects.equals(playerUuid, blockEntity.getOwnerUuid())) {
//					playerEntity.addStatusEffect(new StatusEffectInstance(StatusEffectsRegistry.HOUSING_OWNER_EFFECT, 100, 0, true, false, false));
//				} else if (blockEntity.getCoOwnerList().contains(playerName)) {
//					playerEntity.addStatusEffect(new StatusEffectInstance(StatusEffectsRegistry.HOUSING_CO_OWNER_EFFECT, 100, 0, true, false, false));
//				} else if (blockEntity.getTrustedList().contains(playerName)) {
//					playerEntity.addStatusEffect(new StatusEffectInstance(StatusEffectsRegistry.HOUSING_TRUSTED_EFFECT, 100, 0, true, false, false));
//				} else if (blockEntity.getGuestList().contains(playerName)) {
//					playerEntity.addStatusEffect(new StatusEffectInstance(StatusEffectsRegistry.HOUSING_GUEST_EFFECT, 100, 0, true, false, false));
//				} else {
//					playerEntity.addStatusEffect(new StatusEffectInstance(StatusEffectsRegistry.HOUSING_STRANGER_EFFECT, 100, 0, true, false, false));
//				}
//				ComponentsRegistry.CURRENT_HOUSING_BLOCK_POS.get(playerEntity).setValue(pos);
//			}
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

    public boolean getShowInfluenceArea() {
        return this.showInfluenceArea;
    }

    public boolean setShowInfluenceArea(boolean showInfluenceArea) {
        this.showInfluenceArea = showInfluenceArea;
        return true;
    }

    public Vec3i getInfluenceAreaDimensions() {
        return this.influenceAreaDimensions;
    }

    // TODO check if input is valid
    public boolean setInfluenceAreaDimensions(Vec3i influenceAreaDimensions) {
        this.influenceAreaDimensions = influenceAreaDimensions;
        return true;
    }

    public BlockPos getRestrictBlockBreakingAreaPositionOffset() {
        return this.influenceAreaPositionOffset;
    }

    // TODO check if input is valid
    public boolean setRestrictBlockBreakingAreaPositionOffset(BlockPos influenceAreaPositionOffset) {
        this.influenceAreaPositionOffset = influenceAreaPositionOffset;
        return true;
    }

    public boolean influenceAreaContains(BlockPos pos) {
        return (double) (pos.getX() + 1) > (this.getBlockPos().getX() + this.influenceAreaPositionOffset.getX())
                && (double) pos.getX() < (this.getBlockPos().getX() + this.influenceAreaPositionOffset.getX() + this.influenceAreaDimensions.getX())
                && (double) (pos.getY() + 1) > (this.getBlockPos().getY() + this.influenceAreaPositionOffset.getY())
                && (double) pos.getY() < (this.getBlockPos().getY() + this.influenceAreaPositionOffset.getY() + this.influenceAreaDimensions.getY())
                && (double) (pos.getZ() + 1) > (this.getBlockPos().getZ() + this.influenceAreaPositionOffset.getZ())
                && (double) pos.getZ() < (this.getBlockPos().getZ() + this.influenceAreaPositionOffset.getZ() + this.influenceAreaDimensions.getZ());
    }

//	@Override
//	protected void onRotate(BlockState state) {
//		if (state.getBlock() instanceof RotatedBlockWithEntity) {
//			if (state.get(RotatedBlockWithEntity.ROTATED) != this.rotated) {
//				BlockRotation blockRotation = BlockRotationUtils.calculateRotationFromDifferentRotatedStates(state.get(RotatedBlockWithEntity.ROTATED), this.rotated);
////				this.triggeredBlock.setLeft(BlockRotationUtils.rotateOffsetBlockPos(this.triggeredBlock.getLeft(), blockRotation));
//				MutablePair<BlockPos, Vec3i> offsetArea = BlockRotationUtils.rotateOffsetArea(this.influenceAreaPositionOffset, this.influenceAreaDimensions, blockRotation);
//				this.influenceAreaPositionOffset = offsetArea.getLeft();
//				this.influenceAreaDimensions = offsetArea.getRight();
//				this.rotated = state.get(RotatedBlockWithEntity.ROTATED);
//			}
//			if (state.get(RotatedBlockWithEntity.X_MIRRORED) != this.x_mirrored) {
////				this.triggeredBlock.setLeft(BlockRotationUtils.mirrorOffsetBlockPos(this.triggeredBlock.getLeft(), BlockMirror.FRONT_BACK));
//				MutablePair<BlockPos, Vec3i> offsetArea = BlockRotationUtils.mirrorOffsetArea(this.influenceAreaPositionOffset, this.influenceAreaDimensions, BlockMirror.FRONT_BACK);
//				this.influenceAreaPositionOffset = offsetArea.getLeft();
//				this.influenceAreaDimensions = offsetArea.getRight();
//				this.x_mirrored = state.get(RotatedBlockWithEntity.X_MIRRORED);
//			}
//			if (state.get(RotatedBlockWithEntity.Z_MIRRORED) != this.z_mirrored) {

    /// /				this.triggeredBlock.setLeft(BlockRotationUtils.mirrorOffsetBlockPos(this.triggeredBlock.getLeft(), BlockMirror.LEFT_RIGHT));
//				MutablePair<BlockPos, Vec3i> offsetArea = BlockRotationUtils.mirrorOffsetArea(this.influenceAreaPositionOffset, this.influenceAreaDimensions, BlockMirror.LEFT_RIGHT);
//				this.influenceAreaPositionOffset = offsetArea.getLeft();
//				this.influenceAreaDimensions = offsetArea.getRight();
//				this.z_mirrored = state.get(RotatedBlockWithEntity.Z_MIRRORED);
//			}
//		}
//	}
    public static HouseStatus checkHouseStatus(NPCHousingBlockEntity npcHousingBlockEntity) {
//		if (npcHousingBlockEntity.getWorld() instanceof ServerWorld serverWorld) {
//			Vec3i vec3i = npcHousingBlockEntity.getInfluenceAreaDimensions();
//			int nx = vec3i.getX();
//			int ny = vec3i.getY();
//			int nz = vec3i.getZ();
//
//			// TODO check value boundaries
//
//			boolean hasLight = false;
//			boolean hasChair = false;
//			boolean hasTable = false;
//			boolean hasSpace = false;
//
//			BlockPos blockPos;
//			BlockState blockState;
//			for (int x = 0; x < nx; x++) {
//				for (int y = 0; y < ny; y++) {
//					for (int z = 0; z < nz; z++) {
//						blockPos = npcHousingBlockEntity.pos.add(x, y, z);
//						blockState = serverWorld.getBlockState(blockPos);
//						if ((x == 0 || x == (nx - 1)) && y > 0 && y < (ny - 1) &&  z > 0 && z < (nz - 1)) {
//							if (!blockState.isIn(Tags.WALL_BLOCKS)) {
//								return HouseStatus.INVALID;
//							}
//						}
//						if (x > 0 && x < (nx - 1) && y > 0 && y < (ny - 1) && (z == 0 || z == (nz - 1))) {
//							if (!blockState.isIn(Tags.WALL_BLOCKS)) {
//								return HouseStatus.INVALID;
//							}
//						}
//						if (x > 0 && x < (nx - 1) && (y == 0 || y == (ny - 1)) && z > 0 && z < (nz - 1)) {
//							if (!blockState.isIn(Tags.FLOOR_BLOCKS)) {
//								return HouseStatus.INVALID;
//							}
//						}
//						if (x > 0 && x < (nx - 1) && y > 0 && y < (ny - 1) && z > 0 && z < (nz - 1)) {
//							hasLight = blockState.isIn(Tags.LIGHT_BLOCKS);
//							hasChair = blockState.isIn(Tags.CHAIR_BLOCKS);
//							hasTable = blockState.isIn(Tags.TABLE_BLOCKS);
//						}
//						if (blockState.isAir() && !hasSpace) {
//							hasSpace = serverWorld.getBlockState(npcHousingBlockEntity.pos.add(0, 1, 0)).isAir();
//						}
//					}
//
//				}
//
//			}
//			if (!(hasLight && hasChair && hasTable && hasSpace)) {
//				return HouseStatus.INVALID;
//			}
//		}
        return HouseStatus.IS_CLIENT;
    }

    @Override
    public Mode renderMode() {
        return null;
    }

    @Override
    public RenderableBox getRenderableBox() {
        return null;
    }

    public static enum HouseStatus implements StringRepresentable {
        VALID("valid", true),
        INVALID("invalid", false),
        IS_CLIENT("is_client", false);

        private final String name;
        private final boolean isValid;

        private HouseStatus(String name, boolean isValid) {
            this.name = name;
            this.isValid = isValid;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }

        public boolean isValid() {
            return isValid;
        }

        public static Optional<HouseStatus> byName(String name) {
            return Arrays.stream(HouseStatus.values()).filter(houseStatus -> houseStatus.getSerializedName().equals(name)).findFirst();
        }

        public Component getTranslatedName() {
            return Component.translatable("gui.teleporter_block.spawn_point_type." + this.name);
        }
    }
}
