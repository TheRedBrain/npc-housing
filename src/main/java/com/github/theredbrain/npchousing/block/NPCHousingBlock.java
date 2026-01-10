package com.github.theredbrain.npchousing.block;

import com.github.theredbrain.npchousing.block.entity.NPCHousingBlockEntity;
import com.github.theredbrain.npchousing.registry.EntityRegistry;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class NPCHousingBlock extends /*Rotated*/BaseEntityBlock {
    public static final MapCodec<NPCHousingBlock> CODEC = simpleCodec(NPCHousingBlock::new);

    public NPCHousingBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<NPCHousingBlock> codec() {
        return CODEC;
    }

    @Override
    public @org.jspecify.annotations.Nullable BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new NPCHousingBlockEntity(blockPos, blockState);
    }

    public <T extends BlockEntity> @org.jspecify.annotations.Nullable BlockEntityTicker<T> getTicker(Level level, BlockState blockState, BlockEntityType<T> blockEntityType) {
        return createTickerHelper(blockEntityType, EntityRegistry.NPC_HOUSING_BLOCK_ENTITY, NPCHousingBlockEntity::tick);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState blockState, Level level, BlockPos blockPos, Player player, BlockHitResult blockHitResult) {
        if (!level.isClientSide()) {
            player.openMenu(blockState.getMenuProvider(level, blockPos));
            player.awardStat(Stats.INTERACT_WITH_ANVIL);
        }
//		if (blockEntity instanceof NPCHousingBlockEntity npcHousingBlockEntity) {
//			((DuckPlayerEntityMixin) player).npchousing$openNPCHousingBlockScreen(npcHousingBlockEntity);
//			return ActionResult.success(world.isClient);
//		}

        return InteractionResult.SUCCESS;
    }

//	@org.jspecify.annotations.Nullable
//	@Override
//	protected MenuProvider getMenuProvider(BlockState blockState, Level level, BlockPos blockPos) {
//		return new SimpleMenuProvider((i, inventory, player) -> new ModularEquipmentForgeMenu(i, inventory, ContainerLevelAccess.create(level, blockPos)), CONTAINER_TITLE);
//	}

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext blockPlaceContext) {
        // TODO remove entry from housingMap

        return super.getStateForPlacement(blockPlaceContext);
    }

    @Override
    protected void onPlace(BlockState blockState, Level level, BlockPos blockPos, BlockState blockState2, boolean bl) {
        // TODO add entry to housingMap

        super.onPlace(blockState, level, blockPos, blockState2, bl);
    }

    private static String getWorldOwnerUUIDString(Level level) {
        if (level != null) {
            String worldRegistryKey = level.dimension().registryKey().identifier().getPath();
            String[] parts = worldRegistryKey.split("_");
            String uuidString = parts[0];
//			if (UUIDUtilities.isStringValidUUID(uuidString)) {
//				return uuidString;
//			}
        }
        return "";
    }

}
