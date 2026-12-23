package io.github.seaserpant1040.loomwork.neoforge.registry;

import io.github.seaserpant1040.loomwork.neoforge.LoomworkNeoForge;
import io.github.seaserpant1040.loomwork.registry.LoomRegistry;
import io.github.seaserpant1040.loomwork.registry.RegistryEntry;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

public class NeoForgeLoomRegistry<T> implements LoomRegistry<T> {
    private final DeferredRegister<T> deferredRegister;
    private final String modId;
    private final List<RegistryEntry<T>> entries = new ArrayList<>();
    private boolean registered = false;

    public NeoForgeLoomRegistry(Registry<T> registry, String modId) {
        this.deferredRegister = DeferredRegister.create(registry.key(), modId);
        this.modId = modId;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <I extends T> RegistryEntry<I> register(String name, Supplier<I> supplier) {
        DeferredHolder<T, I> holder = deferredRegister.register(name, supplier);
        RegistryEntry<I> entry = new RegistryEntry<>() {
            @Override
            public ResourceLocation getId() {
                return holder.getId();
            }

            @Override
            public I get() {
                return holder.get();
            }
        };
        entries.add((RegistryEntry<T>) entry);
        return entry;
    }

    @Override
    public Collection<RegistryEntry<T>> getEntries() {
        return Collections.unmodifiableList(entries);
    }

    @Override
    public void register() {
        if (registered) return;
        registered = true;
        deferredRegister.register(LoomworkNeoForge.getModEventBus(modId));
    }

    public static class Factory implements LoomRegistry.Factory {
        @Override
        public <T> LoomRegistry<T> create(Registry<T> registry, String modId) {
            return new NeoForgeLoomRegistry<>(registry, modId);
        }
    }
}
