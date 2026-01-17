package com.github.theredbrain.npchousing.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.npc.villager.VillagerType;

import java.util.List;

public record HousedNPC(
        int maxDespawnCounter,
        List<String> possibleFirstNames,
        String dialogueIdentifier,
        boolean canBeAttackedByPlayer,
        boolean defendsThemSelf,
        String unlockAdvancement,
        Holder<VillagerType> villagerType,
        Holder<VillagerProfession> villagerProfession
) {

    public static final HousedNPC DEFAULT = new HousedNPC(0, List.of(), "", false, true, "", BuiltInRegistries.VILLAGER_TYPE.getOrThrow(VillagerType.PLAINS), BuiltInRegistries.VILLAGER_PROFESSION.getOrThrow(VillagerProfession.NONE));

    public static final Codec<HousedNPC> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.optionalFieldOf("maxDespawnCounter", 0).forGetter(x -> x.maxDespawnCounter),
            Codec.STRING.listOf().optionalFieldOf("possibleFirstNames", List.of()).forGetter(x -> x.possibleFirstNames),
            Codec.STRING.optionalFieldOf("dialogueIdentifier", "").forGetter(x -> x.dialogueIdentifier),
            Codec.BOOL.optionalFieldOf("canBeAttackedByPlayer", false).forGetter(x -> x.canBeAttackedByPlayer),
            Codec.BOOL.optionalFieldOf("defendsThemSelf", true).forGetter(x -> x.defendsThemSelf),
            Codec.STRING.optionalFieldOf("unlockAdvancement", "").forGetter(x -> x.unlockAdvancement),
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
    ).apply(instance, HousedNPC::new));

    public HousedNPC(
            int maxDespawnCounter,
            List<String> possibleFirstNames,
            String dialogueIdentifier,
            boolean canBeAttackedByPlayer,
            boolean defendsThemSelf,
            String unlockAdvancement,
            Holder<VillagerType> villagerType,
            Holder<VillagerProfession> villagerProfession
    ) {
        this.maxDespawnCounter = maxDespawnCounter;
        this.possibleFirstNames = possibleFirstNames != null ? possibleFirstNames : List.of();
        this.dialogueIdentifier = dialogueIdentifier != null ? dialogueIdentifier : "";
        this.canBeAttackedByPlayer = canBeAttackedByPlayer;
        this.defendsThemSelf = defendsThemSelf;
        this.unlockAdvancement = unlockAdvancement != null ? unlockAdvancement : "";
        this.villagerType = villagerType;
        this.villagerProfession = villagerProfession;
    }

}
