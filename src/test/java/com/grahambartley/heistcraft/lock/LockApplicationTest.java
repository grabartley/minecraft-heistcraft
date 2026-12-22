package com.grahambartley.heistcraft.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.Optional;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class LockApplicationTest {

  private static final DoorLock FITTED = new DoorLock(LockStacks.FIRST, LockMetal.IRON, false);

  @BeforeAll
  static void register() {
    LockStacks.register();
  }

  @ParameterizedTest(name = "{0}, already fitted {1}: {2}")
  @CsvSource({
    "TAKES_A_LOCK, false, FITTED",
    "TAKES_A_LOCK, true, ALREADY_FITTED",
    "NOT_LOCKABLE, false, NOT_LOCKABLE",
    "WORKED_BY_A_LEVER, false, WORKED_BY_A_LEVER",
    "BUILT_IN, false, BUILT_IN"
  })
  @DisplayName("the door decides what happens to a lock in hand")
  void theDoorDecides(
      final LockFitting fitting, final boolean alreadyFitted, final LockOutcome expected) {
    assertEquals(
        expected,
        LockApplication.decide(
            LockStacks.lock(LockMetal.GOLD),
            alreadyFitted ? Optional.of(FITTED) : Optional.empty(),
            fitting));
  }

  @Test
  @DisplayName("an empty hand or another item is no attempt to fit a lock")
  void onlyALockIsAnAttempt() {
    assertEquals(
        LockOutcome.PASS, LockApplication.decide(null, Optional.empty(), LockFitting.TAKES_A_LOCK));
    assertEquals(
        LockOutcome.PASS,
        LockApplication.decide(ItemStack.EMPTY, Optional.empty(), LockFitting.TAKES_A_LOCK));
    assertEquals(
        LockOutcome.PASS,
        LockApplication.decide(
            new ItemStack(Items.DIAMOND), Optional.empty(), LockFitting.TAKES_A_LOCK));
  }
}
