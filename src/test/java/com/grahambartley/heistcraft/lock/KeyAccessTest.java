package com.grahambartley.heistcraft.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.lock.pick.LockpickItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.junit.jupiter.api.DisplayName;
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

  @ParameterizedTest
  @CsvSource({"NOTHING,false", "KEY,true", "KEYRING,true", "LOCK,false", "PICK,false"})
  @DisplayName("a loose key or a keyring in hand counts as holding a key")
  void knowsAKeyInHand(final Held held, final boolean isKey) {
    assertEquals(isKey, KeyAccess.isKey(stackOf(held)));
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
}
