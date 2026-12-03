package com.pocketpal.client;

import net.minecraft.world.entity.EntityType;

/** Every pet you can pick. Flying pets hover by your shoulder; the rest walk beside you. */
enum PetType {
    ALLAY("Allay", "minecraft:allay", true),
    CAT("Cat", "minecraft:cat", false),
    FOX("Fox", "minecraft:fox", false),
    PARROT("Parrot", "minecraft:parrot", true),
    AXOLOTL("Axolotl", "minecraft:axolotl", false),
    FROG("Frog", "minecraft:frog", false),
    BEE("Bee", "minecraft:bee", true),
    WOLF("Wolf Pup", "minecraft:wolf", false),
    RABBIT("Bunny", "minecraft:rabbit", false),
    PANDA("Baby Panda", "minecraft:panda", false),
    SNIFFER("Snifflet", "minecraft:sniffer", false),
    ARMADILLO("Armadillo", "minecraft:armadillo", false),
    OCELOT("Ocelot", "minecraft:ocelot", false),
    CHICKEN("Chick", "minecraft:chicken", false),
    PIG("Piglet", "minecraft:pig", false),
    TURTLE("Turtle", "minecraft:turtle", false);

    final String displayName;
    final String entityId;
    final boolean flying;

    PetType(String displayName, String entityId, boolean flying) {
        this.displayName = displayName;
        this.entityId = entityId;
        this.flying = flying;
    }

    /** Looks the mob type up by its id, e.g. "minecraft:allay". */
    EntityType<?> type() {
        return EntityType.byString(entityId).orElse(null);
    }

    static PetType fromName(String name) {
        for (PetType t : values()) {
            if (t.name().equalsIgnoreCase(name)) return t;
        }
        return ALLAY;
    }

    PetType next() {
        PetType[] all = values();
        return all[(ordinal() + 1) % all.length];
    }
}
