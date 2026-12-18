package com.grahambartley.heistcraft.vault.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.grahambartley.heistcraft.vault.world.VaultSiting.Column;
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

class VaultSitingTest {

  private static final VaultDoor DOOR = new VaultDoor("/lobby", 3, 1, 0, Direction.NORTH, false);

  private static VaultSiting ground(final boolean dry, final int maxRise) {
    return new VaultSiting(Optional.of(DOOR), dry, maxRise, List.of(), 0, List.of());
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
    assertEquals(expected, ground(true, maxRise).accepts(dryFloors(first, second)));
  }

  @Test
  @DisplayName("the rise is measured across every column, not between neighbours")
  void riseAcrossAll() {
    assertFalse(ground(true, 6).accepts(dryFloors(64, 67, 70, 73)));
    assertTrue(ground(true, 6).accepts(dryFloors(64, 67, 70, 66)));
  }

  @ParameterizedTest
  @CsvSource({"true,false", "false,true"})
  @DisplayName("water refuses dry ground only")
  void water(final boolean dry, final boolean expected) {
    assertEquals(
        expected, ground(dry, 6).accepts(Stream.of(new Column(64, 64), new Column(66, 64))));
  }

  @Test
  @DisplayName("no columns means no ground")
  void empty() {
    assertFalse(ground(true, 6).accepts(Stream.empty()));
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
        VaultSiting.samples(new BlockBox(0, 0, 0, 10, 5, 10), outside, 8));
  }

  @Test
  @DisplayName("a box of one column is sampled once besides the door")
  void oneColumn() {
    assertEquals(
        2, VaultSiting.samples(new BlockBox(3, 0, 3, 3, 5, 3), new ColumnPos(3, 2), 8).size());
  }

  @ParameterizedTest
  @CsvSource({"true,6", "false,12", "true,0"})
  @DisplayName("the data form keeps every field it is given")
  void codecRoundTrip(final boolean dry, final int maxRise) {
    final VaultSiting written = ground(dry, maxRise);
    assertEquals(
        written,
        VaultSiting.CODEC
            .parse(
                JsonOps.INSTANCE,
                VaultSiting.CODEC.encodeStart(JsonOps.INSTANCE, written).getOrThrow())
            .getOrThrow());
  }

  @Test
  @DisplayName("ground is dry unless the data says otherwise")
  void dryByDefault() {
    final JsonObject json =
        VaultSiting.CODEC
            .encodeStart(JsonOps.INSTANCE, ground(false, 6))
            .getOrThrow()
            .getAsJsonObject();
    json.remove("dry");
    assertTrue(VaultSiting.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow().dry());
  }

  @Test
  @DisplayName("a siting with no entrance, doors or cover reads only its defaults")
  void defaults() {
    final VaultSiting bare =
        VaultSiting.CODEC.parse(JsonOps.INSTANCE, new JsonObject()).getOrThrow();
    assertEquals(Optional.empty(), bare.entrance());
    assertEquals(List.of(), bare.doors());
    assertEquals(0, bare.cover());
    assertEquals(List.of(), bare.clear());
    assertTrue(bare.dry());
  }

  @Test
  @DisplayName("doors and cover survive a save and a load")
  void doorsAndCoverRoundTrip() {
    final VaultSiting written =
        new VaultSiting(
            Optional.empty(),
            true,
            64,
            List.of(DOOR, DOOR),
            3,
            List.of(new VaultClear("/hall_", 16)));
    assertEquals(
        written,
        VaultSiting.CODEC
            .parse(
                JsonOps.INSTANCE,
                VaultSiting.CODEC.encodeStart(JsonOps.INSTANCE, written).getOrThrow())
            .getOrThrow());
  }
}
