package com.pocketpal.client;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;

/** Every pet you can pick. Flying pets hover by your shoulder; the rest walk beside you. */
enum PetType {
    ALLAY("Allay", "minecraft:allay", true, ""),
    CAT("Cat", "minecraft:cat", false, "tabby,black,red,siamese,british_shorthair,calico,persian,ragdoll,white,jellie,all_black"),
    FOX("Fox", "minecraft:fox", false, "red,snow"),
    PARROT("Parrot", "minecraft:parrot", true, "red_blue,blue,green,yellow_blue,gray"),
    AXOLOTL("Axolotl", "minecraft:axolotl", false, "lucy,wild,gold,cyan,blue"),
    FROG("Frog", "minecraft:frog", false, "temperate,warm,cold"),
    BEE("Bee", "minecraft:bee", true, ""),
    WOLF("Wolf Pup", "minecraft:wolf", false, "pale,ashen,black,chestnut,rusty,snowy,spotted,striped,woods"),
    RABBIT("Bunny", "minecraft:rabbit", false, "brown,white,black,white_splotched,gold,salt,evil"),
    PANDA("Baby Panda", "minecraft:panda", false, ""),
    SNIFFER("Snifflet", "minecraft:sniffer", false, ""),
    ARMADILLO("Armadillo", "minecraft:armadillo", false, ""),
    OCELOT("Ocelot", "minecraft:ocelot", false, ""),
    CHICKEN("Chick", "minecraft:chicken", false, "temperate,warm,cold"),
    PIG("Piglet", "minecraft:pig", false, "temperate,warm,cold"),
    TURTLE("Turtle", "minecraft:turtle", false, "");

    final String displayName;
    final String entityId;
    final boolean flying;
    /** Built-in Minecraft looks for this pet (empty = just one look). */
    final String[] skins;

    PetType(String displayName, String entityId, boolean flying, String skins) {
        this.displayName = displayName;
        this.entityId = entityId;
        this.flying = flying;
        this.skins = skins.isEmpty() ? new String[0] : skins.split(",");
    }

    /** The data component that holds this mob's look, e.g. "minecraft:cat/variant". */
    String variantComponent() {
        return entityId + "/variant";
    }

    /** Looks the mob type up by its id, e.g. "minecraft:allay". */
    EntityType<?> type() {
        for (EntityType<?> t : BuiltInRegistries.ENTITY_TYPE) {
            Identifier key = BuiltInRegistries.ENTITY_TYPE.getKey(t);
            if (key != null && key.toString().equals(entityId)) return t;
        }
        return null;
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
