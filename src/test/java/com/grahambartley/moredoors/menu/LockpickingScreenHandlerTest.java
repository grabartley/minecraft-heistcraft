package com.grahambartley.moredoors.menu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.lock.LockMetal;
import com.grahambartley.moredoors.lock.PinOutcome;
import net.minecraft.item.ItemStack;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class LockpickingScreenHandlerTest {

  private static final LockpickingScreenData DATA = new LockpickingScreenData(LockMetal.IRON, 5, 8);

  private static LockpickingScreenHandler handler() {
    return new LockpickingScreenHandler(3, null, DATA);
  }

  @Test
  @DisplayName("a fresh screen has nothing set and nothing to say about the last pin")
  void startsWithNothingSet() {
    final LockpickingScreenHandler handler = handler();

    assertEquals(0, handler.pinsSet());
    assertTrue(handler.lastOutcome().isEmpty());
    assertSame(DATA, handler.data());
  }

  @Test
  @DisplayName("progress from the server is what the screen draws")
  void takesItsProgressFromTheServer() {
    final LockpickingScreenHandler handler = handler();
    handler.reportProgress(2, PinOutcome.SET);

    assertEquals(2, handler.pinsSet());
    assertEquals(PinOutcome.SET, handler.lastOutcome().orElseThrow());
  }

  @Test
  @DisplayName("progress beyond the pins the lock has is pulled back to the lock's own count")
  void clampsProgressToTheLock() {
    final LockpickingScreenHandler handler = handler();
    handler.reportProgress(99, PinOutcome.SOLVED);

    assertEquals(DATA.pins(), handler.pinsSet());
    handler.reportProgress(-4, PinOutcome.BINDING);
    assertEquals(0, handler.pinsSet());
  }

  @Test
  @DisplayName("the screen holds no items, so nothing can be shifted out of it")
  void holdsNoItems() {
    assertTrue(handler().quickMove(null, 0).isEmpty());
    assertSame(ItemStack.EMPTY, handler().quickMove(null, 0));
  }
}
