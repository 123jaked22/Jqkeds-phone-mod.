package com.example.smartphone;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.UUID;

public final class PhoneNet {
    private PhoneNet() {}

    /** Client -> server: "my phone is now open/closed". */
    public record StatePayload(boolean open) implements CustomPacketPayload {
        public static final Type<StatePayload> TYPE =
                new Type<>(Identifier.fromNamespaceAndPath(PhoneMod.MOD_ID, "phone_state"));
        public static final StreamCodec<RegistryFriendlyByteBuf, StatePayload> CODEC =
                StreamCodec.composite(ByteBufCodecs.BOOL, StatePayload::open, StatePayload::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    /** Server -> clients that have the mod: "player X's phone is now open/closed". */
    public record BroadcastPayload(UUID player, boolean open) implements CustomPacketPayload {
        public static final Type<BroadcastPayload> TYPE =
                new Type<>(Identifier.fromNamespaceAndPath(PhoneMod.MOD_ID, "phone_broadcast"));
        public static final StreamCodec<RegistryFriendlyByteBuf, BroadcastPayload> CODEC =
                StreamCodec.composite(UUIDUtil.STREAM_CODEC, BroadcastPayload::player,
                        ByteBufCodecs.BOOL, BroadcastPayload::open, BroadcastPayload::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }
}
