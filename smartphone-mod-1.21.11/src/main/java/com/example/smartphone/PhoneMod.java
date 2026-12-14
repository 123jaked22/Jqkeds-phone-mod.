package com.example.smartphone;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PhoneMod implements ModInitializer {
    public static final String MOD_ID = "smartphone";

    /**
     * Not obtainable: not in any creative tab, no recipe. It only exists so the phone's 3D model can be
     * drawn on other players through the normal item-model system (items/phone.json + models/item/phone.json).
     */
    public static Item PHONE_MODEL;

    /** Server-side: players whose phone is currently open. */
    private static final Set<UUID> OPEN = ConcurrentHashMap.newKeySet();

    @Override
    public void onInitialize() {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, "phone"));
        PHONE_MODEL = Registry.register(BuiltInRegistries.ITEM, key, new Item(new Item.Properties().setId(key).stacksTo(1)));

        PayloadTypeRegistry.playC2S().register(PhoneNet.StatePayload.TYPE, PhoneNet.StatePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(PhoneNet.BroadcastPayload.TYPE, PhoneNet.BroadcastPayload.CODEC);

        // Server trusts nothing but a boolean about the sender itself - the UUID comes from the connection, not the packet.
        ServerPlayNetworking.registerGlobalReceiver(PhoneNet.StatePayload.TYPE, (payload, context) -> {
            ServerPlayer p = context.player();
            if (payload.open()) OPEN.add(p.getUUID()); else OPEN.remove(p.getUUID());
            broadcast(context.server(), p.getUUID(), payload.open());
        });

        // Late joiners learn who already has a phone open.
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            for (UUID id : OPEN) sender.sendPacket(new PhoneNet.BroadcastPayload(id, true));
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            UUID id = handler.getPlayer().getUUID();
            if (OPEN.remove(id)) broadcast(server, id, false);
        });
    }

    private static void broadcast(MinecraftServer server, UUID who, boolean open) {
        var packet = new PhoneNet.BroadcastPayload(who, open);
        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            // players without the mod are simply skipped, so it is safe on mixed servers
            if (ServerPlayNetworking.canSend(sp, PhoneNet.BroadcastPayload.TYPE)) ServerPlayNetworking.send(sp, packet);
        }
    }
}
