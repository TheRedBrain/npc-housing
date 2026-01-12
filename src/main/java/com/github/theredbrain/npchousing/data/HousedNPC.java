package com.github.theredbrain.npchousing.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.List;

public record HousedNPC(
        int maxDespawnCounter,
        List<String> possibleFirstNames,
        String dialogueIdentifier,
        boolean canBeAttackedByPlayer,
        boolean defendsThemSelf,
        String unlockAdvancement
) {

    public static final Codec<HousedNPC> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.optionalFieldOf("maxDespawnCounter", 0).forGetter(x -> x.maxDespawnCounter),
            Codec.STRING.listOf().optionalFieldOf("possibleFirstNames", List.of()).forGetter(x -> x.possibleFirstNames),
            Codec.STRING.optionalFieldOf("dialogueIdentifier", "").forGetter(x -> x.dialogueIdentifier),
            Codec.BOOL.optionalFieldOf("canBeAttackedByPlayer", false).forGetter(x -> x.canBeAttackedByPlayer),
            Codec.BOOL.optionalFieldOf("defendsThemSelf", true).forGetter(x -> x.defendsThemSelf),
            Codec.STRING.optionalFieldOf("unlockAdvancement", null).forGetter(x -> x.unlockAdvancement)
    ).apply(instance, HousedNPC::new));

    public HousedNPC(
            int maxDespawnCounter,
            List<String> possibleFirstNames,
            String dialogueIdentifier,
            boolean canBeAttackedByPlayer,
            boolean defendsThemSelf,
            String unlockAdvancement
    ) {
        this.maxDespawnCounter = maxDespawnCounter;
        this.possibleFirstNames = possibleFirstNames != null ? possibleFirstNames : List.of();
        this.dialogueIdentifier = dialogueIdentifier != null ? dialogueIdentifier : "";
        this.canBeAttackedByPlayer = canBeAttackedByPlayer;
        this.defendsThemSelf = defendsThemSelf;
        this.unlockAdvancement = unlockAdvancement != null ? unlockAdvancement : "";
    }

}
