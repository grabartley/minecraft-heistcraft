package com.grahambartley.moredoors.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.config.LockConfig;
import com.grahambartley.moredoors.lock.pick.LockpickItem;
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
    PICK
  }

  enum Fitted {
    NONE,
    UNLOCKED,
    LOCKED,
    NETHERITE_LOCKED
  }

  @ParameterizedTest(
      name = "{0} on {1}, lockable {2}, sneaking {3}, key {4}, locks {5}, picking {6}")
  @CsvSource({
    "NOTHING,NONE,true,false,false,true,true,PASS",
    "LOCK,NONE,true,false,false,true,true,FITTED",
    "LOCK,NONE,false,false,false,true,true,NOT_LOCKABLE",
    "LOCK,UNLOCKED,true,false,false,true,true,ALREADY_FITTED",
    "LOCK,LOCKED,true,true,true,true,true,UNLOCKED",
    "LOCK,NONE,true,false,false,false,true,DISABLED",
    "NOTHING,LOCKED,true,false,false,false,true,PASS",
    "NOTHING,UNLOCKED,true,false,false,true,true,PASS",
    "NOTHING,LOCKED,true,false,false,true,true,REFUSED",
    "NOTHING,LOCKED,true,false,true,true,true,REFUSED",
    "NOTHING,LOCKED,true,true,true,true,true,UNLOCKED",
    "NOTHING,UNLOCKED,true,true,true,true,true,LOCKED",
    "NOTHING,LOCKED,true,true,false,true,true,NO_KEY",
    "PICK,LOCKED,true,true,false,true,true,PICKING",
    "PICK,LOCKED,true,true,false,true,false,NO_KEY",
    "PICK,NETHERITE_LOCKED,true,true,false,true,true,PICK_UNPICKABLE",
    "PICK,LOCKED,true,false,false,true,true,PICKING",
    "PICK,LOCKED,true,false,true,true,true,PICKING",
    "PICK,LOCKED,true,false,false,true,false,REFUSED",
    "PICK,NETHERITE_LOCKED,true,false,false,true,true,REFUSED",
    "PICK,UNLOCKED,true,false,false,true,true,PASS"
  })
  @DisplayName("every use of a door resolves to the outcome both sides expect")
  void theUseTable(
      final Held held,
      final Fitted fitted,
      final boolean lockable,
      final boolean sneaking,
      final boolean hasKey,
      final boolean locksEnabled,
      final boolean pickingEnabled,
      final LockOutcome expected) {
    final LockConfig locks =
        LockConfig.DEFAULT.withLocksEnabled(locksEnabled).withLockpickingEnabled(pickingEnabled);

    assertEquals(
        expected,
        LockUseDecision.decide(
            stackOf(held),
            lockOf(fitted),
            lockable ? LockFitting.TAKES_A_LOCK : LockFitting.NOT_LOCKABLE,
            sneaking,
            hasKey,
            locks));
  }

  @ParameterizedTest(name = "{0} on {1}, sneaking {2}, locks {3}")
  @CsvSource({
    "LOCK,NONE,false,true,BUILT_IN",
    "LOCK,UNLOCKED,false,true,BUILT_IN",
    "LOCK,NONE,true,true,BUILT_IN",
    "LOCK,UNLOCKED,true,true,PASS",
    "LOCK,NONE,false,false,DISABLED",
    "NOTHING,LOCKED,false,true,REFUSED",
    "NOTHING,NONE,false,true,PASS"
  })
  @DisplayName("a door with a built-in lock refuses a padlock and otherwise behaves like a lock")
  void builtInLocksRefuseAPadlock(
      final Held held,
      final Fitted fitted,
      final boolean sneaking,
      final boolean locksEnabled,
      final LockOutcome expected) {
    assertEquals(
        expected,
        LockUseDecision.decide(
            stackOf(held),
            lockOf(fitted),
            LockFitting.BUILT_IN,
            sneaking,
            false,
            LockConfig.DEFAULT.withLocksEnabled(locksEnabled)));
  }

  private static ItemStack stackOf(final Held held) {
    if (held == Held.NOTHING) {
      return ItemStack.EMPTY;
    }
    final Item item = held == Held.LOCK ? mock(LockItem.class) : mock(LockpickItem.class);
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
