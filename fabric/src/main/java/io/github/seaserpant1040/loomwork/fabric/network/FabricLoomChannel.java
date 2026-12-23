package io.github.seaserpant1040.loomwork.fabric.network;

import io.github.seaserpant1040.loomwork.network.LoomChannel;
import io.github.seaserpant1040.loomwork.network.PacketContext;
import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

public class FabricLoomChannel implements LoomChannel {
    private final List<Runnable> registrations = new ArrayList<>();
    private boolean registered = false;

    @Override
    public <T extends CustomPacketPayload> void registerServerbound(
            CustomPacketPayload.Type<T> type,
            StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
            BiConsumer<T, PacketContext> handler
    ) {
        registrations.add(() -> {
            PayloadTypeRegistry.playC2S().register(type, codec);
            ServerPlayNetworking.registerGlobalReceiver(type, (payload, context) -> {
                PacketContext loomCtx = new PacketContext() {
                    @Override
                    public Player getPlayer() {
                        return context.player();
                    }

                    @Override
                    public void enqueueWork(Runnable runnable) {
                        context.server().execute(runnable);
                    }
                };
                handler.accept(payload, loomCtx);
            });
        });
    }

    @Override
    public <T extends CustomPacketPayload> void registerClientbound(
            CustomPacketPayload.Type<T> type,
            StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
            BiConsumer<T, PacketContext> handler
    ) {
        registrations.add(() -> {
            PayloadTypeRegistry.playS2C().register(type, codec);
            if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
                ClientHandler.register(type, handler);
            }
        });
    }

    @Override
    public void register() {
        if (registered) return;
        registered = true;
        registrations.forEach(Runnable::run);
        registrations.clear();
    }

    @Override
    public void sendToServer(CustomPacketPayload payload) {
        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
            ClientHandler.send(payload);
        }
    }

    @Override
    public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        ServerPlayNetworking.send(player, payload);
    }

    @Override
    public void sendToAllPlayers(MinecraftServer server, CustomPacketPayload payload) {
        for (ServerPlayer player : PlayerLookup.all(server)) {
            ServerPlayNetworking.send(player, payload);
        }
    }

    @Override
    public void sendToTracking(Entity entity, CustomPacketPayload payload) {
        for (ServerPlayer player : PlayerLookup.tracking(entity)) {
            ServerPlayNetworking.send(player, payload);
        }
    }

    @Override
    public void sendToLevel(ServerLevel level, CustomPacketPayload payload) {
        for (ServerPlayer player : PlayerLookup.world(level)) {
            ServerPlayNetworking.send(player, payload);
        }
    }

    private static class ClientHandler {
        private static <T extends CustomPacketPayload> void register(
                CustomPacketPayload.Type<T> type,
                BiConsumer<T, PacketContext> handler
        ) {
            ClientPlayNetworking.registerGlobalReceiver(type, (payload, context) -> {
                PacketContext loomCtx = new PacketContext() {
                    @Override
                    public Player getPlayer() {
                        return context.player();
                    }

                    @Override
                    public void enqueueWork(Runnable runnable) {
                        context.client().execute(runnable);
                    }
                };
                handler.accept(payload, loomCtx);
            });
        }

        private static void send(CustomPacketPayload payload) {
            ClientPlayNetworking.send(payload);
        }
    }

    public static class Factory implements LoomChannel.Factory {
        @Override
        public LoomChannel create(String modId) {
            return new FabricLoomChannel();
        }
    }
}
