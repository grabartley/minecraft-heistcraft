package com.grahambartley.moredoors.block;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.structure.DoorSwing;
import com.grahambartley.moredoors.structure.DoorTravelTime;
import com.grahambartley.moredoors.structure.LeafHinge;
import com.grahambartley.moredoors.structure.SwingLeaf;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class SaloonSwingsTest {

  private static final String ASSETS = "/assets/more-doors/";
  private static final double EPSILON = 1.0e-4;

  private final SaloonDoorBlock saloon =
      new SaloonDoorBlock(BlockSetType.OAK, AbstractBlock.Settings.create());

  static Stream<Arguments> poses() {
    return Stream.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)
        .flatMap(
            facing ->
                Stream.of(DoorHinge.LEFT, DoorHinge.RIGHT)
                    .flatMap(
                        hinge ->
                            Stream.of(SaloonSwing.FORWARD, SaloonSwing.BACK)
                                .map(swing -> Arguments.of(facing, hinge, swing))));
  }

  private static JsonObject json(final String path) throws IOException {
    try (Reader reader =
        new InputStreamReader(
            SaloonSwingsTest.class.getResourceAsStream(ASSETS + path), StandardCharsets.UTF_8)) {
      return JsonParser.parseReader(reader).getAsJsonObject();
    }
  }

  @ParameterizedTest(name = "{0} {1} {2}")
  @MethodSource("poses")
  @DisplayName("the swing ends on the hinge and angle the shipped open model is turned to")
  void matchesTheShippedOpenModel(
      final Direction facing, final DoorHinge hinge, final SaloonSwing swing) throws IOException {
    final String variant =
        "facing=%s,half=lower,hinge=%s,swing=%s"
            .formatted(facing.asString(), hinge.asString(), swing.asString());
    final JsonObject placed =
        json("blockstates/saloon_door.json").getAsJsonObject("variants").getAsJsonObject(variant);
    final String model = placed.get("model").getAsString().replace("more-doors:", "");
    final float stateTurn = placed.has("y") ? placed.get("y").getAsFloat() : 0.0f;
    final JsonObject rotation =
        json("models/" + model + ".json")
            .getAsJsonArray("elements")
            .get(0)
            .getAsJsonObject()
            .getAsJsonObject("rotation");
    final JsonArray origin = rotation.getAsJsonArray("origin");
    final Vec3d centre = new Vec3d(0.5, 0.0, 0.5);
    final Vec3d modelHinge =
        new Vec3d(origin.get(0).getAsDouble() / 16.0, 0.0, origin.get(2).getAsDouble() / 16.0);
    final Vec3d expectedPivot =
        LeafHinge.turned(modelHinge.subtract(centre), Direction.Axis.Y, -stateTurn).add(centre);

    final SwingLeaf leaf = swingFor(facing, hinge, SaloonSwing.RESTING, swing).leaves().get(0);

    assertEquals(rotation.get("angle").getAsFloat(), leaf.toDegrees(), 1.0e-6, variant);
    assertTrue(expectedPivot.distanceTo(leaf.pivot()) < EPSILON, variant + " " + leaf.pivot());
  }

  private DoorSwing swingFor(
      final Direction facing, final DoorHinge hinge, final SaloonSwing from, final SaloonSwing to) {
    final BlockState lower =
        saloon
            .getDefaultState()
            .with(DoorBlock.FACING, facing)
            .with(DoorBlock.HINGE, hinge)
            .with(DoorBlock.HALF, DoubleBlockHalf.LOWER)
            .with(SaloonDoorBlock.SWING, from);
    return SaloonSwings.between(lower, new BlockPos(3, 70, 9), from, to, 100L);
  }

  @Test
  @DisplayName("both halves are drawn resting and hidden where they stand")
  void bothHalvesAreDrawnResting() {
    final DoorSwing swing =
        swingFor(Direction.NORTH, DoorHinge.LEFT, SaloonSwing.FORWARD, SaloonSwing.RESTING);
    final SwingLeaf leaf = swing.leaves().get(0);

    assertEquals(new BlockPos(3, 70, 9), swing.key());
    assertEquals(2, leaf.cells().size());
    assertEquals(SaloonSwings.OPEN_DEGREES, leaf.fromDegrees());
    assertEquals(0.0f, leaf.toDegrees());
    assertEquals(DoorTravelTime.swingTicks(1, 2), leaf.ticks());
    leaf.cells()
        .forEach(
            cell -> {
              assertEquals(cell.drawnAt(), cell.livePos());
              assertEquals(SaloonSwing.RESTING, cell.state().get(SaloonDoorBlock.SWING));
            });
    assertEquals(DoubleBlockHalf.UPPER, leaf.cells().get(1).state().get(DoorBlock.HALF));
  }

  @ParameterizedTest
  @EnumSource(DoorHinge.class)
  @DisplayName("forward and back turn the same hinge opposite ways, and resting is shut")
  void forwardAndBackAreOpposite(final DoorHinge hinge) {
    assertEquals(
        -SaloonSwings.degrees(hinge, SaloonSwing.FORWARD),
        SaloonSwings.degrees(hinge, SaloonSwing.BACK));
    assertEquals(0.0f, SaloonSwings.degrees(hinge, SaloonSwing.RESTING));
  }
}
