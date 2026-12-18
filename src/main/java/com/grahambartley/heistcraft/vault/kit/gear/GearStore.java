package com.grahambartley.heistcraft.vault.kit.gear;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.BundleContentsComponent;
import net.minecraft.item.ItemStack;

public record GearStore(Predicate<ItemStack> holds, int mostStacks, int mostItems) {

  public List<ItemStack> contents(final ItemStack store) {
    final List<ItemStack> stacks = new ArrayList<>();
    store
        .getOrDefault(DataComponentTypes.BUNDLE_CONTENTS, BundleContentsComponent.DEFAULT)
        .iterateCopy()
        .forEach(stacks::add);
    return stacks;
  }

  public int items(final ItemStack store) {
    return contents(store).stream().mapToInt(ItemStack::getCount).sum();
  }

  public boolean isFull(final ItemStack store) {
    final List<ItemStack> stacks = contents(store);
    return items(store) >= mostItems
        || stacks.size() >= mostStacks
            && stacks.stream().allMatch(stack -> stack.getCount() >= stack.getMaxCount());
  }

  public int room(final ItemStack store, final ItemStack incoming) {
    final List<ItemStack> stacks = contents(store);
    final int itemRoom = mostItems - stacks.stream().mapToInt(ItemStack::getCount).sum();
    if (incoming.isEmpty() || !holds.test(incoming) || !incoming.getItem().canBeNested()) {
      return 0;
    }
    final int stackRoom =
        topUpRoom(stacks, incoming) + (stacks.size() < mostStacks ? incoming.getMaxCount() : 0);
    return Math.max(0, Math.min(Math.min(itemRoom, stackRoom), incoming.getCount()));
  }

  public int put(final ItemStack store, final ItemStack incoming) {
    final int moved = room(store, incoming);
    if (moved <= 0) {
      return 0;
    }
    final List<ItemStack> stacks = contents(store);
    int left = moved;
    for (final ItemStack stack : stacks) {
      if (left > 0 && ItemStack.areItemsAndComponentsEqual(stack, incoming)) {
        final int added = Math.min(left, stack.getMaxCount() - stack.getCount());
        stack.increment(added);
        left -= added;
      }
    }
    if (left > 0) {
      stacks.add(0, incoming.copyWithCount(left));
    }
    store.set(DataComponentTypes.BUNDLE_CONTENTS, new BundleContentsComponent(stacks));
    incoming.decrement(moved);
    return moved;
  }

  public Optional<ItemStack> takeFirst(final ItemStack store) {
    final List<ItemStack> stacks = contents(store);
    if (stacks.isEmpty()) {
      return Optional.empty();
    }
    final ItemStack taken = stacks.remove(0);
    store.set(DataComponentTypes.BUNDLE_CONTENTS, new BundleContentsComponent(stacks));
    return Optional.of(taken);
  }

  private static int topUpRoom(final List<ItemStack> stacks, final ItemStack incoming) {
    return stacks.stream()
        .filter(stack -> ItemStack.areItemsAndComponentsEqual(stack, incoming))
        .mapToInt(stack -> stack.getMaxCount() - stack.getCount())
        .sum();
  }
}
