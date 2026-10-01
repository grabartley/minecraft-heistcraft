package com.grahambartley.moredoors.block;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.registry.DoorSettings;
import com.grahambartley.moredoors.registry.ModBlockSetTypes;
import java.util.stream.Stream;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.MapColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.EmptyBlockView;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class DrawbridgeDoorBlockTest {

  private static final double T = DrawbridgeDoorBlock.THICKNESS;

  private final DrawbridgeDoorBlock drawbridge =
      new DrawbridgeDoorBlock(
          ModBlockSetTypes.DRAWBRIDGE,
          DoorSettings.wood(MapColor.SPRUCE_BROWN, DoorSettings.WOOD_STRENGTH).get());

  private static Stream<Arguments> panels() {
    return Stream.of(
        Arguments.of(Direction.NORTH, new Box(0, 0, 0, 1, 1, T)),
        Arguments.of(Direction.SOUTH, new Box(0, 0, 1 - T, 1, 1, 1)),
        Arguments.of(Direction.WEST, new Box(0, 0, 0, T, 1, 1)),
        Arguments.of(Direction.EAST, new Box(1 - T, 0, 0, 1, 1, 1)));
  }

  private BlockState facing(final Direction facing) {
    return drawbridge.getDefaultState().with(DoorBlock.FACING, facing);
  }

  private static Box outline(final BlockState state) {
    return state.getOutlineShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN).getBoundingBox();
  }

  @ParameterizedTest(name = "facing {0}")
  @MethodSource("panels")
  @DisplayName("a raised drawbridge stands against the face of the doorway it lowers away from")
  void aRaisedDrawbridgeStandsOnTheFarFace(final Direction facing, final Box expected) {
    assertEquals(expected, outline(facing(facing)));
  }

  @Test
  @DisplayName("a lowered cell is a flat deck three pixels thick to walk on")
  void aLoweredCellIsAFlatDeck() {
    assertEquals(
        new Box(0, 0, 0, 1, T, 1), outline(facing(Direction.EAST).with(DoorBlock.OPEN, true)));
  }

  @Test
  @DisplayName("a moving cell at the foot of the doorway is felt as both panel and deck")
  void aMovingCellIsFeltAsBoth() {
    final BlockState moving = facing(Direction.NORTH).with(AnimatedLeafDoor.MOVING, true);

    assertEquals(
        2,
        moving.getOutlineShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN).getBoundingBoxes().size());
    assertEquals(new Box(0, 0, 0, 1, 1, 1), outline(moving));
  }

  @Test
  @DisplayName("the chunk draws nothing for a drawbridge, because its block entity draws it")
  void theChunkDrawsNothing() {
    assertEquals(BlockRenderType.INVISIBLE, drawbridge.getDefaultState().getRenderType());
  }

  @Test
  @DisplayName("only the bottom cell of the first column carries the block entity")
  void onlyTheOriginIsTheController() {
    final BlockState bottom = drawbridge.getDefaultState();

    assertTrue(
        DrawbridgeDoorBlock.isController(bottom.with(BaseDoorBlock.COLUMN, DoorColumn.FIRST)));
    assertFalse(
        DrawbridgeDoorBlock.isController(bottom.with(BaseDoorBlock.COLUMN, DoorColumn.LAST)));
    assertFalse(
        DrawbridgeDoorBlock.isController(bottom.with(BaseDoorBlock.SEGMENT, DoorSegment.TOP)));
  }

  @Test
  @DisplayName("a drawbridge moves and holds water, and is always locked both ways")
  void aDrawbridgeIsLockedBothWays() {
    assertTrue(drawbridge.isHeldByItsLock(true));
    assertTrue(drawbridge.isHeldByItsLock(false));
    assertTrue(drawbridge.landing(true).isPresent());
    assertTrue(drawbridge.landing(false).isPresent());
  }
}
