package com.grahambartley.heistcraft.vault.pocket;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.Random;
import java.util.UUID;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class StaffKeysTest {

  private static final Identifier OVERWORLD = Identifier.of("overworld");
  private static final Identifier NETHER = Identifier.of("the_nether");
  private static final int ROLLS = 10_000;

  @Test
  @DisplayName("half of all Turnkeys start a run with a staff key")
  void halfHaveOne() {
    final Random random = new Random(305L);
    int carrying = 0;
    for (int roll = 0; roll < ROLLS; roll++) {
      if (StaffKeys.startsWithKey(4L, 2, new UUID(random.nextLong(), random.nextLong()))) {
        carrying++;
      }
    }
    assertEquals(0.5, (double) carrying / ROLLS, 0.02);
  }

  @Test
  @DisplayName("staff doors share one lock that changes with the dimension, the site and the run")
  void lockId() {
    final UUID lock = StaffKeys.lockId(OVERWORLD, 4L, 2);
    assertEquals(lock, StaffKeys.lockId(OVERWORLD, 4L, 2));
    assertNotEquals(lock, StaffKeys.lockId(NETHER, 4L, 2));
    assertNotEquals(lock, StaffKeys.lockId(OVERWORLD, 5L, 2));
    assertNotEquals(lock, StaffKeys.lockId(OVERWORLD, 4L, 3));
  }
}
