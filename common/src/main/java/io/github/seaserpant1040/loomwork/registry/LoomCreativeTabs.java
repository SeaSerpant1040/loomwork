package io.github.seaserpant1040.loomwork.registry;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class LoomCreativeTabs {

    public static CreativeModeTab.Builder builder(String modId, String tabId, Supplier<ItemStack> icon, Consumer<CreativeModeTab.Output> items) {
        return CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
                .title(Component.translatable("itemGroup." + modId + "." + tabId))
                .icon(icon)
                .displayItems((params, output) -> items.accept(output));
    }

    public static Supplier<ItemStack> icon(Supplier<? extends ItemLike> item) {
        return () -> new ItemStack(item.get());
    }
}
