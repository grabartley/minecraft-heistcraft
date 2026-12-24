package com.grahambartley.heistcraft.vault.loot;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

public final class BoxShare {

  private final int rows;
  private final SimpleInventory shown;
  private final Deque<ItemStack> waiting = new ArrayDeque<>();

  private BoxShare(final int rows) {
    this.rows = rows;
    this.shown = new SimpleInventory(rows * BoxScreenSize.SLOTS_PER_ROW);
  }

  public static BoxShare of(final List<ItemStack> stacks) {
    final BoxShare share = new BoxShare(BoxScreenSize.rows(stacks.size()));
    share.waiting.addAll(stacks);
    share.refill();
    return share;
  }

  public int rows() {
    return rows;
  }

  public Inventory shown() {
    return shown;
  }

  public void refill() {
    for (int slot = 0; slot < shown.size() && !waiting.isEmpty(); slot++) {
      if (shown.getStack(slot).isEmpty()) {
        shown.setStack(slot, waiting.poll());
      }
    }
  }

  public void add(final ItemStack stack) {
    final ItemStack left = shown.addStack(stack);
    if (!left.isEmpty()) {
      waiting.add(left);
    }
  }

  public int total() {
    return stacks().stream().mapToInt(ItemStack::getCount).sum();
  }

  public BoxCount count() {
    final List<ItemStack> held = stacks();
    return new BoxCount(total(), StolenStamp.emeraldsIn(held), uniquesIn(held));
  }

  private static Map<Identifier, Integer> uniquesIn(final List<ItemStack> held) {
    return held.stream()
        .filter(stack -> stack.isIn(VaultItems.UNIQUES))
        .collect(
            Collectors.toMap(
                stack -> Registries.ITEM.getId(stack.getItem()),
                ItemStack::getCount,
                Integer::sum));
  }

  public boolean isEmpty() {
    return total() == 0;
  }

  public List<ItemStack> stacks() {
    final List<ItemStack> all = new ArrayList<>();
    for (int slot = 0; slot < shown.size(); slot++) {
      if (!shown.getStack(slot).isEmpty()) {
        all.add(shown.getStack(slot));
      }
    }
    all.addAll(waiting);
    return all;
  }
}
