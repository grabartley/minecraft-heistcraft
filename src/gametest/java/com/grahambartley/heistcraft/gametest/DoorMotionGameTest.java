package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.animation.MotionClips;
import com.grahambartley.heistcraft.block.AnimatedLeafDoorBlock;
import com.grahambartley.heistcraft.block.VaultDoorBlock;
import com.grahambartley.heistcraft.block.entity.MovingDoorBlockEntity;
import com.grahambartley.heistcraft.block.entity.PetDoorBlockEntity;
import com.grahambartley.heistcraft.frame.Opening;
import com.grahambartley.heistcraft.hatch.ModHatches;
import com.grahambartley.heistcraft.hatch.RegisteredHatch;
import com.grahambartley.heistcraft.hatch.VaultHatchBlock;
import com.grahambartley.heistcraft.registry.DoorDefinition;
import com.grahambartley.heistcraft.registry.DoorKind;
import com.grahambartley.heistcraft.registry.ModDoors;
import com.grahambartley.heistcraft.registry.RegisteredDoor;
import com.grahambartley.heistcraft.structure.AnimatedLeafToggle;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructurePlacer;
import com.grahambartley.heistcraft.structure.DoorStructureToggle;
import com.grahambartley.heistcraft.structure.LeafBand;
import java.util.ArrayList;
import java.util.Arrays;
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
  private static final String TEMPLATE = "heistcraft:frame_pad";
  private static final Direction FACING = Direction.NORTH;
  private static final int WIDTH = 2;
  private static final int HEIGHT = 2;
  private static final int TICK_LIMIT = 200;
  private static final int MARGIN = AnimatedLeafToggle.STEP_TICKS + 2;

  @CustomTestProvider
  public Collection<TestFunction> eachKindOfSwingingDoorHoldsItsDoorwayUntilItHasTurned() {
    return Arrays.stream(DoorKind.values())
        .filter(DoorKind::swingsALeaf)
        .filter(kind -> kind != DoorKind.VAULT)
        .map(DoorMotionGameTest::firstOf)
        .map(
            definition ->
                new TestFunction(
                    BATCH,
                    "doormotiongametest." + definition.name(),
                    TEMPLATE,
                    TICK_LIMIT,
                    0L,
                    true,
                    context -> holdsTheDoorway(context, registered(definition))))
        .toList();
  }

  private static DoorDefinition firstOf(final DoorKind kind) {
    return ModDoors.DEFINITIONS.stream()
        .filter(definition -> definition.kind() == kind)
        .findFirst()
        .orElseThrow(() -> new IllegalStateException("no door of kind " + kind));
  }

  private static RegisteredDoor registered(final DoorDefinition definition) {
    return ModDoors.doors().stream()
        .filter(door -> door.definition() == definition)
        .findFirst()
        .orElseThrow(() -> new IllegalStateException(definition.name() + " is not registered"));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void aKindSwingsALeafExactlyWhenItsBlockIsAnAnimatedLeafDoor(final TestContext context) {
    for (final RegisteredDoor door : ModDoors.doors()) {
      context.assertTrue(
          door.definition().kind().swingsALeaf() == door.block() instanceof AnimatedLeafDoorBlock,
          door.name() + " should swing a leaf exactly when its block is an animated leaf door");
    }
    context.complete();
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
