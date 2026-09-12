package com.grahambartley.moredoors.structure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.grahambartley.moredoors.frame.DoorOrientation;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class DoorHingesTest {

  private static final Path BLOCKSTATE =
      Path.of("src/main/resources/assets/more-doors/blockstates/glass_door.json");
  private static final Direction UNROTATED_HINGE_SIDE = Direction.NORTH;
  private static final int QUARTER_TURN = 90;

  private static List<Arguments> facings() {
    return List.of(
        Arguments.of(Direction.EAST, DoorHinge.LEFT),
        Arguments.of(Direction.NORTH, DoorHinge.LEFT),
        Arguments.of(Direction.SOUTH, DoorHinge.RIGHT),
        Arguments.of(Direction.WEST, DoorHinge.RIGHT));
  }

  @ParameterizedTest(name = "facing {0}")
  @MethodSource("facings")
  @DisplayName("the hinge value at the first column follows the blockstate rotation table")
  void theFirstColumnHingeFollowsTheRotationTable(
      final Direction facing, final DoorHinge expected) {
    assertEquals(expected, DoorHinges.hingedAtFirstColumn(facing));
  }

  @ParameterizedTest(name = "facing {0}")
  @MethodSource("facings")
  @DisplayName("the two ends of a double door hinge on opposite sides so the leaves part")
  void theTwoEndsHingeOnOppositeSides(final Direction facing) {
    assertNotEquals(DoorHinges.hingedAtFirstColumn(facing), DoorHinges.hingedAtLastColumn(facing));
  }

  @ParameterizedTest(name = "facing {0}")
  @MethodSource("facings")
  @DisplayName("each leaf's hinge lands on that leaf's own outer end in the model that ships")
  void eachLeafHingeLandsOnItsOwnEnd(final Direction facing) throws IOException {
    final Direction firstColumnEnd = DoorOrientation.widthDirection(facing).getOpposite();

    assertEquals(
        firstColumnEnd,
        hingeSideOf(facing, DoorHinges.hingedAtFirstColumn(facing)),
        "the first column's hinge should sit at the first column's end");
    assertEquals(
        firstColumnEnd.getOpposite(),
        hingeSideOf(facing, DoorHinges.hingedAtLastColumn(facing)),
        "the last column's hinge should sit at the far end");
  }

  private static Direction hingeSideOf(final Direction facing, final DoorHinge hinge)
      throws IOException {
    final JsonObject variants =
        new Gson()
            .fromJson(Files.readString(BLOCKSTATE, StandardCharsets.UTF_8), JsonObject.class)
            .getAsJsonObject("variants");
    final String key =
        "facing=" + facing.asString() + ",hinge=" + hinge.asString() + ",open=false,segment=bottom";
    final JsonObject variant = variants.getAsJsonObject(key);
    final int rotation = variant.has("y") ? variant.get("y").getAsInt() : 0;

    Direction side = UNROTATED_HINGE_SIDE;
    for (int turn = 0; turn < rotation / QUARTER_TURN; turn++) {
      side = side.rotateYClockwise();
    }
    return variant.get("model").getAsString().endsWith("_right") ? side.getOpposite() : side;
  }
}
