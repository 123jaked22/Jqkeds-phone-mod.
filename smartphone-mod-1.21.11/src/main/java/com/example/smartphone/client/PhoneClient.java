package com.example.smartphone.client;

import com.example.smartphone.PhoneNet;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PhoneClient implements ClientModInitializer {
    /** Players (other than the server's view of "me") whose phone is open - fed by the server broadcast. */
    public static final Set<UUID> OPEN_PHONES = ConcurrentHashMap.newKeySet();

    public static KeyMapping OPEN_KEY;

    @Override
    public void onInitializeClient() {
        PhoneSettings.load();

        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("smartphone", "main"));
        OPEN_KEY = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.smartphone.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, category));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (OPEN_KEY.consumeClick()) {
                if (mc.player != null && mc.screen == null) mc.setScreen(new PhoneScreen());
            }
        });

        ClientPlayNetworking.registerGlobalReceiver(PhoneNet.BroadcastPayload.TYPE, (payload, context) -> {
            if (payload.open()) OPEN_PHONES.add(payload.player()); else OPEN_PHONES.remove(payload.player());
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> OPEN_PHONES.clear());

        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (!overlay) Inbox.onGameMessage(message.getString());
        });
    }

    /** Tell the server (if it has the mod) that our phone opened/closed. Harmless if it does not. */
    static void sendState(boolean open) {
        if (ClientPlayNetworking.canSend(PhoneNet.StatePayload.TYPE)) {
            ClientPlayNetworking.send(new PhoneNet.StatePayload(open));
        }
    }
}
