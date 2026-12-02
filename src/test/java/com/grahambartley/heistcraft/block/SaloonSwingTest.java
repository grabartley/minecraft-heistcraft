package com.grahambartley.heistcraft.block;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class SaloonSwingTest {

  private static final BlockPos DOOR = new BlockPos(8, 64, 8);
  private static final double A_BLOCK_AWAY = 1.5;

  private static List<Direction> facings() {
    return List.of(Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST);
  }

  private static Vec3d standing(final Direction from) {
    return Vec3d.ofCenter(DOOR).add(Vec3d.of(from.getVector()).multiply(A_BLOCK_AWAY));
  }

  @ParameterizedTest(name = "facing {0}")
  @MethodSource("facings")
  @DisplayName("a pusher standing on the side the door faces sends the leaf the other way")
  void aPusherOnTheFacingSideSendsTheLeafBack(final Direction facing) {
    assertEquals(SaloonSwing.BACK, SaloonSwing.awayFrom(facing, standing(facing), DOOR));
  }

  @ParameterizedTest(name = "facing {0}")
  @MethodSource("facings")
  @DisplayName("a pusher standing behind the door sends the leaf forward, away from them")
  void aPusherBehindTheDoorSendsTheLeafForward(final Direction facing) {
    assertEquals(
        SaloonSwing.FORWARD, SaloonSwing.awayFrom(facing, standing(facing.getOpposite()), DOOR));
  }

  @ParameterizedTest(name = "facing {0}")
  @MethodSource("facings")
  @DisplayName("a pusher standing level with the door is never sent a leaf through themselves")
  void aPusherLevelWithTheDoorStillGetsADefinedSwing(final Direction facing) {
    final SaloonSwing swing = SaloonSwing.awayFrom(facing, Vec3d.ofCenter(DOOR), DOOR);

    assertTrue(swing.isOpen(), "a push must always open the leaf");
  }

  @Test
  @DisplayName("resting is the only state that is not open, so a leaf at rest blocks the doorway")
  void restingIsTheOnlyStateThatIsNotOpen() {
    assertFalse(SaloonSwing.RESTING.isOpen());
    assertTrue(SaloonSwing.FORWARD.isOpen());
    assertTrue(SaloonSwing.BACK.isOpen());
  }

  @Test
  @DisplayName("every swing serialises to the name its blockstate variants are keyed by")
  void everySwingSerialisesToItsBlockstateName() {
    assertEquals("resting", SaloonSwing.RESTING.asString());
    assertEquals("forward", SaloonSwing.FORWARD.asString());
    assertEquals("back", SaloonSwing.BACK.asString());
  }
}
