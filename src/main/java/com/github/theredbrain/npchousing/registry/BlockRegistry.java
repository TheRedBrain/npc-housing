package com.github.theredbrain.npchousing.registry;

import com.github.theredbrain.npchousing.NPCHousing;
import com.github.theredbrain.npchousing.block.NPCHousingBlock;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.util.List;

public class BlockRegistry {

    public static ResourceKey<Block> NPC_HOUSE_BLOCK_KEY = ResourceKey.create(Registries.BLOCK, NPCHousing.identifier("npc_house"));
    public static ResourceKey<Item> NPC_HOUSE_ITEM_KEY = ResourceKey.create(Registries.ITEM, NPCHousing.identifier("npc_house"));
    public static final Block NPC_HOUSE_BLOCK = registerBlock(
            NPC_HOUSE_BLOCK_KEY,
            NPC_HOUSE_ITEM_KEY,
            new NPCHousingBlock(
                    BlockBehaviour.Properties.of()
                            .setId(NPC_HOUSE_BLOCK_KEY)
                            .mapColor(MapColor.METAL)
                            .requiresCorrectToolForDrops()
                            .strength(-1.0f, 3600000.0f)
            ), List.of(CreativeModeTabs.FUNCTIONAL_BLOCKS));

    private static Block registerBlock(ResourceKey<Block> block_key, ResourceKey<Item> item_key, Block block, List<ResourceKey<CreativeModeTab>> creativeModeTabList) {
        for (ResourceKey<CreativeModeTab> creativeModeTab : creativeModeTabList) {
            ItemGroupEvents.modifyEntriesEvent(creativeModeTab).register(content -> content.accept(block));
        }
        Registry.register(BuiltInRegistries.ITEM, item_key, new BlockItem(block, new Item.Properties().setId(item_key)));
        return Registry.register(BuiltInRegistries.BLOCK, block_key, block);
    }

    public static void init() {
    }
}
