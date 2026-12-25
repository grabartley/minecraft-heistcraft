package com.grahambartley.heistcraft.hatch;

import static com.grahambartley.heistcraft.config.ConfigFixtures.with;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import com.grahambartley.heistcraft.config.HatchConfig;
import com.grahambartley.heistcraft.frame.OpeningSpace;
import com.grahambartley.heistcraft.frame.RefusalReason;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class HatchDetectorTest {

  private static final int LEVEL = 64;
  private static final BlockPos CLICKED = new BlockPos(0, LEVEL, 0);

  private static final class Floor implements OpeningSpace {

    private final Set<BlockPos> holes = new HashSet<>();
    private boolean roofed;

    Floor hole(final int fromX, final int fromZ, final int sizeX, final int sizeZ) {
      for (int x = fromX; x < fromX + sizeX; x++) {
        for (int z = fromZ; z < fromZ + sizeZ; z++) {
          holes.add(new BlockPos(x, LEVEL, z));
        }
      }
      return this;
    }

    Floor roofed() {
      roofed = true;
      return this;
    }

    @Override
    public boolean isOpen(final BlockPos pos) {
      return pos.getY() > LEVEL ? !roofed : holes.contains(pos);
    }
  }

  private static final class FlatGround implements OpeningSpace {
    @Override
    public boolean isOpen(final BlockPos pos) {
      return true;
    }
  }

  private static HatchOpening detected(final OpeningSpace space, final HatchConfig limits) {
    return assertInstanceOf(
            HatchDetection.Detected.class, HatchDetector.detect(space, CLICKED, limits))
        .opening();
  }

  static Stream<Arguments> everySize() {
    return IntStream.rangeClosed(1, 5)
        .boxed()
        .flatMap(x -> IntStream.rangeClosed(1, 5).mapToObj(z -> Arguments.of(x, z)));
  }

  @ParameterizedTest
  @MethodSource("everySize")
  @DisplayName("every size fills its hole from its first cell")
  void fillsTheHole(final int sizeX, final int sizeZ) {
    final HatchOpening opening =
        detected(new Floor().hole(0, 0, sizeX, sizeZ), HatchConfig.DEFAULT);

    assertEquals(new HatchOpening(CLICKED, sizeX, sizeZ), opening);
  }

  @ParameterizedTest
  @MethodSource("everySize")
  @DisplayName("every cell of a hole gives the same hatch")
  void anyCellGivesTheSameHatch(final int offsetX, final int offsetZ) {
    final HatchOpening opening =
        detected(new Floor().hole(1 - offsetX, 1 - offsetZ, 5, 5), HatchConfig.DEFAULT);

    assertEquals(new HatchOpening(CLICKED.add(1 - offsetX, 0, 1 - offsetZ), 5, 5), opening);
  }

  @Test
  @DisplayName("a hole past the limit gets the largest hatch centred on the click")
  void capsAtTheLimit() {
    assertEquals(
        new HatchOpening(CLICKED.add(-2, 0, -2), 5, 5),
        detected(new Floor().hole(-4, -4, 9, 9), HatchConfig.DEFAULT));
  }

  @Test
  @DisplayName("an uneven hole gives the biggest rectangle around the click")
  void takesTheBiggestRectangle() {
    assertEquals(
        new HatchOpening(CLICKED, 4, 3),
        detected(new Floor().hole(0, 0, 4, 3).hole(0, 0, 1, 4), HatchConfig.DEFAULT));
  }

  @Test
  @DisplayName("a blocked cell cuts the hatch short")
  void stopsAtABlockedCell() {
    final HatchOpening opening = detected(new Floor().hole(0, 0, 2, 1), HatchConfig.DEFAULT);

    assertEquals(2, opening.area());
  }

  @Test
  @DisplayName("a hole below the minimum is refused")
  void refusesASmallHole() {
    assertRefused(
        new Floor().hole(0, 0, 1, 4),
        with(HatchConfig.MIN_HATCH_SIZE, 2).hatches(),
        RefusalReason.OPENING_TOO_SMALL);
  }

  @Test
  @DisplayName("flat open ground is not a hole")
  void refusesFlatGround() {
    assertRefused(new FlatGround(), HatchConfig.DEFAULT, RefusalReason.NO_FLOOR_FOR_HATCH);
  }

  @Test
  @DisplayName("a hole with a roof over it is a ceiling")
  void refusesACeiling() {
    assertRefused(
        new Floor().hole(0, 0, 2, 2).roofed(),
        HatchConfig.DEFAULT,
        RefusalReason.HATCH_NEEDS_OPEN_SPACE_ABOVE);
  }

  @Test
  @DisplayName("a solid clicked cell is not an opening")
  void refusesASolidCell() {
    assertRefused(new Floor(), HatchConfig.DEFAULT, RefusalReason.NOT_AN_OPENING);
  }

  private static void assertRefused(
      final OpeningSpace space, final HatchConfig limits, final RefusalReason reason) {
    assertEquals(
        reason,
        assertInstanceOf(HatchDetection.Refused.class, HatchDetector.detect(space, CLICKED, limits))
            .reason());
  }
}
