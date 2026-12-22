package com.grahambartley.heistcraft.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.lock.pick.LockpickItem;
import java.util.List;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class KeyAccessTest {

  enum Held {
    NOTHING,
    KEY,
    KEYRING,
    LOCK,
    PICK
  }

  @BeforeAll
  static void register() {
    LockStacks.register();
  }

  private static ItemStack stackOf(final Held held) {
    final Item item =
        switch (held) {
          case NOTHING -> null;
          case KEY -> mock(KeyItem.class);
          case KEYRING -> mock(KeyringItem.class);
          case LOCK -> mock(LockItem.class);
          case PICK -> mock(LockpickItem.class);
        };
    if (item == null) {
      return ItemStack.EMPTY;
    }
    final ItemStack stack = mock(ItemStack.class);
    when(stack.getItem()).thenReturn(item);
    return stack;
  }

  private static ItemStack goldKey() {
    return LockStacks.key(LockMetal.GOLD, LockStacks.FIRST);
  }

  private static ItemStack holding(final ItemStack container, final ItemStack held) {
    container.set(DataComponentTypes.CONTAINER, ContainerComponent.fromStacks(List.of(held)));
    return container;
  }

  @ParameterizedTest
  @CsvSource({"NOTHING,false", "KEY,true", "KEYRING,true", "LOCK,false", "PICK,false"})
  @DisplayName("a loose key or a keyring in hand counts as holding a key")
  void knowsAKeyInHand(final Held held, final boolean isKey) {
    assertEquals(isKey, KeyAccess.isKey(stackOf(held)));
  }

  @Test
  @DisplayName("a key counts anywhere in the inventory and in the off hand")
  void aCarriedKeyGrantsAccess() {
    final PlayerEntity player = mock(PlayerEntity.class);
    final PlayerInventory inventory = new PlayerInventory(player);
    when(player.getInventory()).thenReturn(inventory);
    assertFalse(KeyAccess.hasAccess(player, LockStacks.FIRST));

    inventory.main.set(30, goldKey());
    assertTrue(KeyAccess.hasAccess(player, LockStacks.FIRST));

    inventory.main.set(30, ItemStack.EMPTY);
    inventory.offHand.set(0, goldKey());
    assertTrue(KeyAccess.hasAccess(player, LockStacks.FIRST));
  }

  @Test
  @DisplayName("a key on a ring counts like a loose one")
  void aRingedKeyGrantsAccess() {
    final ItemStack other = LockStacks.key(LockMetal.IRON, LockStacks.SECOND);

    assertTrue(
        KeyAccess.hasAccess(List.of(LockStacks.keyring(other, goldKey())), LockStacks.FIRST));
  }

  @Test
  @DisplayName("a key for another lock, the lock itself, or no key at all opens nothing")
  void onlyTheMatchingKeyGrantsAccess() {
    final ItemStack other = LockStacks.key(LockMetal.GOLD, LockStacks.SECOND);
    final ItemStack lock = LockStacks.lock(LockMetal.GOLD, LockStacks.FIRST);

    assertFalse(KeyAccess.hasAccess(List.of(), LockStacks.FIRST));
    assertFalse(KeyAccess.hasAccess(List.of(LockStacks.keyring()), LockStacks.FIRST));
    assertFalse(KeyAccess.hasAccess(List.of(other), LockStacks.FIRST));
    assertFalse(KeyAccess.hasAccess(List.of(LockStacks.keyring(other)), LockStacks.FIRST));
    assertFalse(KeyAccess.hasAccess(List.of(lock), LockStacks.FIRST));
    assertFalse(KeyAccess.hasAccess(List.of(goldKey()), null));
  }

  @Test
  @DisplayName("a key inside a shulker box or a ring within a ring does not count")
  void nestedKeysDoNotCount() {
    final ItemStack shulker = holding(new ItemStack(Items.SHULKER_BOX), goldKey());
    final ItemStack outer =
        holding(new ItemStack(LockItems.keyring()), LockStacks.keyring(goldKey()));

    assertFalse(KeyAccess.hasAccess(List.of(shulker), LockStacks.FIRST));
    assertFalse(KeyAccess.hasAccess(List.of(outer), LockStacks.FIRST));
  }
}
