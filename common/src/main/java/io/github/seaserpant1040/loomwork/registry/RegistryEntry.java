package io.github.seaserpant1040.loomwork.registry;

import net.minecraft.resources.ResourceLocation;
import java.util.function.Supplier;

public interface RegistryEntry<T> extends Supplier<T> {
    ResourceLocation getId();

    @Override
    T get();
}
