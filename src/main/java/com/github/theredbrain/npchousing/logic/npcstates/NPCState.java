package com.github.theredbrain.npchousing.logic.npcstates;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.npc.villager.VillagerType;

public record NPCState(
        String unlock_advancement,
        boolean unlocked,
        String uuid_string,
        String first_name,
        String dialogue_identifier,
        BlockPos reserved_housing_block_pos,
        BlockPos housing_block_pos,
        int max_despawn_counter,
        int despawn_counter,
        boolean should_despawn,
        boolean canBeAttackedByPlayer,
        boolean defendsThemSelf,
        Holder<VillagerType> villagerType,
        Holder<VillagerProfession> villagerProfession
) {

    public static final BlockPos DEFAULT_HOUSING_BLOCK_POS = new BlockPos(0, -100, 0);

    public static final Codec<NPCState> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.optionalFieldOf("unlock_advancement", "").forGetter(x -> x.unlock_advancement),
            Codec.BOOL.optionalFieldOf("unlocked", true).forGetter(x -> x.unlocked),
            Codec.STRING.optionalFieldOf("uuid_string", "").forGetter(x -> x.uuid_string),
            Codec.STRING.optionalFieldOf("first_name", "").forGetter(x -> x.first_name),
            Codec.STRING.optionalFieldOf("dialogue_identifier", "").forGetter(x -> x.dialogue_identifier),
            BlockPos.CODEC.optionalFieldOf("reserved_housing_block_pos", new BlockPos(DEFAULT_HOUSING_BLOCK_POS)).forGetter(x -> x.reserved_housing_block_pos),
            BlockPos.CODEC.optionalFieldOf("housing_block_pos", new BlockPos(DEFAULT_HOUSING_BLOCK_POS)).forGetter(x -> x.housing_block_pos),
            Codec.INT.optionalFieldOf("max_despawn_counter", 0).forGetter(x -> x.max_despawn_counter),
            Codec.INT.optionalFieldOf("despawn_counter", 0).forGetter(x -> x.despawn_counter),
            Codec.BOOL.optionalFieldOf("should_despawn", false).forGetter(x -> x.should_despawn),
            Codec.BOOL.optionalFieldOf("canBeAttackedByPlayer", false).forGetter(x -> x.canBeAttackedByPlayer),
            Codec.BOOL.optionalFieldOf("defendsThemSelf", true).forGetter(x -> x.defendsThemSelf),
            BuiltInRegistries.VILLAGER_TYPE
                    .holderByNameCodec()
                    .fieldOf("villagerType")
                    .orElseGet(() -> BuiltInRegistries.VILLAGER_TYPE.getOrThrow(VillagerType.PLAINS))
                    .forGetter(x -> x.villagerType),
            BuiltInRegistries.VILLAGER_PROFESSION
                    .holderByNameCodec()
                    .fieldOf("villagerProfession")
                    .orElseGet(() -> BuiltInRegistries.VILLAGER_PROFESSION.getOrThrow(VillagerProfession.NONE))
                    .forGetter(x -> x.villagerProfession)
            ).apply(instance, NPCState::new));

    public NPCState(
            String unlock_advancement,
            boolean unlocked,
            String uuid_string,
            String first_name,
            String dialogue_identifier,
            BlockPos reserved_housing_block_pos,
            BlockPos housing_block_pos,
            int max_despawn_counter,
            int despawn_counter,
            boolean should_despawn,
            boolean canBeAttackedByPlayer,
            boolean defendsThemSelf,
            Holder<VillagerType> villagerType,
            Holder<VillagerProfession> villagerProfession
    ) {
        this.unlock_advancement = unlock_advancement != null ? unlock_advancement : "";
        this.unlocked = unlocked;
        this.uuid_string = uuid_string != null ? uuid_string : "";
        this.first_name = first_name != null ? first_name : "";
        this.dialogue_identifier = dialogue_identifier != null ? dialogue_identifier : "";
        this.reserved_housing_block_pos = reserved_housing_block_pos != null ? reserved_housing_block_pos : new BlockPos(DEFAULT_HOUSING_BLOCK_POS);
        this.housing_block_pos = housing_block_pos != null ? housing_block_pos : new BlockPos(DEFAULT_HOUSING_BLOCK_POS);
        this.max_despawn_counter = max_despawn_counter;
        this.despawn_counter = despawn_counter;
        this.should_despawn = should_despawn;
        this.canBeAttackedByPlayer = canBeAttackedByPlayer;
        this.defendsThemSelf = defendsThemSelf;
        this.villagerType = villagerType;
        this.villagerProfession = villagerProfession;
    }

    public boolean hasReservedHouse() {
        return !this.reserved_housing_block_pos.equals(new BlockPos(DEFAULT_HOUSING_BLOCK_POS));
    }

    public boolean isHomeless() {
        return this.housing_block_pos.equals(new BlockPos(DEFAULT_HOUSING_BLOCK_POS));
    }
}