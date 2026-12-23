package io.github.seaserpant1040.loomwork;

import io.github.seaserpant1040.loomwork.config.LoomConfig;
import io.github.seaserpant1040.loomwork.event.LoomEvents;
import io.github.seaserpant1040.loomwork.platform.PlatformHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Loomwork {
    public static final String MOD_ID = "loomwork";
    public static final Logger LOGGER = LoggerFactory.getLogger("Loomwork");

    public static void init() {
        LoomConfig.initNetworking();

        LoomEvents.PLAYER_JOIN.register(LoomConfig::syncAllToPlayer);
        LoomEvents.CLIENT_DISCONNECT.register(LoomConfig::restoreAllLocal);

        LOGGER.info("Loomwork initialized on {}!", PlatformHelper.INSTANCE.getPlatformName());
    }
}
