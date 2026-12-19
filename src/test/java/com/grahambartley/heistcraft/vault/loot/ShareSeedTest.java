package com.grahambartley.heistcraft.vault.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class ShareSeedTest {

  private static final UUID FIRST = new UUID(1L, 2L);
  private static final UUID SECOND = new UUID(3L, 4L);

  @Test
  void theSameShareAlwaysGetsTheSameSeed() {
    assertEquals(ShareSeed.of(7L, 2, 9L, FIRST), ShareSeed.of(7L, 2, 9L, FIRST));
  }

  @Test
  void everyPartChangesTheSeed() {
    final long seed = ShareSeed.of(7L, 2, 9L, FIRST);
    assertNotEquals(seed, ShareSeed.of(8L, 2, 9L, FIRST));
    assertNotEquals(seed, ShareSeed.of(7L, 3, 9L, FIRST));
    assertNotEquals(seed, ShareSeed.of(7L, 2, 10L, FIRST));
    assertNotEquals(seed, ShareSeed.of(7L, 2, 9L, SECOND));
  }
}
