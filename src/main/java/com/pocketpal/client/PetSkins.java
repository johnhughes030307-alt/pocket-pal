package com.pocketpal.client;

import com.google.gson.JsonPrimitive;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import java.util.Optional;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.entity.Entity;

/**
 * Applies a built-in Minecraft look ("variant") to the pet, e.g. a Siamese cat
 * or a blue axolotl. It works by name through the game's own data components,
 * so it doesn't depend on internal class names.
 */
final class PetSkins {
    private PetSkins() {}

    /** Currently chosen skin for a pet type ("" = default look). */
    static String current(PetType type) {
        String s = PalConfig.get().skins.get(type.name());
        if (s == null) return type.skins.length > 0 ? type.skins[0] : "";
        return s;
    }

    /** Move to the next skin for this pet and return its display name. */
    static String cycle(PetType type) {
        if (type.skins.length == 0) return "";
        String now = current(type);
        int i = 0;
        for (int k = 0; k < type.skins.length; k++) {
            if (type.skins[k].equals(now)) i = k;
        }
        String next = type.skins[(i + 1) % type.skins.length];
        PalConfig.get().skins.put(type.name(), next);
        PalConfig.save();
        return pretty(next);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    static void apply(Entity pet, PetType type, ClientLevel level) {
        String skin = current(type);
        if (skin.isEmpty()) return;
        try {
            DataComponentType<?> component = BuiltInRegistries.DATA_COMPONENT_TYPE
                    .getValue(Identifier.parse(type.variantComponent()));
            if (component == null) return;
            Codec codec = component.codec();
            if (codec == null) return;
            RegistryOps<com.google.gson.JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, level.registryAccess());
            Optional<?> value = codec.parse(ops, new JsonPrimitive("minecraft:" + skin)).result();
            if (value.isEmpty()) {
                // Plain names (no namespace) for simple enum looks like axolotl colours.
                value = codec.parse(ops, new JsonPrimitive(skin)).result();
            }
            if (value.isPresent()) {
                pet.setComponent((DataComponentType) component, value.get());
            }
        } catch (Exception e) {
            PocketPalClient.LOGGER.warn("Could not apply skin {} to {}", skin, type.displayName, e);
        }
    }

    /** "british_shorthair" -> "British Shorthair". */
    static String pretty(String id) {
        StringBuilder out = new StringBuilder();
        for (String w : id.split("_")) {
            if (w.isEmpty()) continue;
            if (!out.isEmpty()) out.append(' ');
            out.append(Character.toUpperCase(w.charAt(0))).append(w.substring(1));
        }
        String s = out.toString();
        return s.equals("Evil") ? "Killer Bunny" : s;
    }
}
