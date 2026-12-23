package com.grahambartley.heistcraft.vault.bag;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.shared.menus.api.ItemStore;
import java.util.Collection;
import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;

public final class LootWeights {

  public static final RegistryKey<Registry<LootWeight>> REGISTRY =
      RegistryKey.ofRegistry(Identifier.of(HeistCraft.MOD_ID, "loot_weight"));

  private LootWeights() {}

  static void register() {
    DynamicRegistries.registerSynced(REGISTRY, LootWeight.CODEC);
  }

  public static int each(final RegistryWrapper.WrapperLookup registries, final ItemStack stack) {
    return registries
        .getWrapperOrThrow(REGISTRY)
        .streamEntries()
        .map(RegistryEntry::value)
        .filter(listed -> stack.isIn(listed.items()))
        .mapToInt(LootWeight::weight)
        .max()
        .orElseGet(() -> BagLoad.unlistedWeight(stack.getMaxCount()));
  }

  public static int of(
      final RegistryWrapper.WrapperLookup registries, final Collection<ItemStack> stacks) {
    return stacks.stream().mapToInt(stack -> each(registries, stack) * stack.getCount()).sum();
  }

  public static int inBag(final RegistryWrapper.WrapperLookup registries, final ItemStack bag) {
    return of(registries, ItemStore.contents(bag));
  }
}
