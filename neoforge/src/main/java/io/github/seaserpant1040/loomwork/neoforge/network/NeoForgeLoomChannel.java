package io.github.seaserpant1040.loomwork.neoforge.network;

import io.github.seaserpant1040.loomwork.neoforge.LoomworkNeoForge;
import io.github.seaserpant1040.loomwork.network.LoomChannel;
import io.github.seaserpant1040.loomwork.network.PacketContext;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class NeoForgeLoomChannel implements LoomChannel {
    private final String modId;
    private final List<Consumer<PayloadRegistrar>> handlers = new ArrayList<>();
    private boolean registered = false;

    public NeoForgeLoomChannel(String modId) {
        this.modId = modId;
    }

    @Override
    public <T extends CustomPacketPayload> void registerServerbound(
            CustomPacketPayload.Type<T> type,
            StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
            BiConsumer<T, PacketContext> handler
    ) {
        handlers.add(registrar -> registrar.playToServer(type, codec, (payload, context) -> {
            PacketContext loomCtx = new PacketContext() {
                @Override
                public Player getPlayer() {
                    return context.player();
                }

                @Override
                public void enqueueWork(Runnable runnable) {
                    context.enqueueWork(runnable);
                }
            };
            handler.accept(payload, loomCtx);
        }));
    }

    @Override
    public <T extends CustomPacketPayload> void registerClientbound(
            CustomPacketPayload.Type<T> type,
            StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
            BiConsumer<T, PacketContext> handler
    ) {
        handlers.add(registrar -> registrar.playToClient(type, codec, (payload, context) -> {
            PacketContext loomCtx = new PacketContext() {
                @Override
                public Player getPlayer() {
                    return context.player();
                }

                @Override
                public void enqueueWork(Runnable runnable) {
                    context.enqueueWork(runnable);
                }
            };
            handler.accept(payload, loomCtx);
        }));
    }

    @Override
    public void register() {
        if (registered) return;
        registered = true;

        LoomworkNeoForge.getModEventBus(modId).addListener((RegisterPayloadHandlersEvent event) -> {
            PayloadRegistrar registrar = event.registrar("1");
            for (Consumer<PayloadRegistrar> consumer : handlers) {
                consumer.accept(registrar);
            }
        });
    }

    @Override
    public void sendToServer(CustomPacketPayload payload) {
        PacketDistributor.sendToServer(payload);
    }

    @Override
    public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        PacketDistributor.sendToPlayer(player, payload);
    }

    @Override
    public void sendToAllPlayers(MinecraftServer server, CustomPacketPayload payload) {
        PacketDistributor.sendToAllPlayers(payload);
    }

    @Override
    public void sendToTracking(Entity entity, CustomPacketPayload payload) {
        PacketDistributor.sendToPlayersTrackingEntity(entity, payload);
    }

    @Override
    public void sendToLevel(ServerLevel level, CustomPacketPayload payload) {
        PacketDistributor.sendToPlayersInDimension(level, payload);
    }

    public static class Factory implements LoomChannel.Factory {
        @Override
        public LoomChannel create(String modId) {
            return new NeoForgeLoomChannel(modId);
        }
    }
}
