package io.github.seaserpant1040.loomwork.event;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class LoomEvents {
    public static final EventBus<PlayerJoin> PLAYER_JOIN = new EventBus<>();
    public static final EventBus<PlayerLeave> PLAYER_LEAVE = new EventBus<>();
    public static final EventBus<ClientDisconnect> CLIENT_DISCONNECT = new EventBus<>();
    public static final EventBus<ServerTick> SERVER_TICK_END = new EventBus<>();
    public static final EventBus<PlayerTick> PLAYER_TICK_END = new EventBus<>();
    public static final EventBus<BlockBreak> BLOCK_BREAK = new EventBus<>();

    @FunctionalInterface
    public interface PlayerJoin {
        void onPlayerJoin(ServerPlayer player);
    }

    @FunctionalInterface
    public interface PlayerLeave {
        void onPlayerLeave(ServerPlayer player);
    }

    @FunctionalInterface
    public interface ClientDisconnect {
        void onClientDisconnect();
    }

    @FunctionalInterface
    public interface ServerTick {
        void onServerTick(MinecraftServer server);
    }

    @FunctionalInterface
    public interface PlayerTick {
        void onPlayerTick(Player player);
    }

    @FunctionalInterface
    public interface BlockBreak {
        /**
         * Return true to cancel breaking the block.
         */
        boolean onBlockBreak(Level level, Player player, BlockPos pos, BlockState state);
    }
}
