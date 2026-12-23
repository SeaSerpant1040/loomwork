package io.github.seaserpant1040.loomwork.network;

import net.minecraft.world.entity.player.Player;

public interface PacketContext {
    /**
     * Returns the player who sent the packet (on server), or the local client player (on client).
     */
    Player getPlayer();

    /**
     * Ensures code runs safely on the main server or client game thread.
     */
    void enqueueWork(Runnable runnable);
}
