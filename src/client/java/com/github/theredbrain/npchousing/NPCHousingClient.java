package com.github.theredbrain.npchousing;

import com.github.theredbrain.npchousing.client.renderer.entity.HousedNPCRenderer;
import com.github.theredbrain.npchousing.registry.EntityRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.entity.EntityRenderers;

public class NPCHousingClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        registerEntityRenderer();
    }

    private void registerEntityRenderer() {
        EntityRenderers.register(EntityRegistry.HOUSED_NPC_ENTITY_TYPE, HousedNPCRenderer::new);
    }
}