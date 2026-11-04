package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.block.AnimatedLeafDoor;
import com.grahambartley.moredoors.block.DrawbridgeDoorBlock;
import com.grahambartley.moredoors.frame.Opening;
import com.grahambartley.moredoors.gametest.lock.LockTestSupport;
import com.grahambartley.moredoors.structure.DoorMotion;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.DoorStructurePlacer;
import com.grahambartley.moredoors.structure.DoorStructureToggle;
import com.grahambartley.moredoors.structure.DoorTravelTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.fluid.Fluids;
import net.minecraft.test.CustomTestProvider;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.test.TestFunction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public final class DrawbridgeDoorGameTest implements FabricGameTest {

  private static final String TEMPLATE = LockTestSupport.FRAME_TEMPLATE;
  private static final String BATCH = "drawbridges";
  private static final int TICK_LIMIT = 200;
  private static final String STYLE = "drawbridge_door";
  private static final Direction FACING = Direction.NORTH;
  private static final int LARGEST = 3;
  private static final int SETTLED = DoorTravelTime.heavyTicks(LARGEST, LARGEST) + 5;

  private static DrawbridgeDoorBlock drawbridge() {
    return (DrawbridgeDoorBlock) DoorTestSupport.doorNamed(STYLE);
  }

  private static DoorStructure place(final TestContext context, final int width, final int height) {
    final BlockPos origin = DoorTestSupport.buildWall(context, FACING, width, height);
    final Opening opening = new Opening(context.getAbsolutePos(origin), FACING, width, height);
    return DoorStructurePlacer.place(
            context.getWorld(),
            drawbridge(),
            drawbridge().planStructure(context.getWorld(), opening, true, opening.origin()))
        .orElseThrow(() -> new IllegalStateException("the drawbridge should place"));
  }

  private static boolean lower(final TestContext context, final DoorStructure door) {
    return DoorStructureToggle.setOpen(context.getWorld(), door, true, null);
  }

  private static boolean raise(final TestContext context, final DoorStructure door) {
    return DoorStructureToggle.setOpen(context.getWorld(), door, false, null);
  }

  private static void digMoat(final TestContext context, final DoorStructure door) {
    for (final BlockPos deck : door.swingOnlyPositions()) {
      context.setBlockState(DoorTestSupport.relative(context, deck.down()), Blocks.AIR);
    }
  }

  private static boolean isLoweredFlat(final TestContext context, final DoorStructure door) {
    for (int column = 0; column < door.width(); column++) {
      for (int row = 0; row < door.height(); row++) {
        final BlockPos deck = door.openPosAt(column, row);
        final BlockState state = context.getWorld().getBlockState(deck);
        if (!(state.getBlock() instanceof DrawbridgeDoorBlock)
            || state.get(AnimatedLeafDoor.MOVING)
            || Math.abs(
                    state.getCollisionShape(context.getWorld(), deck).getMax(Direction.Axis.Y)
                        - DrawbridgeDoorBlock.THICKNESS)
                > 1.0e-6) {
          return false;
        }
        if (row > 0
            && context.getWorld().getBlockState(door.posAt(column, row)).getBlock()
                instanceof DrawbridgeDoorBlock) {
          return false;
        }
      }
    }
    return true;
  }

  @CustomTestProvider
  public Collection<TestFunction> lowersAtEverySize() {
    final List<TestFunction> tests = new ArrayList<>();
    for (int width = 1; width <= LARGEST; width++) {
      for (int height = 2; height <= LARGEST; height++) {
        final int placedWidth = width;
        final int placedHeight = height;
        tests.add(
            new TestFunction(
                BATCH,
                BATCH + ".lowers." + width + "x" + height,
                TEMPLATE,
                TICK_LIMIT,
                0L,
                true,
                context -> assertLowersFlat(context, placedWidth, placedHeight)));
      }
    }
    return tests;
  }

  private static void assertLowersFlat(
      final TestContext context, final int width, final int height) {
    final DoorStructure door = place(context, width, height);
    context.assertTrue(door.motion() == DoorMotion.LOWER, "a drawbridge should lower");
    context.assertTrue(door.leftLeafWidth() == width, "a drawbridge should never split");
    context.assertTrue(lower(context, door), "the drawbridge should start to lower");
    context.runAtTick(
        SETTLED,
        () -> {
          context.assertTrue(
              isLoweredFlat(context, door),
              "a " + width + "x" + height + " drawbridge should lie flat as long as it is tall");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aLargerDrawbridgeTakesAsLongAsItsSizeSays(final TestContext context) {
    final DoorStructure door = place(context, LARGEST, LARGEST);
    final int travel = DoorTravelTime.heavyTicks(LARGEST, LARGEST);
    lower(context, door);

    context.runAtTick(
        travel - 2,
        () ->
            context.assertTrue(
                context.getWorld().getBlockState(door.origin()).get(AnimatedLeafDoor.MOVING),
                "a " + LARGEST + "x" + LARGEST + " drawbridge should still be lowering"));
    context.runAtTick(
        travel + 2,
        () -> {
          context.assertTrue(
              isLoweredFlat(context, door), "the drawbridge should have landed by now");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void itLowersIntoWaterAndLeavesTheWaterWhenItRises(final TestContext context) {
    final DoorStructure door = place(context, 1, 3);
    for (final BlockPos deck : door.swingOnlyPositions()) {
      context.setBlockState(DoorTestSupport.relative(context, deck), Blocks.WATER);
    }
    lower(context, door);

    context.runAtTick(
        SETTLED,
        () -> {
          context.assertTrue(
              isLoweredFlat(context, door), "the drawbridge should lower over water");
          for (final BlockPos deck : door.swingOnlyPositions()) {
            context.assertTrue(
                context.getWorld().getBlockState(deck).get(DrawbridgeDoorBlock.WATERLOGGED),
                "a deck lowered into still water should be waterlogged at " + deck);
          }
          raise(context, door);
        });
    context.runAtTick(
        2 * SETTLED,
        () -> {
          for (final BlockPos deck : door.swingOnlyPositions()) {
            context.assertTrue(
                context.getWorld().getFluidState(deck).isOf(Fluids.WATER)
                    && context.getWorld().getFluidState(deck).isStill(),
                "the water should still be there once the drawbridge rises, at " + deck);
          }
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void itRefusesToLowerOntoABlockAndLeavesTheBlock(final TestContext context) {
    final DoorStructure door = place(context, 1, 3);
    final BlockPos blocked = door.openPosAt(0, 2);
    context.setBlockState(DoorTestSupport.relative(context, blocked), Blocks.SHORT_GRASS);

    context.assertFalse(lower(context, door), "a drawbridge should not lower onto a block");
    context.assertTrue(
        context.getWorld().getBlockState(blocked).isOf(Blocks.SHORT_GRASS),
        "the block in the way should be left alone");
    context.assertTrue(
        context.getWorld().getBlockState(door.posAt(0, 2)).getBlock()
            instanceof DrawbridgeDoorBlock,
        "the drawbridge should stay raised");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void somethingCanStandOnTheDeckOverAMoat(final TestContext context) {
    final DoorStructure door = place(context, 1, 3);
    digMoat(context, door);
    lower(context, door);

    context.runAtTick(
        SETTLED,
        () -> {
          final Vec3d deckTop =
              Vec3d.ofBottomCenter(door.openPosAt(0, 2)).add(0, DrawbridgeDoorBlock.THICKNESS, 0);
          final ArmorStandEntity stand =
              context.spawnEntity(EntityType.ARMOR_STAND, context.getRelative(deckTop));
          context.runAtTick(
              SETTLED + 20,
              () -> {
                context.assertTrue(
                    Math.abs(stand.getY() - deckTop.y) < 0.05,
                    "something standing on the deck over a moat should stay up, but is at "
                        + stand.getY());
                context.complete();
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void risingLeavesWhatStoodOnTheDeckToFall(final TestContext context) {
    final DoorStructure door = place(context, 1, 3);
    digMoat(context, door);
    lower(context, door);

    context.runAtTick(
        SETTLED,
        () -> {
          final Vec3d deckTop =
              Vec3d.ofBottomCenter(door.openPosAt(0, 2)).add(0, DrawbridgeDoorBlock.THICKNESS, 0);
          final ArmorStandEntity stand =
              context.spawnEntity(EntityType.ARMOR_STAND, context.getRelative(deckTop));
          context.runAtTick(
              SETTLED + 5,
              () ->
                  context.assertTrue(
                      raise(context, door), "a stand on the deck should not stop it rising"));
          context.runAtTick(
              2 * SETTLED + 10,
              () -> {
                context.assertTrue(
                    stand.getY() < deckTop.y - 0.5,
                    "with the deck gone the stand should fall, but is at " + stand.getY());
                context.assertTrue(
                    Math.abs(stand.getX() - deckTop.x) < 0.05
                        && Math.abs(stand.getZ() - deckTop.z) < 0.05,
                    "the drawbridge should not carry or push the stand");
                context.complete();
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void itWillNotRiseOnSomeoneInTheDoorway(final TestContext context) {
    final DoorStructure door = place(context, 1, 3);
    lower(context, door);

    context.runAtTick(
        SETTLED,
        () -> {
          final ZombieEntity zombie =
              context.spawnEntity(
                  EntityType.ZOMBIE,
                  DoorTestSupport.relative(context, door.posAt(0, 0))
                      .toBottomCenterPos()
                      .add(0, 0.2, 0));
          zombie.setAiDisabled(true);
          context.assertFalse(raise(context, door), "it should not rise on someone in the doorway");
          context.assertTrue(isLoweredFlat(context, door), "it should stay lowered");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void breakingTheDeckReturnsOneDrawbridge(final TestContext context) {
    final DoorStructure door = place(context, 2, 2);
    lower(context, door);

    context.runAtTick(
        SETTLED,
        () -> {
          final BlockPos deck = door.openPosAt(1, 1);
          drawbridge()
              .onBreak(
                  context.getWorld(),
                  deck,
                  context.getWorld().getBlockState(deck),
                  DoorTestSupport.survivalPlayer(context));
          final List<ItemEntity> drops =
              context
                  .getWorld()
                  .getEntitiesByClass(
                      ItemEntity.class, new Box(door.origin()).expand(4), item -> true);
          context.assertEquals(1, drops.size(), "breaking the deck should drop exactly one item");
          context.assertTrue(
              drops.get(0).getStack().isOf(drawbridge().asItem())
                  && drops.get(0).getStack().getCount() == 1,
              "the drop should be one drawbridge");
          for (final BlockPos pos : door.reservedPositions()) {
            context.assertFalse(
                context.getWorld().getBlockState(pos).getBlock() instanceof DrawbridgeDoorBlock,
                "every part should go, but " + pos + " is left");
          }
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aLockedDrawbridgeStaysAsItIs(final TestContext context) {
    final DoorStructure raised = place(context, 1, 2);
    LockTestSupport.fit(context, DoorTestSupport.relative(context, raised.origin()), true);

    context.assertFalse(lower(context, raised), "a locked drawbridge should stay raised");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aLockedLoweredDrawbridgeStaysLowered(final TestContext context) {
    final DoorStructure door = place(context, 1, 2);
    lower(context, door);

    context.runAtTick(
        SETTLED,
        () -> {
          LockTestSupport.fit(context, DoorTestSupport.relative(context, door.origin()), true);
          context.assertFalse(raise(context, door), "a locked drawbridge should stay lowered");
          context.assertTrue(isLoweredFlat(context, door), "it should still lie flat");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void itWillNotRiseIntoABlockInTheDoorway(final TestContext context) {
    final DoorStructure door = place(context, 1, 3);
    lower(context, door);

    context.runAtTick(
        SETTLED,
        () -> {
          final BlockPos blocked = door.posAt(0, 1);
          context.setBlockState(DoorTestSupport.relative(context, blocked), Blocks.STONE);
          context.assertFalse(raise(context, door), "it should not rise into a block");
          context.assertTrue(
              context.getWorld().getBlockState(blocked).isOf(Blocks.STONE),
              "the block in the doorway should be left alone");
          context.assertTrue(isLoweredFlat(context, door), "it should stay lowered");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void itWillNotRiseIntoWaterInTheDoorway(final TestContext context) {
    final DoorStructure door = place(context, 1, 3);
    lower(context, door);

    context.runAtTick(
        SETTLED,
        () -> {
          final BlockPos flooded = door.posAt(0, 1);
          context.setBlockState(DoorTestSupport.relative(context, flooded), Blocks.WATER);
          context.assertFalse(raise(context, door), "it should not rise into water");
          context.assertTrue(
              context.getWorld().getBlockState(flooded).isOf(Blocks.WATER),
              "the water in the doorway should be left alone");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void breakingAWaterloggedDeckLeavesTheWater(final TestContext context) {
    final DoorStructure door = place(context, 1, 3);
    for (final BlockPos deck : door.swingOnlyPositions()) {
      context.setBlockState(DoorTestSupport.relative(context, deck), Blocks.WATER);
    }
    lower(context, door);

    context.runAtTick(
        SETTLED,
        () -> {
          final BlockPos deck = door.openPosAt(0, 2);
          drawbridge()
              .onBreak(
                  context.getWorld(),
                  deck,
                  context.getWorld().getBlockState(deck),
                  DoorTestSupport.survivalPlayer(context));
          for (final BlockPos pos : door.swingOnlyPositions()) {
            context.assertTrue(
                context.getWorld().getBlockState(pos).isOf(Blocks.WATER)
                    && context.getWorld().getFluidState(pos).isStill(),
                "breaking the deck should leave the still water at " + pos);
          }
          context.complete();
        });
  }
}
