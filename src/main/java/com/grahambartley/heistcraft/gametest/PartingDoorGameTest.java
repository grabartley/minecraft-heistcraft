package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import com.grahambartley.heistcraft.structure.DoorMotion;
import com.grahambartley.heistcraft.structure.DoorStructure;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.test.CustomTestProvider;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.test.TestFunction;
import net.minecraft.util.math.BlockPos;

public final class PartingDoorGameTest implements FabricGameTest {

  private static final String TEMPLATE = PartingTestSupport.TEMPLATE;
  private static final String BATCH = "parting-doors";
  private static final int TICK_LIMIT = 120;
  private static final String CURTAIN = PartingTestSupport.CURTAIN;
  private static final List<String> STYLES = List.of(CURTAIN, PartingTestSupport.AUTOMATIC);
  private static final int MAX_WIDTH = 5;
  private static final List<Integer> HEIGHTS = List.of(2, 3);

  @CustomTestProvider
  public Collection<TestFunction> placesShutAtEverySize() {
    return DoorTestSupport.everySizeUpTo(
        BATCH,
        TEMPLATE,
        TICK_LIMIT,
        STYLES,
        MAX_WIDTH,
        HEIGHTS,
        PartingDoorGameTest::assertPlacesShut);
  }

  private static void assertPlacesShut(
      final TestContext context, final String style, final int width, final int height) {
    final DoorStructure door = PartingTestSupport.place(context, style, width, height);

    context.assertTrue(door.motion() == DoorMotion.PART, style + " should part");
    context.assertTrue(
        PartingTestSupport.isSettled(context, door, false),
        style + " should stand shut, but covers " + PartingTestSupport.coversOf(context, door));
    for (int column = 0; column < width; column++) {
      final BlockPos pos = door.posAt(column, 0);
      context.assertTrue(
          PartingTestSupport.parting(style)
                  .isMiddle(context.getWorld(), pos, context.getWorld().getBlockState(pos))
              == door.isMiddleColumn(column),
          "column "
              + column
              + " of a "
              + width
              + " wide "
              + style
              + " is wrongly taken for the middle, or missed");
    }
    context.complete();
  }

  @CustomTestProvider
  public Collection<TestFunction> partsFromTheMiddleAtEveryWidth() {
    final List<TestFunction> tests = new ArrayList<>();
    for (int width = 1; width <= MAX_WIDTH; width++) {
      final int placedWidth = width;
      tests.add(
          new TestFunction(
              BATCH,
              BATCH + ".partsfromthemiddle." + width,
              TEMPLATE,
              TICK_LIMIT,
              0L,
              true,
              context -> assertPartsFromTheMiddle(context, placedWidth)));
    }
    return tests;
  }

  private static void assertPartsFromTheMiddle(final TestContext context, final int width) {
    final DoorStructure door = PartingTestSupport.place(context, CURTAIN, width, 2);
    final int travel = PartingTestSupport.fullTravelTicks(context, door);
    PartingTestSupport.interact(context, CURTAIN, door.origin());

    context.runAtTick(
        travel + 3,
        () -> {
          context.assertTrue(
              PartingTestSupport.isSettled(context, door, true),
              "A "
                  + width
                  + " wide curtain should be parted to a band at each side, but covers "
                  + PartingTestSupport.coversOf(context, door));
          for (final BlockPos pos : door.positions()) {
            context.assertTrue(
                context
                    .getWorld()
                    .getBlockState(pos)
                    .getCollisionShape(context.getWorld(), pos, ShapeContext.absent())
                    .isEmpty(),
                "An open curtain should leave the whole doorway walkable, but " + pos + " is felt");
          }
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aCurtainPartsRatherThanSnapping(final TestContext context) {
    final DoorStructure door = PartingTestSupport.place(context, CURTAIN, 4, 2);
    final int travel = PartingTestSupport.fullTravelTicks(context, door);
    final long start = context.getWorld().getTime();
    final boolean[] parting = new boolean[1];
    PartingTestSupport.interact(context, CURTAIN, door.origin());

    context.runAtEveryTick(
        () -> {
          final int outer = DoorTestSupport.coverAt(context, door.posAt(0, 0));
          final int inner = DoorTestSupport.coverAt(context, door.posAt(1, 0));
          parting[0] |= outer == 4 && inner > 0 && inner < 4;
          if (context.getWorld().getTime() - start > travel) {
            context.assertTrue(
                parting[0],
                "Part way open, the cells by the middle should clear while the outer ones stay");
            context.complete();
          }
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aCurtainClosingOntoAMobGoesBackOpen(final TestContext context) {
    final DoorStructure door = PartingTestSupport.place(context, CURTAIN, 1, 2);
    final int travel = PartingTestSupport.fullTravelTicks(context, door);
    PartingTestSupport.interact(context, CURTAIN, door.origin());

    context.runAtTick(
        travel + 3,
        () -> {
          final ZombieEntity zombie =
              context.spawnEntity(
                  EntityType.ZOMBIE, DoorTestSupport.relative(context, door.origin()));
          zombie.setAiDisabled(true);
          PartingTestSupport.interact(context, CURTAIN, door.origin());
        });
    context.runAtTick(
        travel * 3 + 10,
        () -> {
          context.assertTrue(
              PartingTestSupport.isSettled(context, door, true),
              "A curtain closing onto a mob should part again, but covers "
                  + PartingTestSupport.coversOf(context, door));
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aLockedCurtainStaysShut(final TestContext context) {
    final DoorStructure door = PartingTestSupport.place(context, CURTAIN, 2, 2);
    LockTestSupport.fit(context, DoorTestSupport.relative(context, door.origin()), true);
    PartingTestSupport.interact(context, CURTAIN, door.origin());

    context.runAtTick(
        20,
        () -> {
          context.assertTrue(
              PartingTestSupport.isSettled(context, door, false),
              "A locked curtain should stay shut, but covers "
                  + PartingTestSupport.coversOf(context, door));
          context.complete();
        });
  }
}
