package com.grahambartley.moredoors.menu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.lock.LockMetal;
import com.grahambartley.moredoors.lock.PinFeel;
import net.minecraft.item.ItemStack;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class LockpickingScreenHandlerTest {

  private static final LockpickingScreenData DATA = new LockpickingScreenData(LockMetal.IRON, 5);

  private static LockpickingScreenHandler handler() {
    return new LockpickingScreenHandler(3, null, DATA);
  }

  @Test
  @DisplayName("a fresh screen has nothing set and nothing to say about the last pin")
  void startsWithNothingSet() {
    final LockpickingScreenHandler handler = handler();

    assertEquals(0, handler.pinsSet());
    assertEquals(PinFeel.COLD, handler.feel());
    assertEquals(0.0f, handler.settle());
    assertSame(DATA, handler.data());
  }

  @Test
  @DisplayName("progress from the server is what the screen draws")
  void takesItsProgressFromTheServer() {
    final LockpickingScreenHandler handler = handler();
    handler.reportFeel(PinFeel.BINDING, 0.5f, 2);

    assertEquals(2, handler.pinsSet());
    assertEquals(PinFeel.BINDING, handler.feel());
    assertEquals(0.5f, handler.settle());
  }

  @Test
  @DisplayName("progress beyond the pins the lock has is pulled back to the lock's own count")
  void clampsProgressToTheLock() {
    final LockpickingScreenHandler handler = handler();
    handler.reportFeel(PinFeel.BINDING, 4.0f, 99);

    assertEquals(DATA.pins(), handler.pinsSet());
    assertEquals(1.0f, handler.settle());
    handler.reportFeel(null, -1.0f, -4);
    assertEquals(0, handler.pinsSet());
    assertEquals(0.0f, handler.settle());
    assertEquals(PinFeel.COLD, handler.feel());
  }

  @Test
  @DisplayName("the screen holds no items, so nothing can be shifted out of it")
  void holdsNoItems() {
    assertTrue(handler().quickMove(null, 0).isEmpty());
    assertSame(ItemStack.EMPTY, handler().quickMove(null, 0));
  }
}
