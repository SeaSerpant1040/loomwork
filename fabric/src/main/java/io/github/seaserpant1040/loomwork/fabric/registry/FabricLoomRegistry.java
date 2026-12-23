package io.github.seaserpant1040.loomwork.fabric.registry;

import io.github.seaserpant1040.loomwork.registry.LoomRegistry;
import io.github.seaserpant1040.loomwork.registry.RegistryEntry;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

public class FabricLoomRegistry<T> implements LoomRegistry<T> {
    private final Registry<T> registry;
    private final String modId;
    private final List<RegistryEntry<T>> entries = new ArrayList<>();
    private final List<Runnable> pendingRegistrations = new ArrayList<>();
    private boolean registered = false;

    public FabricLoomRegistry(Registry<T> registry, String modId) {
        this.registry = registry;
        this.modId = modId;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <I extends T> RegistryEntry<I> register(String name, Supplier<I> supplier) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(modId, name);
        FabricEntry<I> entry = new FabricEntry<>(id);
        entries.add((RegistryEntry<T>) entry);

        pendingRegistrations.add(() -> {
            I value = Registry.register(registry, id, supplier.get());
            entry.setValue(value);
        });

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
        pendingRegistrations.forEach(Runnable::run);
        pendingRegistrations.clear();
    }

    public static class Factory implements LoomRegistry.Factory {
        @Override
        public <T> LoomRegistry<T> create(Registry<T> registry, String modId) {
            return new FabricLoomRegistry<>(registry, modId);
        }
    }

    private static class FabricEntry<T> implements RegistryEntry<T> {
        private final ResourceLocation id;
        private T value;

        private FabricEntry(ResourceLocation id) {
            this.id = id;
        }

        private void setValue(T value) {
            this.value = value;
        }

        @Override
        public ResourceLocation getId() {
            return id;
        }

        @Override
        public T get() {
            if (value == null) {
                throw new IllegalStateException("Registry entry " + id + " accessed before register() was called!");
            }
            return value;
        }
    }
}
