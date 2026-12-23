package io.github.seaserpant1040.loomwork.fabric.event;

import io.github.seaserpant1040.loomwork.event.LoomEvents;
import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.level.ServerPlayer;

public class FabricLoomEvents {

    public static void register() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                LoomEvents.PLAYER_JOIN.post(l -> l.onPlayerJoin(handler.getPlayer())));

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                LoomEvents.PLAYER_LEAVE.post(l -> l.onPlayerLeave(handler.getPlayer())));

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            LoomEvents.SERVER_TICK_END.post(l -> l.onServerTick(server));
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                LoomEvents.PLAYER_TICK_END.post(l -> l.onPlayerTick(player));
            }
        });

        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, blockEntity) ->
                !LoomEvents.BLOCK_BREAK.postCancellable(l -> l.onBlockBreak(world, player, pos, state)));

        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
            ClientEvents.register();
        }
    }

    private static class ClientEvents {
        private static void register() {
            ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
                    LoomEvents.CLIENT_DISCONNECT.post(LoomEvents.ClientDisconnect::onClientDisconnect));
        }
    }
}
