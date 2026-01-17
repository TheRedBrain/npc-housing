package com.github.theredbrain.npchousing.registry;

import com.github.theredbrain.npchousing.NPCHousing;
import com.github.theredbrain.npchousing.block.entity.NPCHousingBlockEntity;
import com.github.theredbrain.npchousing.world.entity.passive.HousedNPCEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class EntityRegistry {

    public static BlockEntityType<NPCHousingBlockEntity> NPC_HOUSING_BLOCK_ENTITY;

    public static EntityType<HousedNPCEntity> HOUSED_NPC_ENTITY_TYPE;

    private static <T extends Entity> EntityType<T> register(ResourceKey<EntityType<?>> resourceKey, EntityType.Builder<T> builder) {
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, resourceKey, builder.build(resourceKey));
    }

    public static void init() {
        registerEntityAttributes();
    }

    public static void registerEntityAttributes() {
        FabricDefaultAttributeRegistry.register(EntityRegistry.HOUSED_NPC_ENTITY_TYPE, HousedNPCEntity.createAttributes());
    }

    static {

        NPC_HOUSING_BLOCK_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
                NPCHousing.identifier("npc_housing_block"),
                FabricBlockEntityTypeBuilder.create(NPCHousingBlockEntity::new, BlockRegistry.NPC_HOUSE_BLOCK).build());

        HOUSED_NPC_ENTITY_TYPE = register(
                ResourceKey.create(Registries.ENTITY_TYPE, NPCHousing.identifier("housed_npc")),
                EntityType.Builder.of(HousedNPCEntity::new, MobCategory.MISC).sized(0.6F, 1.95F).eyeHeight(1.62F).clientTrackingRange(10));

    }
}
