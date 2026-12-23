package com.grahambartley.heistcraft.downed;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.vault.site.DimensionKey;
import com.mojang.serialization.JsonOps;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;
import net.minecraft.world.World;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

class BleedOutTest {

  private static final DimensionKey WARD = new DimensionKey(World.OVERWORLD, 7L);

  @ParameterizedTest(name = "Muscle {0}: {1} ticks")
  @CsvSource({"false, 600", "true, 900"})
  @DisplayName("a downed player has 30 seconds, or 45 as Muscle")
  void time(final boolean muscle, final int ticks) {
    final BleedOut bleed = BleedOut.start(muscle, WARD, Optional.empty());
    assertEquals(ticks, bleed.left());
    assertEquals(ticks, bleed.total());
  }

  @Test
  @DisplayName("each tick takes one away, and the time stops at nothing")
  void runsOut() {
    final BleedOut last = new BleedOut(1, 600, WARD, Optional.empty());
    assertFalse(last.over());
    assertTrue(last.next().over());
    assertEquals(0, last.next().next().left());
    assertEquals(600, last.next().total());
  }

  @ParameterizedTest(name = "{0} ticks left of 600")
  @CsvSource({"600, true", "591, true", "590, false", "1, false"})
  @DisplayName("only the first half second still counts as going down")
  void settling(final int left, final boolean settling) {
    assertEquals(settling, new BleedOut(left, 600, WARD, Optional.empty()).settling());
  }

  static Stream<BleedOut> bleeds() {
    return Stream.of(
        BleedOut.start(true, WARD, Optional.empty()),
        new BleedOut(17, 600, WARD, Optional.of(new UUID(3L, 4L))));
  }

  @ParameterizedTest
  @MethodSource("bleeds")
  @DisplayName("the time left, the ward and who did it are saved with the player")
  void saved(final BleedOut bleed) {
    final var written = BleedOut.CODEC.encodeStart(JsonOps.INSTANCE, bleed).getOrThrow();
    assertEquals(bleed, BleedOut.CODEC.parse(JsonOps.INSTANCE, written).getOrThrow());
  }
}
