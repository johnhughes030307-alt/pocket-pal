package com.pocketpal.client;

import net.minecraft.world.entity.EntityType;

/** Every pet you can pick. Flying pets hover by your shoulder; the rest walk beside you. */
enum PetType {
    ALLAY("Allay", EntityType.ALLAY, true),
    CAT("Cat", EntityType.CAT, false),
    FOX("Fox", EntityType.FOX, false),
    PARROT("Parrot", EntityType.PARROT, true),
    AXOLOTL("Axolotl", EntityType.AXOLOTL, false),
    FROG("Frog", EntityType.FROG, false),
    BEE("Bee", EntityType.BEE, true),
    WOLF("Wolf Pup", EntityType.WOLF, false),
    RABBIT("Bunny", EntityType.RABBIT, false),
    PANDA("Baby Panda", EntityType.PANDA, false),
    SNIFFER("Snifflet", EntityType.SNIFFER, false),
    ARMADILLO("Armadillo", EntityType.ARMADILLO, false),
    OCELOT("Ocelot", EntityType.OCELOT, false),
    CHICKEN("Chick", EntityType.CHICKEN, false),
    PIG("Piglet", EntityType.PIG, false),
    TURTLE("Turtle", EntityType.TURTLE, false);

    final String displayName;
    final EntityType<?> type;
    final boolean flying;

    PetType(String displayName, EntityType<?> type, boolean flying) {
        this.displayName = displayName;
        this.type = type;
        this.flying = flying;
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
