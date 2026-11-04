package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.animation.MotionClips;
import com.grahambartley.moredoors.block.AnimatedLeafDoorBlock;
import com.grahambartley.moredoors.block.VaultDoorBlock;
import com.grahambartley.moredoors.block.entity.MovingDoorBlockEntity;
import com.grahambartley.moredoors.block.entity.PetDoorBlockEntity;
import com.grahambartley.moredoors.frame.Opening;
import com.grahambartley.moredoors.hatch.ModHatches;
import com.grahambartley.moredoors.hatch.RegisteredHatch;
import com.grahambartley.moredoors.hatch.VaultHatchBlock;
import com.grahambartley.moredoors.registry.ModDoors;
import com.grahambartley.moredoors.registry.RegisteredDoor;
import com.grahambartley.moredoors.structure.AnimatedLeafToggle;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.DoorStructurePlacer;
import com.grahambartley.moredoors.structure.DoorStructureToggle;
import com.grahambartley.moredoors.structure.LeafBand;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Block;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.CustomTestProvider;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.test.TestFunction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class DoorMotionGameTest implements FabricGameTest {

  private static final String BATCH = "door-motion";
  private static final String TEMPLATE = "more-doors:frame_pad";
  private static final Direction FACING = Direction.NORTH;
  private static final int WIDTH = 2;
  private static final int HEIGHT = 2;
  private static final int TICK_LIMIT = 200;
  private static final int MARGIN = AnimatedLeafToggle.STEP_TICKS + 2;

  @CustomTestProvider
  public Collection<TestFunction> everySwingingDoorHoldsItsDoorwayUntilItHasTurned() {
    return ModDoors.doors().stream()
        .filter(door -> door.block() instanceof AnimatedLeafDoorBlock)
        .filter(door -> !(door.block() instanceof VaultDoorBlock))
        .map(
            door ->
                new TestFunction(
                    BATCH,
                    "doormotiongametest." + door.name(),
                    TEMPLATE,
                    TICK_LIMIT,
                    0L,
                    true,
                    context -> holdsTheDoorway(context, door)))
        .toList();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void everyMovingPartHasAClip(final TestContext context) {
    final List<Block> moving = new ArrayList<>();
    ModDoors.doors().stream()
        .map(RegisteredDoor::block)
        .filter(block -> !(block instanceof VaultDoorBlock))
        .forEach(moving::add);
    ModHatches.hatches().stream()
        .map(RegisteredHatch::block)
        .filter(block -> !(block instanceof VaultHatchBlock))
        .forEach(moving::add);
    for (final Block block : moving) {
      context.assertTrue(
          MotionClips.of(block).seconds() > 0.0f, Registries.BLOCK.getId(block) + " has no clip");
    }
    context.assertTrue(
        MotionClips.named(PetDoorBlockEntity.FLAP_CLIP).seconds() > 0.0f, "the flap has no clip");
    context.complete();
  }

  private static void holdsTheDoorway(final TestContext context, final RegisteredDoor door) {
    final AnimatedLeafDoorBlock block = (AnimatedLeafDoorBlock) door.block();
    final ServerWorld world = context.getWorld();
    final Opening opening =
        new Opening(
            context.getAbsolutePos(DoorTestSupport.buildWall(context, FACING, WIDTH, HEIGHT)),
            FACING,
            WIDTH,
            HEIGHT);
    final DoorStructure structure =
        DoorStructurePlacer.place(
                world, block, block.planStructure(world, opening, false, opening.origin()))
            .orElseThrow(() -> new IllegalStateException(door.name() + " should place"));
    context.assertTrue(
        world.getBlockEntity(structure.origin()) instanceof MovingDoorBlockEntity entity
            && entity.structure().isPresent(),
        door.name() + " should hand its block entity the door it draws");
    final BlockPos latch = structure.posAt(WIDTH - 1, HEIGHT - 1);
    final int turning = block.swingTicksIn(world, structure, LeafBand.whole(structure));
    context.assertTrue(
        DoorStructureToggle.setOpen(world, structure, true, null), door.name() + " should open");
    context.runAtTick(
        1,
        () ->
            context.assertTrue(
                blocks(world, latch), door.name() + " should hold its doorway while it turns"));
    context.runAtTick(
        turning + MARGIN,
        () -> {
          context.assertFalse(
              blocks(world, latch), door.name() + " should free its doorway once open");
          context.assertTrue(
              DoorStructureToggle.setOpen(world, structure, false, null),
              door.name() + " should close");
        });
    context.runAtTick(
        turning + MARGIN + 1,
        () ->
            context.assertTrue(
                blocks(world, latch), door.name() + " should hold its doorway as it shuts"));
    context.runAtTick(
        2 * (turning + MARGIN) + 1,
        () -> {
          context.assertTrue(blocks(world, latch), door.name() + " should stay shut");
          context.complete();
        });
  }

  private static boolean blocks(final ServerWorld world, final BlockPos pos) {
    return !world.getBlockState(pos).getCollisionShape(world, pos).isEmpty();
  }
}
