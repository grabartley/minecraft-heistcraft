package com.grahambartley.heistcraft.block;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.registry.DoorSettings;
import java.util.List;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.MapColor;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.EmptyBlockView;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class SaloonDoorBlockTest {

  private static final SaloonDoorBlock DOOR =
      new SaloonDoorBlock(
          BlockSetType.OAK,
          DoorSettings.wood(MapColor.SPRUCE_BROWN, DoorSettings.LIGHT_WOOD_STRENGTH).get());

  private static final double PIXEL = 1.0 / 16.0;

  private static List<SaloonSwing> openSwings() {
    return List.of(SaloonSwing.FORWARD, SaloonSwing.BACK);
  }

  private static BlockState half(final DoubleBlockHalf which, final SaloonSwing swing) {
    return DOOR.getDefaultState()
        .with(DoorBlock.FACING, Direction.NORTH)
        .with(DoorBlock.HALF, which)
        .with(SaloonDoorBlock.SWING, swing)
        .with(DoorBlock.OPEN, swing.isOpen());
  }

  @Test
  @DisplayName("a freshly placed leaf is at rest, so a new saloon door stands closed")
  void aFreshlyPlacedLeafIsAtRest() {
    assertEquals(SaloonSwing.RESTING, DOOR.getDefaultState().get(SaloonDoorBlock.SWING));
  }

  @Test
  @DisplayName("the lower leaf leaves a gap over the floor, so a saloon door is not a full door")
  void theLowerLeafLeavesAGapOverTheFloor() {
    final double lowestPoint =
        half(DoubleBlockHalf.LOWER, SaloonSwing.RESTING)
            .getOutlineShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN)
            .getMin(Direction.Axis.Y);

    assertEquals(SaloonDoorBlock.LEAF_BOTTOM_EDGE * PIXEL, lowestPoint, PIXEL / 2.0);
  }

  @Test
  @DisplayName("the upper leaf leaves a gap under the lintel, so a saloon door is a short leaf")
  void theUpperLeafLeavesAGapUnderTheLintel() {
    final double highestPoint =
        half(DoubleBlockHalf.UPPER, SaloonSwing.RESTING)
            .getOutlineShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN)
            .getMax(Direction.Axis.Y);

    assertEquals(SaloonDoorBlock.LEAF_TOP_EDGE * PIXEL, highestPoint, PIXEL / 2.0);
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("openSwings")
  @DisplayName("a leaf already swung is sent back to rest rather than swung further")
  void aLeafAlreadySwungIsSentBackToRest(final SaloonSwing swing) {
    assertEquals(
        SaloonSwing.RESTING,
        SaloonDoorBlock.nextSwingFor(half(DoubleBlockHalf.LOWER, swing), BlockPos.ORIGIN, null));
  }

  @Test
  @DisplayName("a resting leaf with no pusher still swings, so redstone never leaves it stuck")
  void aRestingLeafWithNoPusherStillSwings() {
    assertTrue(
        SaloonDoorBlock.nextSwingFor(
                half(DoubleBlockHalf.LOWER, SaloonSwing.RESTING), BlockPos.ORIGIN, null)
            .isOpen());
  }
}
