package com.github.theredbrain.npchousing.registry;

import com.github.theredbrain.npchousing.NPCHousing;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.attribute.AttributeTypes;
import net.minecraft.world.attribute.EnvironmentAttribute;

public class EnvironmentAttributesRegistry {
    public static EnvironmentAttribute<Boolean> NPCS_TELEPORT_TO_HOUSES;
    public static EnvironmentAttribute<Boolean> NPCS_WANDER_TO_HOUSES;

    private static <Value> EnvironmentAttribute<Value> register(String string, EnvironmentAttribute.Builder<Value> builder) {
        EnvironmentAttribute<Value> environmentAttribute = builder.build();
        Registry.register(BuiltInRegistries.ENVIRONMENT_ATTRIBUTE, Identifier.fromNamespaceAndPath(NPCHousing.MOD_ID, string), environmentAttribute);
        return environmentAttribute;
    }

    public static void init() {
    }

    static {
        NPCS_TELEPORT_TO_HOUSES = register(
                "gameplay/npcs_teleport_to_houses", EnvironmentAttribute.builder(AttributeTypes.BOOLEAN).defaultValue(false).syncable()
        );
        NPCS_WANDER_TO_HOUSES = register(
                "gameplay/npcs_wander_to_houses", EnvironmentAttribute.builder(AttributeTypes.BOOLEAN).defaultValue(false).syncable()
        );
    }

}
