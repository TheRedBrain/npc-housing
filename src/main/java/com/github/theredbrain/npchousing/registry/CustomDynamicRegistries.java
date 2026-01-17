package com.github.theredbrain.npchousing.registry;

import com.github.theredbrain.npchousing.data.HousedNPC;
import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

public class CustomDynamicRegistries {
    public static final ResourceKey<Registry<HousedNPC>> HOUSED_NPC_REGISTRY_KEY = ResourceKey.createRegistryKey(Identifier.withDefaultNamespace("housed_npc"));

    public static void init() {
        DynamicRegistries.registerSynced(HOUSED_NPC_REGISTRY_KEY, HousedNPC.CODEC);
    }
}
