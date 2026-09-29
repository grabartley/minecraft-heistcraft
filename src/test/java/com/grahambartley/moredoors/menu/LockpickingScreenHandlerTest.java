package com.grahambartley.moredoors.menu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.lock.LockMetal;
import com.grahambartley.moredoors.lock.PinFeel;
import com.grahambartley.moredoors.lock.PuzzleDifficulty;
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
  @DisplayName("a fresh screen has nothing set, nothing lifted, and no strain")
  void startsWithNothingSet() {
    final LockpickingScreenHandler handler = handler();

    assertEquals(0, handler.pinsSet());
    assertEquals(PinFeel.SPRINGY, handler.feel());
    assertEquals(0, handler.lift());
    assertEquals(0.0f, handler.strain());
    assertSame(DATA, handler.data());
  }

  @Test
  @DisplayName("what the server reports is what the screen draws")
  void takesItsStateFromTheServer() {
    final LockpickingScreenHandler handler = handler();
    handler.reportFeel(PinFeel.BINDING, 6, 0.5f, 0.25f, 0b10010);

    assertEquals(PinFeel.BINDING, handler.feel());
    assertEquals(6, handler.lift());
    assertEquals(0.5f, handler.closeness());
    assertEquals(0.25f, handler.strain());
    assertEquals(2, handler.pinsSet());
    assertTrue(handler.isSet(1));
    assertTrue(handler.isSet(4));
    assertFalse(handler.isSet(0));
  }

  @Test
  @DisplayName("a report beyond the lock is pulled back to what the lock can show")
  void clampsWhatItIsTold() {
    final LockpickingScreenHandler handler = handler();
    handler.reportFeel(null, 99, 4.0f, -1.0f, -1);

    assertEquals(PinFeel.SPRINGY, handler.feel());
    assertEquals(PuzzleDifficulty.LIFT_TOP, handler.lift());
    assertEquals(1.0f, handler.closeness());
    assertEquals(0.0f, handler.strain());
    assertEquals(DATA.pins(), handler.pinsSet());
    assertFalse(handler.isSet(DATA.pins()));
    assertFalse(handler.isSet(-1));
  }

  @Test
  @DisplayName("the screen holds no items, so nothing can be shifted out of it")
  void holdsNoItems() {
    assertTrue(handler().quickMove(null, 0).isEmpty());
    assertSame(ItemStack.EMPTY, handler().quickMove(null, 0));
  }
}
