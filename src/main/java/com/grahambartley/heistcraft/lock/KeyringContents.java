package com.grahambartley.heistcraft.lock;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.item.ItemStack;

public record KeyringContents(List<ItemStack> keys) {

  public static final KeyringContents EMPTY = new KeyringContents(List.of());

  public KeyringContents {
    if (keys == null) {
      throw new IllegalArgumentException("A keyring holds a list of keys, even an empty one");
    }
    keys = List.copyOf(keys);
  }

  public static KeyringContents of(final ItemStack keyring) {
    if (keyring == null || keyring.isEmpty()) {
      return EMPTY;
    }
    final ContainerComponent held =
        keyring.getOrDefault(DataComponentTypes.CONTAINER, ContainerComponent.DEFAULT);
    return new KeyringContents(held.streamNonEmpty().filter(KeyringContents::isKey).toList());
  }

  public static boolean isKey(final ItemStack candidate) {
    return candidate != null && !candidate.isEmpty() && candidate.getItem() instanceof KeyItem;
  }

  public int size() {
    return keys.size();
  }

  public boolean isEmpty() {
    return keys.isEmpty();
  }

  public boolean isFull(final int capacity) {
    return keys.size() >= capacity;
  }

  public boolean accepts(final ItemStack candidate, final int capacity) {
    return isKey(candidate) && !isFull(capacity);
  }

  public KeyringContents with(final ItemStack key) {
    if (!isKey(key)) {
      return this;
    }
    final List<ItemStack> updated = new ArrayList<>(keys);
    updated.add(key.copyWithCount(1));
    return new KeyringContents(updated);
  }

  public Optional<ItemStack> last() {
    return keys.isEmpty() ? Optional.empty() : Optional.of(keys.get(keys.size() - 1));
  }

  public KeyringContents withoutLast() {
    return keys.isEmpty() ? this : new KeyringContents(keys.subList(0, keys.size() - 1));
  }

  public void applyTo(final ItemStack keyring) {
    keyring.set(DataComponentTypes.CONTAINER, ContainerComponent.fromStacks(keys));
  }
}
