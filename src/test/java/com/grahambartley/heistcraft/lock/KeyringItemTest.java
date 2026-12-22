package com.grahambartley.heistcraft.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import com.grahambartley.heistcraft.EnglishText;
import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.config.LockConfig;
import java.util.Arrays;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.inventory.StackReference;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.Slot;
import net.minecraft.util.ClickType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class KeyringItemTest {

  @BeforeAll
  static void register() {
    LockStacks.register();
  }

  private static ItemStack fullRing() {
    final ItemStack[] keys = new ItemStack[LockConfig.DEFAULT.keyringCapacity()];
    Arrays.fill(keys, LockStacks.key(LockMetal.IRON, LockStacks.FIRST));
    return LockStacks.keyring(keys);
  }

  private static Slot slotHolding(final ItemStack stack) {
    return new Slot(new SimpleInventory(stack), 0, 0, 0);
  }

  private static boolean clickRingWith(final ItemStack ring, final ItemStack cursor) {
    return ring.getItem()
        .onClicked(
            ring,
            cursor,
            slotHolding(ring),
            ClickType.RIGHT,
            mock(PlayerEntity.class),
            StackReference.EMPTY);
  }

  @Test
  @DisplayName("every tooltip line a keyring shows has English text to show")
  void everyTooltipLineHasEnglishText() {
    assertTrue(
        EnglishText.hasTextFor(KeyringItem.EMPTY_KEY),
        "No shipped text for " + KeyringItem.EMPTY_KEY);
    assertTrue(
        EnglishText.hasTextFor(KeyringItem.COUNT_KEY),
        "No shipped text for " + KeyringItem.COUNT_KEY);
  }

  @Test
  @DisplayName("a full ring leaves a clicked key in its slot")
  void aFullRingLeavesTheClickedKey() {
    final ItemStack ring = fullRing();
    final Slot slot = slotHolding(LockStacks.key(LockMetal.GOLD, LockStacks.SECOND));

    assertFalse(
        ring.getItem().onStackClicked(ring, slot, ClickType.RIGHT, mock(PlayerEntity.class)));
    assertFalse(slot.getStack().isEmpty());
  }

  @Test
  @DisplayName("a full ring leaves the keys on the cursor")
  void aFullRingLeavesTheCursor() {
    final ItemStack cursor = LockStacks.key(LockMetal.GOLD, LockStacks.SECOND).copyWithCount(3);

    assertFalse(clickRingWith(fullRing(), cursor));
    assertEquals(3, cursor.getCount());
  }

  @Test
  @DisplayName("a ring leaves anything but a key on the cursor")
  void aRingTakesOnlyKeysFromTheCursor() {
    final ItemStack cursor = new ItemStack(Items.STICK);

    assertFalse(clickRingWith(new ItemStack(LockItems.keyring()), cursor));
    assertEquals(1, cursor.getCount());
  }
}
