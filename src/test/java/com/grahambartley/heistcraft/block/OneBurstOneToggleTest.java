package com.grahambartley.heistcraft.block;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.explosion.Explosion;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class OneBurstOneToggleTest {

  private static final BlockPos DOOR = new BlockPos(1, 2, 3);

  @Test
  @DisplayName("outside a burst a door may always toggle")
  void outsideABurstAnythingToggles() {
    assertTrue(OneBurstOneToggle.claims(DOOR));
    assertTrue(OneBurstOneToggle.claims(DOOR));
  }

  @Test
  @DisplayName("one burst toggles a door once, however many of its cells it hits")
  void oneBurstTogglesOnce() {
    final Explosion burst = mock(Explosion.class);
    OneBurstOneToggle.during(burst, () -> assertTrue(OneBurstOneToggle.claims(DOOR)));
    OneBurstOneToggle.during(burst, () -> assertFalse(OneBurstOneToggle.claims(DOOR)));
  }

  @Test
  @DisplayName("a second burst may toggle the door again")
  void aSecondBurstTogglesAgain() {
    OneBurstOneToggle.during(
        mock(Explosion.class), () -> assertTrue(OneBurstOneToggle.claims(DOOR)));
    OneBurstOneToggle.during(
        mock(Explosion.class), () -> assertTrue(OneBurstOneToggle.claims(DOOR)));
  }
}
