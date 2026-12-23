package io.github.seaserpant1040.loomwork.registry;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;

import java.util.Collection;
import java.util.ServiceLoader;
import java.util.function.Supplier;

public interface LoomRegistry<T> {

    static <T> LoomRegistry<T> create(Registry<T> registry, String modId) {
        return Factory.INSTANCE.create(registry, modId);
    }

    <I extends T> RegistryEntry<I> register(String name, Supplier<I> supplier);

    Collection<RegistryEntry<T>> getEntries();

    void register();

    interface Factory {
        Factory INSTANCE = ServiceLoader.load(Factory.class)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No LoomRegistry.Factory found!"));

        <T> LoomRegistry<T> create(Registry<T> registry, String modId);
    }
}
