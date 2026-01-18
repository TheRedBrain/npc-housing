package com.github.theredbrain.npchousing.world.entity.passive;

import com.github.theredbrain.npchousing.NPCHousing;
import com.github.theredbrain.npchousing.logic.npcstates.NPCState;
import com.github.theredbrain.npchousing.logic.npcstates.NPCStatesHelper;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.npc.villager.VillagerDataHolder;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.npc.villager.VillagerType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

public class HousedNPCEntity extends Mob implements VillagerDataHolder {
    private static final EntityDataAccessor<Integer> DATA_UNHAPPY_COUNTER = SynchedEntityData.defineId(HousedNPCEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<VillagerData> DATA_VILLAGER_DATA = SynchedEntityData.defineId(HousedNPCEntity.class, EntityDataSerializers.VILLAGER_DATA);
    private static final EntityDataAccessor<String> DATA_HOUSED_NPC_ID = SynchedEntityData.defineId(HousedNPCEntity.class, EntityDataSerializers.STRING);

    public HousedNPCEntity(EntityType<? extends HousedNPCEntity> entityType, Level level) {
        super(entityType, level);
        this.setVillagerData(this.getVillagerData()/*.withType(level.registryAccess().getOrThrow(VillagerType.PLAINS)).withProfession(level.registryAccess(), VillagerProfession.NONE)*/);
        this.setHousedNPCId(this.getHousedNPCId()/*.withType(level.registryAccess().getOrThrow(VillagerType.PLAINS)).withProfession(level.registryAccess(), VillagerProfession.NONE)*/);
    }
//    public HousedNPC(EntityType<? extends HousedNPC> entityType, Level level) {
//        this(entityType, level, VillagerType.PLAINS);
//    }
//
//    public HousedNPC(EntityType<? extends HousedNPC> entityType, Level level, ResourceKey<VillagerType> resourceKey) {
//        this(entityType, level, level.registryAccess().getOrThrow(resourceKey));
//    }
//
//    public HousedNPC(EntityType<? extends HousedNPC> entityType, Level level, Holder<VillagerType> holder) {
//        super(entityType, level);

    /// /        this.getNavigation().setCanOpenDoors(true);
    /// /        this.getNavigation().setCanFloat(true);
    /// /        this.getNavigation().setRequiredPathLength(48.0F);
    /// /        this.setCanPickUpLoot(true);
//        this.setVillagerData(this.getVillagerData().withType(holder).withProfession(level.registryAccess(), VillagerProfession.NONE));
//    }
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.5);
    }

    @Override
    protected void customServerAiStep(ServerLevel serverLevel) {
//        ProfilerFiller profilerFiller = Profiler.get();
//        profilerFiller.push("villagerBrain");
//        this.getBrain().tick(serverLevel, this);
//        profilerFiller.pop();
//        if (this.assignProfessionWhenSpawned) {
//            this.assignProfessionWhenSpawned = false;
//        }
//
//        if (!this.isTrading() && this.updateMerchantTimer > 0) {
//            this.updateMerchantTimer--;
//            if (this.updateMerchantTimer <= 0) {
//                if (this.increaseProfessionLevelOnUpdate) {
//                    this.increaseMerchantCareer(serverLevel);
//                    this.increaseProfessionLevelOnUpdate = false;
//                }
//
//                this.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 0));
//            }
//        }
//
//        if (this.lastTradedPlayer != null) {
//            serverLevel.onReputationEvent(ReputationEventType.TRADE, this.lastTradedPlayer, this);
//            serverLevel.broadcastEntityEvent(this, (byte)14);
//            this.lastTradedPlayer = null;
//        }
//
//        if (!this.isNoAi() && this.random.nextInt(100) == 0) {
//            Raid raid = serverLevel.getRaidAt(this.blockPosition());
//            if (raid != null && raid.isActive() && !raid.isOver()) {
//                serverLevel.broadcastEntityEvent(this, (byte)42);
//            }
//        }
//
//        if (this.getVillagerData().profession().is(VillagerProfession.NONE) && this.isTrading()) {
//            this.stopTrading();
//        }

        super.customServerAiStep(serverLevel);

//        NPCHousing.sendDebuggingMessage("housedNPCEntity at " + this.blockPosition().toShortString(), null);

        NPCState npcState = NPCStatesHelper.getNPCState(serverLevel, this.getHousedNPCId());

        if (npcState != null) {

            if (!Objects.equals(npcState.uuid_string(), this.stringUUID)) {
                // set npcId to "" to prevent npc despawning behaviour
                this.setHousedNPCId("");

                this.discard();
            }

            // check should_despawn
            if (npcState.should_despawn()) {
                this.discard();
            }

        } else {
            this.setHousedNPCId("");
            this.discard();
        }

    }

    @Override
    public void onRemoval(Entity.RemovalReason removalReason) {
        super.onRemoval(removalReason);

        if (removalReason.shouldDestroy() && this.level() instanceof ServerLevel serverLevel && !this.getHousedNPCId().isEmpty()) {

            NPCStatesHelper.afterNPCEntityDespawn(serverLevel, this.getHousedNPCId());
        }
    }

    @Override
    public void tick() {

        super.tick();
        if (this.getUnhappyCounter() > 0) {
            this.setUnhappyCounter(this.getUnhappyCounter() - 1);
        }

    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand interactionHand) {
//        ItemStack itemStack = player.getItemInHand(interactionHand);
//        if (itemStack.is(Items.VILLAGER_SPAWN_EGG) || !this.isAlive() || this.isTrading() || this.isSleeping()) {
//            return super.mobInteract(player, interactionHand);
//        } else if (this.isBaby()) {
        this.setUnhappy();
//            return InteractionResult.SUCCESS;
//        } else {
//            if (!this.level().isClientSide()) {
//                boolean bl = this.getOffers().isEmpty();
//                if (interactionHand == InteractionHand.MAIN_HAND) {
//                    if (bl) {
//                        this.setUnhappy();
//                    }
//
//                    player.awardStat(Stats.TALKED_TO_VILLAGER);
//                }
//
//                if (bl) {
//                    return InteractionResult.CONSUME;
//                }
//
//                this.startTrading(player);
//            }

        return InteractionResult.SUCCESS;
//        }
    }

    private void setUnhappy() {
        this.setUnhappyCounter(40);
        if (!this.level().isClientSide()) {
            this.makeSound(SoundEvents.VILLAGER_NO);
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_UNHAPPY_COUNTER, 0);
        builder.define(DATA_VILLAGER_DATA, createDefaultVillagerData());
        builder.define(DATA_HOUSED_NPC_ID, "");
    }

    public static VillagerData createDefaultVillagerData() {
        return new VillagerData(
                BuiltInRegistries.VILLAGER_TYPE.getOrThrow(VillagerType.PLAINS), BuiltInRegistries.VILLAGER_PROFESSION.getOrThrow(VillagerProfession.NONE), 1
        );
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput valueOutput) {
        super.addAdditionalSaveData(valueOutput);
        valueOutput.store("VillagerData", VillagerData.CODEC, this.getVillagerData());
        valueOutput.putString("HousedNPCId", this.getHousedNPCId());
//        valueOutput.putByte("FoodLevel", (byte)this.foodLevel);
//        valueOutput.store("Gossips", GossipContainer.CODEC, this.gossips);
//        valueOutput.putInt("Xp", this.villagerXp);
//        valueOutput.putLong("LastRestock", this.lastRestockGameTime);
//        valueOutput.putLong("LastGossipDecay", this.lastGossipDecayTime);
//        valueOutput.putInt("RestocksToday", this.numberOfRestocksToday);
//        if (this.assignProfessionWhenSpawned) {
//            valueOutput.putBoolean("AssignProfessionWhenSpawned", true);
//        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput valueInput) {
        super.readAdditionalSaveData(valueInput);
        this.entityData.set(DATA_VILLAGER_DATA, (VillagerData) valueInput.read("VillagerData", VillagerData.CODEC).orElseGet(Villager::createDefaultVillagerData));
        this.entityData.set(DATA_HOUSED_NPC_ID, valueInput.getString("HousedNPCId").orElse(""));
//        this.foodLevel = valueInput.getByteOr("FoodLevel", (byte)0);
//        this.gossips.clear();
//        valueInput.read("Gossips", GossipContainer.CODEC).ifPresent(this.gossips::putAll);
//        this.villagerXp = valueInput.getIntOr("Xp", 0);
//        this.lastRestockGameTime = valueInput.getLongOr("LastRestock", 0L);
//        this.lastGossipDecayTime = valueInput.getLongOr("LastGossipDecay", 0L);
//        if (this.level() instanceof ServerLevel) {
//            this.refreshBrain((ServerLevel)this.level());
//        }
//
//        this.numberOfRestocksToday = valueInput.getIntOr("RestocksToday", 0);
//        this.assignProfessionWhenSpawned = valueInput.getBooleanOr("AssignProfessionWhenSpawned", false);
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        if (this.isSleeping()) {
            return null;
        } else {
            return /*this.isTrading() ? SoundEvents.VILLAGER_TRADE : */SoundEvents.VILLAGER_AMBIENT;
        }
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.VILLAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.VILLAGER_DEATH;
    }

    public int getUnhappyCounter() {
        return this.entityData.get(DATA_UNHAPPY_COUNTER);
    }

    public void setUnhappyCounter(int i) {
        this.entityData.set(DATA_UNHAPPY_COUNTER, i);
    }

    @Override
    public void setVillagerData(VillagerData villagerData) {
        this.entityData.set(DATA_VILLAGER_DATA, villagerData);
    }

    @Override
    public VillagerData getVillagerData() {
        return this.entityData.get(DATA_VILLAGER_DATA);
    }

    public void setHousedNPCId(String npcId) {
        this.entityData.set(DATA_HOUSED_NPC_ID, npcId);
    }

    public String getHousedNPCId() {
        return this.entityData.get(DATA_HOUSED_NPC_ID);
    }

    @Nullable
    @Override
    public <T> T get(DataComponentType<? extends T> dataComponentType) {
        return dataComponentType == DataComponents.VILLAGER_VARIANT
                ? castComponentValue((DataComponentType<T>) dataComponentType, this.getVillagerData().type())
                : super.get(dataComponentType);
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter dataComponentGetter) {
        this.applyImplicitComponentIfPresent(dataComponentGetter, DataComponents.VILLAGER_VARIANT);
        super.applyImplicitComponents(dataComponentGetter);
    }

    @Override
    protected <T> boolean applyImplicitComponent(DataComponentType<T> dataComponentType, T object) {
        if (dataComponentType == DataComponents.VILLAGER_VARIANT) {
            Holder<VillagerType> holder = castComponentValue(DataComponents.VILLAGER_VARIANT, object);
            this.setVillagerData(this.getVillagerData().withType(holder));
            return true;
        } else {
            return super.applyImplicitComponent(dataComponentType, object);
        }
    }
}
