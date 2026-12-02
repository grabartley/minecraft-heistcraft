package com.grahambartley.heistcraft.menu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.lock.pick.PickFinish;
import com.grahambartley.heistcraft.lock.pick.PickPuzzle;
import net.minecraft.item.ItemStack;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class LockpickingScreenHandlerTest {

  private static final LockpickingScreenData DATA = new LockpickingScreenData(LockMetal.IRON, 0.0f);

  private static LockpickingScreenHandler handler() {
    return new LockpickingScreenHandler(3, null, DATA);
  }

  @Test
  @DisplayName("a fresh screen has the lock at rest and no strain")
  void startsAtRest() {
    final LockpickingScreenHandler handler = handler();

    assertEquals(0, handler.turn());
    assertEquals(0.0f, handler.strain());
    assertFalse(handler.isStuck());
    assertEquals(PickFinish.NONE, handler.finish());
    assertSame(DATA, handler.data());
  }

  @Test
  @DisplayName("a worn pick's screen opens with its spent share already on the bar")
  void startsAtTheStrainItWasOpenedWith() {
    final LockpickingScreenHandler handler =
        new LockpickingScreenHandler(3, null, new LockpickingScreenData(LockMetal.IRON, 0.75f));

    assertEquals(0.75f, handler.strain());
  }

  @Test
  @DisplayName("what the server reports is what the screen draws")
  void takesItsStateFromTheServer() {
    final LockpickingScreenHandler handler = handler();
    handler.reportFeel(36, 0.25f, true, PickFinish.SNAPPED);

    assertEquals(36, handler.turn());
    assertEquals(0.25f, handler.strain());
    assertTrue(handler.isStuck());
    assertEquals(PickFinish.SNAPPED, handler.finish());
  }

  @Test
  @DisplayName("a report beyond the lock is pulled back to what the lock can show")
  void clampsWhatItIsTold() {
    final LockpickingScreenHandler handler = handler();
    handler.reportFeel(999, 4.0f, false, null);

    assertEquals(PickPuzzle.OPEN_TURN, handler.turn());
    assertEquals(1.0f, handler.strain());
    assertEquals(PickFinish.NONE, handler.finish());
  }

  @Test
  @DisplayName("the screen holds no items, so nothing can be shifted out of it")
  void holdsNoItems() {
    assertTrue(handler().quickMove(null, 0).isEmpty());
    assertSame(ItemStack.EMPTY, handler().quickMove(null, 0));
  }
}
