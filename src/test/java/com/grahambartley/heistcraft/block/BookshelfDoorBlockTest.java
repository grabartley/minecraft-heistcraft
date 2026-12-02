package com.grahambartley.heistcraft.block;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.registry.DoorSettings;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.MapColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.EmptyBlockView;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class BookshelfDoorBlockTest {

  private static final double DOOR_THICKNESS = 3.0 / 16.0;

  private static final BookshelfDoorBlock DOOR =
      new BookshelfDoorBlock(
          BlockSetType.OAK,
          DoorSettings.wood(MapColor.OAK_TAN, DoorSettings.LIGHT_WOOD_STRENGTH).get());

  private static BlockState facing(final Direction facing, final boolean open) {
    return DOOR.getDefaultState().with(DoorBlock.FACING, facing).with(DoorBlock.OPEN, open);
  }

  @ParameterizedTest
  @EnumSource(
      value = Direction.class,
      names = {"NORTH", "SOUTH", "EAST", "WEST"})
  @DisplayName("closed, it fills the whole block, so it sits flush with the bookshelves around it")
  void closedItFillsTheWholeBlock(final Direction facing) {
    final BlockState closed = facing(facing, false);

    assertEquals(
        VoxelShapes.fullCube().getBoundingBox(),
        closed.getOutlineShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN).getBoundingBox());
    assertEquals(
        VoxelShapes.fullCube().getBoundingBox(),
        closed.getCollisionShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN).getBoundingBox());
  }

  @ParameterizedTest
  @EnumSource(
      value = Direction.class,
      names = {"NORTH", "SOUTH", "EAST", "WEST"})
  @DisplayName("open, it is as thin as any door")
  void openItIsAsThinAsAnyDoor(final Direction facing) {
    final Box box =
        facing(facing, true)
            .getOutlineShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN)
            .getBoundingBox();

    assertEquals(DOOR_THICKNESS, Math.min(box.getLengthX(), box.getLengthZ()), 1.0e-6);
    assertEquals(1.0, Math.max(box.getLengthX(), box.getLengthZ()), 1.0e-6);
  }
}
