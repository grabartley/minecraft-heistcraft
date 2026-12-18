package com.grahambartley.heistcraft.vault.kit.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.Optional;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class GearStoreTest {

  private static final GearStore ARROWS =
      new GearStore(stack -> stack.isOf(Items.ARROW) || stack.isOf(Items.SPECTRAL_ARROW), 2, 100);

  private static ItemStack store() {
    return new ItemStack(Items.BUNDLE);
  }

  @Test
  @DisplayName("it refuses anything it is not made to hold, and moves nothing")
  void refusesOthers() {
    final ItemStack store = store();
    final ItemStack dirt = new ItemStack(Items.DIRT, 10);
    assertEquals(0, ARROWS.put(store, dirt));
    assertEquals(10, dirt.getCount());
    assertTrue(ARROWS.contents(store).isEmpty());
  }

  @Test
  @DisplayName("putting items in moves them out of the hand and keeps every item")
  void conservesItems() {
    final ItemStack store = store();
    final ItemStack hand = new ItemStack(Items.ARROW, 40);
    assertEquals(40, ARROWS.put(store, hand));
    assertTrue(hand.isEmpty());
    assertEquals(40, ARROWS.items(store));
  }

  @Test
  @DisplayName("a matching stack is topped up before a new stack is started")
  void topsUp() {
    final ItemStack store = store();
    ARROWS.put(store, new ItemStack(Items.ARROW, 40));
    ARROWS.put(store, new ItemStack(Items.ARROW, 30));
    assertEquals(2, ARROWS.contents(store).size());
    assertEquals(64, ARROWS.contents(store).get(1).getCount());
    assertEquals(70, ARROWS.items(store));
  }

  @Test
  @DisplayName("once every stack slot is used it only takes what tops up a stack")
  void stackLimit() {
    final ItemStack store = store();
    ARROWS.put(store, new ItemStack(Items.ARROW, 10));
    ARROWS.put(store, new ItemStack(Items.SPECTRAL_ARROW, 10));
    final ItemStack more = new ItemStack(Items.SPECTRAL_ARROW, 64);
    assertEquals(54, ARROWS.put(store, more));
    assertEquals(10, more.getCount());
    assertEquals(74, ARROWS.items(store));
  }

  @Test
  @DisplayName("it never holds more items than its limit, and says when it is full")
  void itemLimit() {
    final GearStore two = new GearStore(stack -> stack.isOf(Items.ARROW), 2, 2);
    final ItemStack store = store();
    final ItemStack hand = new ItemStack(Items.ARROW, 5);
    assertEquals(2, two.put(store, hand));
    assertEquals(3, hand.getCount());
    assertTrue(two.isFull(store));
    assertFalse(ARROWS.isFull(store()));
  }

  @Test
  @DisplayName("taking out gives back the newest stack whole and leaves the rest")
  void takesNewestFirst() {
    final ItemStack store = store();
    ARROWS.put(store, new ItemStack(Items.ARROW, 10));
    ARROWS.put(store, new ItemStack(Items.SPECTRAL_ARROW, 5));
    final ItemStack taken = ARROWS.takeFirst(store).orElseThrow();
    assertTrue(taken.isOf(Items.SPECTRAL_ARROW));
    assertEquals(5, taken.getCount());
    assertEquals(10, ARROWS.items(store));
    ARROWS.takeFirst(store);
    assertEquals(Optional.empty(), ARROWS.takeFirst(store));
  }
}
