package com.pocketpal.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Pocket Pal — a pet that follows you, created only on your own client.
 * The server is never told about it, so it works anywhere and only you see it.
 */
public final class PocketPalClient implements ClientModInitializer {
    public static final String MOD_ID = "pocketpal";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(id("pocketpal"));
    private static KeyMapping nextPetKey;
    private static KeyMapping toggleKey;
    private static KeyMapping skinKey;

    private static String toastText = "";
    private static long toastUntil = 0L;

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitializeClient() {
        PalConfig.load();

        nextPetKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.pocketpal.next_pet", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Y, CATEGORY));
        toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.pocketpal.toggle", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_U, CATEGORY));
        skinKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.pocketpal.next_skin", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_I, CATEGORY));

        ClientTickEvents.END_CLIENT_TICK.register(PocketPalClient::onTick);
        HudElementRegistry.addLast(id("toast"), PocketPalClient::drawToast);
    }

    private static void onTick(Minecraft mc) {
        PalConfig cfg = PalConfig.get();

        while (nextPetKey.consumeClick()) {
            PetType next = PetType.fromName(cfg.pet).next();
            cfg.pet = next.name();
            PalConfig.save();
            PetController.respawn();
            String skinNow = PetSkins.current(next);
            toast("Your pal is now: " + next.displayName
                    + (skinNow.isEmpty() ? "" : " (" + PetSkins.pretty(skinNow) + ")"));
        }
        while (skinKey.consumeClick()) {
            PetType type = PetType.fromName(cfg.pet);
            String skin = PetSkins.cycle(type);
            if (skin.isEmpty()) {
                toast(type.displayName + " only has one look");
            } else {
                PetController.respawn();
                toast(type.displayName + " skin: " + skin);
            }
        }
        while (toggleKey.consumeClick()) {
            cfg.visible = !cfg.visible;
            PalConfig.save();
            PetController.respawn();
            toast(cfg.visible ? "Pocket Pal: here!" : "Pocket Pal: hiding");
        }

        PetController.tick(mc);
    }

    private static void toast(String text) {
        toastText = text;
        toastUntil = System.currentTimeMillis() + 2000L;
    }

    private static void drawToast(GuiGraphicsExtractor g, DeltaTracker delta) {
        if (System.currentTimeMillis() >= toastUntil) return;
        Minecraft mc = Minecraft.getInstance();
        Font font = mc.font;
        int w = font.width(toastText) + 10;
        int x = mc.getWindow().getGuiScaledWidth() / 2 - w / 2;
        int y = 54;
        g.fill(x, y, x + w, y + font.lineHeight + 6, 0xB0281A3A);
        g.outline(x, y, w, font.lineHeight + 6, 0xFFFF9AD5);
        g.text(font, toastText, x + 5, y + 4, 0xFFFFC6EA, true);
    }
}
