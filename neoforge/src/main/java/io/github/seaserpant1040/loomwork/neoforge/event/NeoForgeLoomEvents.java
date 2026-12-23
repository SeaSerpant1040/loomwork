package io.github.seaserpant1040.loomwork.neoforge.event;

import io.github.seaserpant1040.loomwork.event.LoomEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

public class NeoForgeLoomEvents {

    public static void register() {
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer serverPlayer) {
                LoomEvents.PLAYER_JOIN.post(l -> l.onPlayerJoin(serverPlayer));
            }
        });

        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer serverPlayer) {
                LoomEvents.PLAYER_LEAVE.post(l -> l.onPlayerLeave(serverPlayer));
            }
        });

        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post event) ->
                LoomEvents.SERVER_TICK_END.post(l -> l.onServerTick(event.getServer())));

        NeoForge.EVENT_BUS.addListener((PlayerTickEvent.Post event) ->
                LoomEvents.PLAYER_TICK_END.post(l -> l.onPlayerTick(event.getEntity())));

        NeoForge.EVENT_BUS.addListener((BlockEvent.BreakEvent event) -> {
            if (event.getLevel() instanceof Level level) {
                boolean cancelled = LoomEvents.BLOCK_BREAK.postCancellable(l ->
                        l.onBlockBreak(level, event.getPlayer(), event.getPos(), event.getState()));
                if (cancelled) {
                    event.setCanceled(true);
                }
            }
        });

        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientEvents.register();
        }
    }

    private static class ClientEvents {
        private static void register() {
            NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) ->
                    LoomEvents.CLIENT_DISCONNECT.post(LoomEvents.ClientDisconnect::onClientDisconnect));
        }
    }
}
