package io.github.seaserpant1040.loomwork.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import java.util.ServiceLoader;
import java.util.function.BiConsumer;

public interface LoomChannel {

    static LoomChannel create(String modId) {
        return Factory.INSTANCE.create(modId);
    }

    /**
     * Register a packet sent from Client -> Server.
     */
    <T extends CustomPacketPayload> void registerServerbound(
            CustomPacketPayload.Type<T> type,
            StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
            BiConsumer<T, PacketContext> handler
    );

    /**
     * Register a packet sent from Server -> Client.
     */
    <T extends CustomPacketPayload> void registerClientbound(
            CustomPacketPayload.Type<T> type,
            StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
            BiConsumer<T, PacketContext> handler
    );

    /**
     * Call during mod initialization after registering all packets!
     */
    void register();

    // --- Sending Methods ---
    void sendToServer(CustomPacketPayload payload);
    void sendToPlayer(ServerPlayer player, CustomPacketPayload payload);
    void sendToAllPlayers(MinecraftServer server, CustomPacketPayload payload);
    void sendToTracking(Entity entity, CustomPacketPayload payload);
    void sendToLevel(ServerLevel level, CustomPacketPayload payload);

    interface Factory {
        Factory INSTANCE = ServiceLoader.load(Factory.class)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No LoomChannel.Factory found!"));

        LoomChannel create(String modId);
    }
}
