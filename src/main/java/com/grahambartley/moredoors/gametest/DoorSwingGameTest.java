package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.block.BaseDoorBlock;
import com.grahambartley.moredoors.block.SaloonDoorBlock;
import com.grahambartley.moredoors.block.SaloonSwing;
import com.grahambartley.moredoors.frame.Opening;
import com.grahambartley.moredoors.registry.ModDoors;
import com.grahambartley.moredoors.registry.RegisteredDoor;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.DoorStructurePlacer;
import com.grahambartley.moredoors.structure.DoorStructureToggle;
import java.util.Collection;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.CustomTestProvider;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.test.TestFunction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;

public final class DoorSwingGameTest implements FabricGameTest {

  private static final String TEMPLATE = "more-doors:frame_pad";
  private static final String BATCH = "door-swings";
  private static final int TICK_LIMIT = 20;
  private static final Direction FACING = Direction.NORTH;
  private static final int WIDTH = 3;
  private static final int HEIGHT = 2;

  @CustomTestProvider
  public Collection<TestFunction> everySwingingStyleMovesItsCollisionAtOnce() {
    return ModDoors.doors().stream()
        .filter(door -> door.definition().kind().drawnInTheWorld())
        .filter(door -> door.block() instanceof BaseDoorBlock)
        .map(RegisteredDoor::name)
        .map(
            style ->
                new TestFunction(
                    BATCH,
                    BATCH + ".collisionatonce." + style,
                    TEMPLATE,
                    TICK_LIMIT,
                    0L,
                    true,
                    context -> assertCollisionMovesAtOnce(context, style)))
        .toList();
  }

  private static void assertCollisionMovesAtOnce(final TestContext context, final String style) {
    final ServerWorld world = context.getWorld();
    final BlockPos origin = DoorTestSupport.buildWall(context, FACING, WIDTH, HEIGHT);
    final DoorStructure door =
        DoorStructurePlacer.place(
                world,
                DoorTestSupport.multiBlockDoorNamed(style),
                new Opening(context.getAbsolutePos(origin), FACING, WIDTH, HEIGHT),
                false)
            .orElseThrow(() -> new IllegalStateException(style + " should place"));

    context.assertTrue(
        DoorStructureToggle.setOpen(world, door, true, null), style + " should open");
    for (int column = 1; column < WIDTH; column++) {
      for (int row = 0; row < HEIGHT; row++) {
        final BlockPos doorway = door.posAt(column, row);
        context.assertTrue(
            collisionAt(world, doorway).isEmpty(),
            style + " should clear its doorway the tick it opens, at " + doorway);
      }
    }

    context.assertTrue(
        DoorStructureToggle.setOpen(world, door, false, null), style + " should close");
    for (final BlockPos doorway : door.positions()) {
      context.assertFalse(
          collisionAt(world, doorway).isEmpty(),
          style + " should block its doorway the tick it closes, at " + doorway);
    }
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aSaloonLeafMovesItsCollisionTheTickItSwings(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final SaloonDoorBlock saloon = (SaloonDoorBlock) DoorTestSupport.doorNamed("saloon_door");
    final BlockPos lower = context.getAbsolutePos(new BlockPos(2, 1, 2));
    final BlockState resting =
        saloon
            .getDefaultState()
            .with(DoorBlock.FACING, FACING)
            .with(DoorBlock.HALF, DoubleBlockHalf.LOWER);
    context.setBlockState(new BlockPos(2, 1, 2), resting);
    context.setBlockState(
        new BlockPos(2, 2, 2), resting.with(DoorBlock.HALF, DoubleBlockHalf.UPPER));
    final VoxelShape shut = collisionAt(world, lower);

    saloon.swingTo(world, lower, world.getBlockState(lower), SaloonSwing.FORWARD, null);
    context.assertFalse(
        collisionAt(world, lower).getBoundingBox().equals(shut.getBoundingBox()),
        "a saloon leaf should move out of the doorway the tick it swings");

    saloon.swingTo(world, lower, world.getBlockState(lower), SaloonSwing.RESTING, null);
    context.assertTrue(
        collisionAt(world, lower).getBoundingBox().equals(shut.getBoundingBox()),
        "a saloon leaf should be back in the doorway the tick it rests");
    context.complete();
  }

  private static VoxelShape collisionAt(final ServerWorld world, final BlockPos pos) {
    return world.getBlockState(pos).getCollisionShape(world, pos);
  }
}
