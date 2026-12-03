package com.grahambartley.heistcraft.vault.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.vault.world.VaultGround.Column;
import com.mojang.serialization.JsonOps;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.ColumnPos;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VaultGroundTest {

  private static final VaultApproachSpec DOOR =
      new VaultApproachSpec("/lobby", 3, 1, 0, Direction.NORTH);

  private static VaultGround ground(
      final boolean dry, final int maxRise, final int spacing, final Optional<Integer> maxLift) {
    return new VaultGround(DOOR, dry, maxRise, spacing, maxLift);
  }

  private static Stream<Column> dryFloors(final int... floors) {
    return IntStream.of(floors).mapToObj(floor -> new Column(floor, floor));
  }

  @ParameterizedTest
  @CsvSource({"64,64,false", "65,64,true", "63,64,false"})
  @DisplayName("a column is under water when its surface is above its floor")
  void underWater(final int surface, final int floor, final boolean expected) {
    assertEquals(expected, new Column(surface, floor).underWater());
  }

  @ParameterizedTest
  @CsvSource({"6,64,70,true", "6,64,71,false", "6,70,64,true", "6,71,64,false", "0,64,64,true"})
  @DisplayName("ground is refused once it rises more than the limit")
  void rise(final int maxRise, final int first, final int second, final boolean expected) {
    assertEquals(
        expected, ground(true, maxRise, 8, Optional.empty()).accepts(dryFloors(first, second)));
  }

  @Test
  @DisplayName("the rise is measured across every column, not between neighbours")
  void riseAcrossAll() {
    assertFalse(ground(true, 6, 8, Optional.empty()).accepts(dryFloors(64, 67, 70, 73)));
    assertTrue(ground(true, 6, 8, Optional.empty()).accepts(dryFloors(64, 67, 70, 66)));
  }

  @ParameterizedTest
  @CsvSource({"true,false", "false,true"})
  @DisplayName("water refuses dry ground only")
  void water(final boolean dry, final boolean expected) {
    assertEquals(
        expected,
        ground(dry, 6, 8, Optional.empty())
            .accepts(Stream.of(new Column(64, 64), new Column(66, 64))));
  }

  @Test
  @DisplayName("no columns means no ground")
  void empty() {
    assertFalse(ground(true, 6, 8, Optional.empty()).accepts(Stream.empty()));
  }

  @ParameterizedTest
  @CsvSource({"4,4,true", "4,-4,true", "4,5,false", "4,-5,false", "0,0,true", "0,1,false"})
  @DisplayName("a lift limit holds both up and down")
  void liftLimit(final int limit, final int lift, final boolean expected) {
    assertEquals(expected, ground(true, 6, 8, Optional.of(limit)).allowsLift(lift));
  }

  @ParameterizedTest
  @CsvSource({"0", "40", "-40"})
  @DisplayName("without a limit any lift is allowed")
  void anyLift(final int lift) {
    assertTrue(ground(true, 6, 8, Optional.empty()).allowsLift(lift));
  }

  @Test
  @DisplayName("samples start outside the door, then step across the box and end on its far edges")
  void samples() {
    final ColumnPos outside = new ColumnPos(5, -1);
    assertEquals(
        List.of(
            outside,
            new ColumnPos(0, 0),
            new ColumnPos(0, 8),
            new ColumnPos(0, 10),
            new ColumnPos(8, 0),
            new ColumnPos(8, 8),
            new ColumnPos(8, 10),
            new ColumnPos(10, 0),
            new ColumnPos(10, 8),
            new ColumnPos(10, 10)),
        ground(true, 6, 8, Optional.empty()).samples(new BlockBox(0, 0, 0, 10, 5, 10), outside));
  }

  @Test
  @DisplayName("a box of one column is sampled once besides the door")
  void oneColumn() {
    assertEquals(
        2,
        ground(true, 6, 8, Optional.empty())
            .samples(new BlockBox(3, 0, 3, 3, 5, 3), new ColumnPos(3, 2))
            .size());
  }

  @Test
  @DisplayName("the data form defaults to dry ground, eight block spacing and no lift limit")
  void codecDefaults() {
    final VaultGround written = ground(true, 6, 8, Optional.empty());
    final VaultGround read =
        VaultGround.CODEC
            .parse(
                JsonOps.INSTANCE,
                VaultGround.CODEC.encodeStart(JsonOps.INSTANCE, written).getOrThrow())
            .getOrThrow();
    assertEquals(written, read);
  }

  @Test
  @DisplayName("the data form keeps every field it is given")
  void codecRoundTrip() {
    final VaultGround written = ground(false, 12, 4, Optional.of(9));
    assertEquals(
        written,
        VaultGround.CODEC
            .parse(
                JsonOps.INSTANCE,
                VaultGround.CODEC.encodeStart(JsonOps.INSTANCE, written).getOrThrow())
            .getOrThrow());
  }
}
