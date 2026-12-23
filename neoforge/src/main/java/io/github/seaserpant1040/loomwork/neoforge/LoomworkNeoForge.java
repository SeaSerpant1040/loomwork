package io.github.seaserpant1040.loomwork.neoforge;

import io.github.seaserpant1040.loomwork.Loomwork;
import io.github.seaserpant1040.loomwork.neoforge.event.NeoForgeLoomEvents;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.javafmlmod.FMLModContainer;

@Mod(Loomwork.MOD_ID)
public class LoomworkNeoForge {
    public static IEventBus MOD_EVENT_BUS;

    public LoomworkNeoForge(IEventBus modEventBus) {
        MOD_EVENT_BUS = modEventBus;
        NeoForgeLoomEvents.register();
        Loomwork.init();
    }

    public static IEventBus getModEventBus(String modId) {
        return ModList.get().getModContainerById(modId)
                .filter(container -> container instanceof FMLModContainer)
                .map(container -> ((FMLModContainer) container).getEventBus())
                .orElse(MOD_EVENT_BUS);
    }
}
