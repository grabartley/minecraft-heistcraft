package com.grahambartley.heistcraft.jam;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mojang.serialization.JsonOps;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class JamFieldTest {

  private static final JamField FIELD = new JamField(new BlockPos(10, 64, 10), 600);

  @ParameterizedTest
  @CsvSource({
    "10, 64, 10, true",
    "16, 64, 10, true",
    "10, 58, 10, true",
    "17, 64, 10, false",
    "14, 68, 10, true",
    "15, 69, 10, false",
    "14, 68, 14, false"
  })
  @DisplayName("a jam covers a ball of 6 blocks around the dart")
  void covers(final int x, final int y, final int z, final boolean covered) {
    assertEquals(covered, FIELD.covers(new BlockPos(x, y, z)));
  }

  @Test
  @DisplayName("a jam holds up to the tick before it ends")
  void activeUntilTheEnd() {
    assertTrue(FIELD.active(599));
    assertFalse(FIELD.active(600));
  }

  @Test
  @DisplayName("the blocks told about a jam reach two past its edge, as far as power is passed on")
  void feedsPastTheEdge() {
    assertEquals(4, FIELD.box().getMinX());
    assertEquals(16, FIELD.box().getMaxX());
    assertEquals(2, FIELD.boxItFeeds().getMinX());
    assertEquals(18, FIELD.boxItFeeds().getMaxX());
  }

  @Test
  @DisplayName("a jam reads back as it was saved")
  void roundTrips() {
    final var saved = JamField.CODEC.encodeStart(JsonOps.INSTANCE, FIELD).getOrThrow();
    assertEquals(FIELD, JamField.CODEC.parse(JsonOps.INSTANCE, saved).getOrThrow());
  }
}
