package io.github.seaserpant1040.loomwork.fabric;

import io.github.seaserpant1040.loomwork.Loomwork;
import io.github.seaserpant1040.loomwork.fabric.event.FabricLoomEvents;
import net.fabricmc.api.ModInitializer;

public class LoomworkFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        FabricLoomEvents.register();
        Loomwork.init();
    }
}
