package com.github.theredbrain.npchousing.client.renderer.entity;

import com.github.theredbrain.npchousing.world.entity.passive.HousedNPCEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.npc.VillagerModel;
import net.minecraft.client.renderer.entity.AgeableMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.CrossedArmsItemLayer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.VillagerProfessionLayer;
import net.minecraft.client.renderer.entity.state.HoldingEntityRenderState;
import net.minecraft.client.renderer.entity.state.VillagerRenderState;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public class HousedNPCRenderer extends AgeableMobRenderer<HousedNPCEntity, VillagerRenderState, VillagerModel> {
    private static final Identifier VILLAGER_BASE_SKIN = Identifier.withDefaultNamespace("textures/entity/villager/villager.png");
    public static final CustomHeadLayer.Transforms CUSTOM_HEAD_TRANSFORMS = new CustomHeadLayer.Transforms(-0.1171875F, -0.07421875F, 1.0F);

    public HousedNPCRenderer(EntityRendererProvider.Context context) {
        super(context, new VillagerModel(context.bakeLayer(ModelLayers.VILLAGER)), new VillagerModel(context.bakeLayer(ModelLayers.VILLAGER_BABY)), 0.5F);
        this.addLayer(new CustomHeadLayer<>(this, context.getModelSet(), context.getPlayerSkinRenderCache(), CUSTOM_HEAD_TRANSFORMS));
        this.addLayer(
                new VillagerProfessionLayer<>(
                        this,
                        context.getResourceManager(),
                        "villager",
                        new VillagerModel(context.bakeLayer(ModelLayers.VILLAGER_NO_HAT)),
                        new VillagerModel(context.bakeLayer(ModelLayers.VILLAGER_BABY_NO_HAT))
                )
        );
        this.addLayer(new CrossedArmsItemLayer<>(this));
    }

    public Identifier getTextureLocation(VillagerRenderState villagerRenderState) {
        return VILLAGER_BASE_SKIN;
    }

    protected float getShadowRadius(VillagerRenderState villagerRenderState) {
        float f = super.getShadowRadius(villagerRenderState);
        return villagerRenderState.isBaby ? f * 0.5F : f;
    }

    public VillagerRenderState createRenderState() {
        return new VillagerRenderState();
    }

    public void extractRenderState(HousedNPCEntity housedNPCEntity, VillagerRenderState villagerRenderState, float f) {
        super.extractRenderState(housedNPCEntity, villagerRenderState, f);
        HoldingEntityRenderState.extractHoldingEntityRenderState(housedNPCEntity, villagerRenderState, this.itemModelResolver);
        villagerRenderState.isUnhappy = housedNPCEntity.getUnhappyCounter() > 0;
        villagerRenderState.villagerData = housedNPCEntity.getVillagerData();
    }
}
