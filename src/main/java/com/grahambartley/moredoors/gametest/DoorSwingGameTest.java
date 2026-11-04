package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.block.SaloonDoorBlock;
import com.grahambartley.moredoors.block.SaloonSwing;
import com.grahambartley.moredoors.frame.Opening;
import com.grahambartley.moredoors.network.DoorSwingBroadcaster;
import com.grahambartley.moredoors.registry.DoorKind;
import com.grahambartley.moredoors.registry.ModDoors;
import com.grahambartley.moredoors.registry.RegisteredDoor;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.DoorStructurePlacer;
import com.grahambartley.moredoors.structure.DoorStructureToggle;
import com.grahambartley.moredoors.structure.DoorSwing;
import com.grahambartley.moredoors.structure.DutchDoorParts;
import com.grahambartley.moredoors.structure.DutchDoorState;
import com.grahambartley.moredoors.structure.DutchDoorToggle;
import com.grahambartley.moredoors.structure.SwingCell;
import com.grahambartley.moredoors.structure.SwingLeaf;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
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
  private static final Set<DoorKind> SWINGING_KINDS =
      EnumSet.of(
          DoorKind.MULTI_BLOCK,
          DoorKind.BOOKSHELF,
          DoorKind.CAMOUFLAGE,
          DoorKind.DYED,
          DoorKind.DUTCH,
          DoorKind.PET);

  @CustomTestProvider
  public Collection<TestFunction> everySwingingStyleSendsItsSwing() {
    return ModDoors.doors().stream()
        .filter(door -> SWINGING_KINDS.contains(door.definition().kind()))
        .map(RegisteredDoor::name)
        .map(
            style ->
                new TestFunction(
                    BATCH,
                    BATCH + ".sendsitsswing." + style,
                    TEMPLATE,
                    TICK_LIMIT,
                    0L,
                    true,
                    context -> assertSendsItsSwing(context, style)))
        .toList();
  }

  private static DoorStructure place(
      final TestContext context, final String style, final int height) {
    final BlockPos origin = DoorTestSupport.buildWall(context, FACING, WIDTH, height);
    return DoorStructurePlacer.place(
            context.getWorld(),
            DoorTestSupport.multiBlockDoorNamed(style),
            new Opening(context.getAbsolutePos(origin), FACING, WIDTH, height),
            false)
        .orElseThrow(() -> new IllegalStateException(style + " should place"));
  }

  private static List<DoorSwing> heardWhile(final BlockPos key, final Runnable action) {
    final List<DoorSwing> heard = new ArrayList<>();
    try (DoorSwingBroadcaster.Listening listening =
        DoorSwingBroadcaster.shared()
            .listen(
                swing -> {
                  if (swing.key().equals(key)) {
                    heard.add(swing);
                  }
                })) {
      action.run();
    }
    return heard;
  }

  private static List<SwingCell> cellsOf(final DoorSwing swing) {
    return swing.leaves().stream().flatMap(leaf -> leaf.cells().stream()).toList();
  }

  private static void assertSendsItsSwing(final TestContext context, final String style) {
    final ServerWorld world = context.getWorld();
    final DoorStructure door = place(context, style, HEIGHT);

    final List<DoorSwing> opening =
        heardWhile(door.origin(), () -> DoorStructureToggle.setOpen(world, door, true, null));
    context.assertTrue(opening.size() == 1, style + " should send one swing as it opens");
    context.assertTrue(
        cellsOf(opening.get(0)).stream()
            .map(SwingCell::livePos)
            .toList()
            .containsAll(door.positionsWhen(true)),
        style + " should turn every cell, each hidden where it now stands");
    context.assertTrue(
        opening.get(0).leaves().stream().allMatch(leaf -> leaf.fromDegrees() == 0.0f),
        style + " should start its swing shut");
    for (int column = 1; column < WIDTH; column++) {
      for (int row = 0; row < HEIGHT; row++) {
        context.assertTrue(
            collisionAt(world, door.posAt(column, row)).isEmpty(),
            style + " should clear its doorway the tick it opens");
      }
    }

    final List<DoorSwing> closing =
        heardWhile(door.origin(), () -> DoorStructureToggle.setOpen(world, door, false, null));
    context.assertTrue(closing.size() == 1, style + " should send one swing as it closes");
    context.assertTrue(
        closing.get(0).leaves().stream().allMatch(leaf -> leaf.toDegrees() == 0.0f),
        style + " should end its swing shut");
    for (final BlockPos doorway : door.positions()) {
      context.assertFalse(
          collisionAt(world, doorway).isEmpty(),
          style + " should block its doorway the tick it closes");
    }
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aDutchDoorSwingsOnlyTheHalfThatMoves(final TestContext context) {
    final int height = 4;
    final DoorStructure door = place(context, "dutch_door", height);

    final List<DoorSwing> heard =
        heardWhile(
            door.origin(),
            () ->
                DutchDoorToggle.moveTo(context.getWorld(), door, DutchDoorState.UPPER_OPEN, null));

    context.assertTrue(heard.size() == 1, "opening the top half should send one swing");
    final List<SwingCell> cells = cellsOf(heard.get(0));
    context.assertTrue(cells.size() == WIDTH * height / 2, "only the top half's cells should turn");
    for (final SwingCell cell : cells) {
      final int row = cell.drawnAt().getY() - door.origin().getY();
      context.assertTrue(
          DutchDoorParts.isUpper(row, height), "a bottom half cell should not turn, row " + row);
    }
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aSaloonDoorSendsItsSwingAndMovesItsCollisionAtOnce(final TestContext context) {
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

    final List<DoorSwing> swung =
        heardWhile(
            lower,
            () ->
                saloon.swingTo(
                    world, lower, world.getBlockState(lower), SaloonSwing.FORWARD, null));
    context.assertTrue(swung.size() == 1, "a saloon door should send one swing as it opens");
    final SwingLeaf leaf = swung.get(0).leaves().get(0);
    context.assertTrue(
        leaf.fromDegrees() == 0.0f && leaf.toDegrees() != 0.0f,
        "a saloon leaf should turn away from rest");
    context.assertTrue(
        cellsOf(swung.get(0)).stream()
            .map(SwingCell::livePos)
            .toList()
            .equals(List.of(lower, lower.up())),
        "both halves of a saloon door should turn where they stand");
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
