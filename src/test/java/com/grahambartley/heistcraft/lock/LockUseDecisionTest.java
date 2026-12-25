package com.grahambartley.heistcraft.lock;

import static com.grahambartley.heistcraft.config.ConfigFixtures.with;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.config.LockConfig;
import com.grahambartley.heistcraft.lock.pick.LockpickItem;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class LockUseDecisionTest {

  private static final UUID ID = UUID.fromString("11111111-2222-3333-4444-555555555555");

  enum Held {
    NOTHING,
    LOCK,
    PICK,
    KEY,
    KEYRING
  }

  enum Fitted {
    NONE,
    UNLOCKED,
    LOCKED,
    NETHERITE_LOCKED
  }

  @ParameterizedTest(name = "{0} on {1}, lockable {2}, key fits {3}, locks {4}, picking {5}")
  @CsvSource({
    "NOTHING,NONE,true,false,true,true,PASS",
    "LOCK,NONE,true,false,true,true,FITTED",
    "LOCK,NONE,false,false,true,true,NOT_LOCKABLE",
    "LOCK,UNLOCKED,true,false,true,true,ALREADY_FITTED",
    "LOCK,LOCKED,true,false,true,true,ALREADY_FITTED",
    "LOCK,NONE,true,false,false,true,DISABLED",
    "NOTHING,LOCKED,true,false,false,true,PASS",
    "NOTHING,UNLOCKED,true,false,true,true,PASS",
    "NOTHING,LOCKED,true,false,true,true,REFUSED",
    "KEY,LOCKED,true,true,true,true,UNLOCKED",
    "KEY,UNLOCKED,true,true,true,true,LOCKED",
    "KEY,LOCKED,true,false,true,true,NO_KEY",
    "KEY,UNLOCKED,true,false,true,true,PASS",
    "KEY,NONE,true,false,true,true,PASS",
    "KEYRING,LOCKED,true,true,true,true,UNLOCKED",
    "KEYRING,UNLOCKED,true,true,true,true,LOCKED",
    "KEYRING,LOCKED,true,false,true,true,NO_KEY",
    "KEY,LOCKED,true,true,false,true,PASS",
    "PICK,LOCKED,true,false,true,true,PICKING",
    "PICK,LOCKED,true,false,true,false,REFUSED",
    "PICK,NETHERITE_LOCKED,true,false,true,true,PICK_UNPICKABLE",
    "PICK,UNLOCKED,true,false,true,true,PASS"
  })
  @DisplayName("every use of a door resolves to the outcome both sides expect")
  void theUseTable(
      final Held held,
      final Fitted fitted,
      final boolean lockable,
      final boolean keyFits,
      final boolean locksEnabled,
      final boolean pickingEnabled,
      final LockOutcome expected) {
    final LockConfig locks =
        with(LockConfig.LOCKS_ENABLED, locksEnabled, LockConfig.LOCKPICKING_ENABLED, pickingEnabled)
            .locks();

    assertEquals(
        expected,
        LockUseDecision.decide(
            stackOf(held),
            lockOf(fitted),
            lockable ? LockFitting.TAKES_A_LOCK : LockFitting.NOT_LOCKABLE,
            KeyAccess.isKey(stackOf(held)),
            keyFits,
            locks));
  }

  @ParameterizedTest(name = "{0} on {1}, key fits {2}, locks {3}")
  @CsvSource({
    "LOCK,NONE,false,true,BUILT_IN",
    "LOCK,UNLOCKED,false,true,BUILT_IN",
    "LOCK,NONE,false,false,DISABLED",
    "NOTHING,LOCKED,false,true,REFUSED",
    "NOTHING,NONE,false,true,PASS",
    "KEY,LOCKED,true,true,UNLOCKED",
    "KEY,UNLOCKED,true,true,LOCKED"
  })
  @DisplayName("a door with a built-in lock refuses a padlock and otherwise behaves like a lock")
  void builtInLocksRefuseAPadlock(
      final Held held,
      final Fitted fitted,
      final boolean keyFits,
      final boolean locksEnabled,
      final LockOutcome expected) {
    assertEquals(
        expected,
        LockUseDecision.decide(
            stackOf(held),
            lockOf(fitted),
            LockFitting.BUILT_IN,
            KeyAccess.isKey(stackOf(held)),
            keyFits,
            with(LockConfig.LOCKS_ENABLED, locksEnabled).locks()));
  }

  private static ItemStack stackOf(final Held held) {
    if (held == Held.NOTHING) {
      return ItemStack.EMPTY;
    }
    final Item item =
        switch (held) {
          case LOCK -> mock(LockItem.class);
          case PICK -> mock(LockpickItem.class);
          case KEY -> mock(KeyItem.class);
          default -> mock(KeyringItem.class);
        };
    final ItemStack stack = mock(ItemStack.class);
    when(stack.getItem()).thenReturn(item);
    return stack;
  }

  private static Optional<DoorLock> lockOf(final Fitted fitted) {
    return switch (fitted) {
      case NONE -> Optional.empty();
      case UNLOCKED -> Optional.of(new DoorLock(ID, LockMetal.IRON, false));
      case LOCKED -> Optional.of(new DoorLock(ID, LockMetal.IRON, true));
      case NETHERITE_LOCKED -> Optional.of(new DoorLock(ID, LockMetal.NETHERITE, true));
    };
  }
}
