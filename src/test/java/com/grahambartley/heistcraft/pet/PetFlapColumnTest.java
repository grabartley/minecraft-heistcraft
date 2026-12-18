package com.grahambartley.heistcraft.pet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.structure.DoorLeafSplit;
import com.grahambartley.heistcraft.structure.DoorStructure;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

class PetFlapColumnTest {

  private static final Path ASSETS = Path.of("src/main/resources/assets/heistcraft");
  private static final Path INDEX = ASSETS.resolve("door_leaves/pet_door.json");
  private static final Path MODELS = ASSETS.resolve("models/block");

  @ParameterizedTest
  @EnumSource(
      value = Direction.class,
      names = {"NORTH", "SOUTH", "EAST", "WEST"})
  @DisplayName("an odd width puts the flap in the centre column whichever way the door faces")
  void anOddWidthUsesTheCentreColumn(final Direction facing) {
    assertEquals(0, PetFlapColumn.of(1, facing));
    assertEquals(1, PetFlapColumn.of(3, facing));
    assertEquals(2, PetFlapColumn.of(5, facing));
  }

  private static Stream<Arguments> evenWidths() {
    return Stream.of(
        Arguments.of(Direction.NORTH, 2, 0),
        Arguments.of(Direction.EAST, 2, 0),
        Arguments.of(Direction.SOUTH, 2, 1),
        Arguments.of(Direction.WEST, 2, 1),
        Arguments.of(Direction.NORTH, 4, 1),
        Arguments.of(Direction.SOUTH, 4, 2));
  }

  @ParameterizedTest(name = "{0} {1} wide")
  @MethodSource("evenWidths")
  @DisplayName("an even width puts the flap just left of the centre line, as the placer saw it")
  void anEvenWidthUsesTheColumnLeftOfCentre(
      final Direction facing, final int width, final int column) {
    assertEquals(column, PetFlapColumn.of(width, facing));
  }

  @Test
  @DisplayName("columns run to the placer's right only when the width direction is their right")
  void columnsRunRightwardOnlyWhenWidthIsToTheRight() {
    assertEquals(true, PetFlapColumn.columnsRunRightward(Direction.NORTH));
    assertEquals(false, PetFlapColumn.columnsRunRightward(Direction.SOUTH));
  }

  @Test
  @DisplayName("a door with no width has no flap")
  void aDoorWithNoWidthHasNoFlap() {
    assertThrows(IllegalArgumentException.class, () -> PetFlapColumn.of(0, Direction.NORTH));
  }

  private static Stream<Arguments> doors() {
    final List<Arguments> doors = new ArrayList<>();
    for (int width = 1; width <= 5; width++) {
      for (int height = 2; height <= 5; height++) {
        for (final Direction facing : Direction.Type.HORIZONTAL) {
          for (final boolean split : List.of(false, true)) {
            doors.add(Arguments.of(width, height, facing, split));
          }
        }
      }
    }
    return doors.stream();
  }

  @ParameterizedTest(name = "{0}x{1} facing {2}, split {3}")
  @MethodSource("doors")
  @DisplayName("the shipped leaf is cut open where the flap swings, and only on the flap cell")
  void theShippedLeafIsCutOpenWhereTheFlapSwings(
      final int width, final int height, final Direction facing, final boolean split)
      throws IOException {
    final DoorStructure door =
        new DoorStructure(
            BlockPos.ORIGIN, facing, width, height, DoorLeafSplit.leftLeafWidth(width, split));
    final int column = PetFlapColumn.of(width, facing);
    final JsonObject hinges =
        read(INDEX)
            .getAsJsonObject("sizes")
            .getAsJsonObject(door.leafWidth(door.leafOf(column)) + "x" + height);
    final String hinge = door.hingeForColumn(column).asString();
    final int local = door.leafLocalIndex(column);
    final double[] flap = bounds(read(MODELS.resolve("mechanism/pet_flap.json")));
    assertFalse(
        blocks(hinges.getAsJsonObject("flap").getAsJsonArray(hinge).get(local), flap),
        "the flap cut leaves the flap clear");
    assertTrue(
        blocks(hinges.getAsJsonArray(hinge).get(local), flap),
        "the plain cell would block the flap, so the cut is what clears it");
  }

  private static boolean blocks(final JsonElement piece, final double[] flap) throws IOException {
    for (final JsonElement element :
        read(MODELS.resolve("leaf/pet_door/" + piece.getAsString() + ".json"))
            .getAsJsonArray("elements")) {
      final double[] cube = bounds(element.getAsJsonObject());
      boolean overlaps = true;
      for (int axis = 0; axis < 3; axis++) {
        overlaps &= cube[axis] < flap[axis + 3] && cube[axis + 3] > flap[axis];
      }
      if (overlaps) {
        return true;
      }
    }
    return false;
  }

  private static double[] bounds(final JsonObject model) {
    final JsonObject cube =
        model.has("elements") ? model.getAsJsonArray("elements").get(0).getAsJsonObject() : model;
    final JsonArray from = cube.getAsJsonArray("from");
    final JsonArray to = cube.getAsJsonArray("to");
    final double[] bounds = new double[6];
    for (int axis = 0; axis < 3; axis++) {
      bounds[axis] = from.get(axis).getAsDouble();
      bounds[axis + 3] = to.get(axis).getAsDouble();
    }
    return bounds;
  }

  private static JsonObject read(final Path path) throws IOException {
    return JsonParser.parseString(Files.readString(path)).getAsJsonObject();
  }
}
