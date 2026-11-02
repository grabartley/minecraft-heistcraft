package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.block.SlidingDoorBlock;
import com.grahambartley.moredoors.block.entity.SlidingDoorBlockEntity;
import com.grahambartley.moredoors.frame.Opening;
import com.grahambartley.moredoors.frame.RefusalReason;
import com.grahambartley.moredoors.gametest.lock.LockTestSupport;
import com.grahambartley.moredoors.structure.DoorMotion;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.DoorStructurePlacer;
import com.grahambartley.moredoors.structure.DoorStructureToggle;
import com.grahambartley.moredoors.structure.SlidingDoorLayout;
import com.grahambartley.moredoors.structure.SlidingPanel;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.CustomTestProvider;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.test.TestFunction;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public final class SlidingDoorGameTest implements FabricGameTest {

  private static final String TEMPLATE = SlidingTestSupport.TEMPLATE;
  private static final String BATCH = "sliding-doors";
  private static final int TICK_LIMIT = 100;
  private static final int WIDTH = 2;
  private static final int HEIGHT = 2;
  private static final int MAX_POCKETED_WIDTH = 4;
  private static final List<Integer> HEIGHTS = List.of(2, 3);
  private static final int TEN_TICKS_PER_BLOCK = 10;
  private static final int[][] OPENING_COVER = {
    {4, 4, 4}, {4, 4, 4}, {4, 4, 4}, {4, 4, 3}, {4, 4, 3}, {4, 4, 2}, {4, 4, 2}, {4, 4, 2},
    {4, 4, 1}, {4, 4, 1}, {4, 4, 0}, {4, 4, 0}, {4, 4, 0}, {4, 3, 0}, {4, 3, 0}, {4, 2, 0},
    {4, 2, 0}, {4, 2, 0}, {4, 1, 0}, {4, 1, 0}, {4, 0, 0}, {4, 0, 0}, {4, 0, 0}, {3, 0, 0},
    {3, 0, 0}, {2, 0, 0}, {2, 0, 0}, {2, 0, 0}, {1, 0, 0}, {1, 0, 0}
  };
  private static final int[][] CLOSING_COVER = {
    {2, 0, 0}, {2, 0, 0}, {3, 0, 0}, {3, 0, 0}, {3, 0, 0}, {4, 0, 0}, {4, 0, 0}, {4, 1, 0},
    {4, 1, 0}, {4, 1, 0}, {4, 2, 0}, {4, 2, 0}, {4, 3, 0}, {4, 3, 0}, {4, 3, 0}, {4, 4, 0},
    {4, 4, 0}, {4, 4, 1}, {4, 4, 1}, {4, 4, 1}, {4, 4, 2}, {4, 4, 2}, {4, 4, 3}, {4, 4, 3},
    {4, 4, 3}, {4, 4, 4}, {4, 4, 4}, {4, 4, 4}, {4, 4, 4}, {4, 4, 4}
  };

  @CustomTestProvider
  public Collection<TestFunction> placesAtEveryWidthItHasAWallFor() {
    final List<TestFunction> tests = new ArrayList<>();
    for (int width = 1; width <= MAX_POCKETED_WIDTH; width++) {
      for (final int height : HEIGHTS) {
        final int placedWidth = width;
        final int placedHeight = height;
        tests.add(
            test(
                "placesatsize." + width + "x" + height,
                context -> assertPlacesShut(context, placedWidth, placedHeight)));
      }
    }
    return tests;
  }

  @CustomTestProvider
  public Collection<TestFunction> slidesOpenAndShutAtEveryWidth() {
    final List<TestFunction> tests = new ArrayList<>();
    for (int width = 1; width <= MAX_POCKETED_WIDTH; width++) {
      final int slidWidth = width;
      tests.add(
          test(
              "slidesopenandshut." + width,
              context -> assertSlidesOpenAndShut(context, slidWidth)));
    }
    return tests;
  }

  private static void assertPlacesShut(
      final TestContext context, final int width, final int height) {
    final DoorStructure door = SlidingTestSupport.place(context, width, height);
    final SlidingDoorBlockEntity entity = SlidingTestSupport.entityOf(context, door);

    context.assertTrue(door.motion().slides(), "A shoji door should slide, got " + door.motion());
    context.assertTrue(
        entity.structure().filter(door::equals).isPresent(),
        "The block entity should know the door it draws, got " + entity.structure());
    context.assertTrue(
        SlidingTestSupport.isSettled(context, door, false), "A new door should stand shut");
    for (final BlockPos pos : door.positions()) {
      context.assertTrue(
          context.getWorld().getBlockState(pos).getBlock() instanceof SlidingDoorBlock,
          "Every cell of the doorway should be the door, but " + pos + " is not");
      final boolean controller = pos.equals(door.origin());
      context.assertTrue(
          (context.getWorld().getBlockEntity(pos) != null) == controller,
          "Only the origin should carry a block entity, but " + pos + " disagrees");
    }
    context.complete();
  }

  private static void assertSlidesOpenAndShut(final TestContext context, final int width) {
    final DoorStructure door = SlidingTestSupport.place(context, width, HEIGHT);
    final int slide = SlidingTestSupport.fullSlideTicks(door);
    SlidingTestSupport.interact(context, door.origin());

    context.runAtTick(
        slide + 1,
        () -> {
          context.assertTrue(
              SlidingTestSupport.isSettled(context, door, true),
              "The door should have slid fully open by tick " + (slide + 1));
          SlidingTestSupport.interact(context, door.origin());
        });
    context.runAtTick(
        2L * slide + 3,
        () -> {
          context.assertTrue(
              SlidingTestSupport.isSettled(context, door, false),
              "The door should have slid fully shut again");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aDoorSlidesRatherThanSnapping(TestContext context) {
    final DoorStructure door = SlidingTestSupport.place(context, 3, HEIGHT);
    final int slide = SlidingTestSupport.fullSlideTicks(door);
    SlidingTestSupport.interact(context, door.origin());

    context.assertTrue(
        !SlidingTestSupport.isSettled(context, door, true),
        "A sliding door must not be fully open the tick it is clicked");
    context.assertTrue(
        DoorTestSupport.isOpenAt(context, door.origin()),
        "The door should count as open at once, so villagers and locks see it opening");
    context.runAtTick(
        slide / 2,
        () -> {
          context.assertFalse(
              SlidingTestSupport.isSettled(context, door, true)
                  || SlidingTestSupport.isSettled(context, door, false),
              "Halfway through, the door should be neither shut nor open");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void collisionFollowsThePanelEveryTickOfTheSlide(TestContext context) {
    final DoorStructure door = SlidingTestSupport.place(context, 3, HEIGHT);
    assertCoverFollows(context, door, true, OPENING_COVER);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void collisionStaysAheadOfAClosingPanelEveryTick(TestContext context) {
    final DoorStructure door = SlidingTestSupport.place(context, 3, HEIGHT);
    SlidingTestSupport.withSliding(
        sliding -> sliding.withSlidingDoorsEnabled(false),
        () -> SlidingTestSupport.interact(context, door.origin()));
    assertCoverFollows(context, door, false, CLOSING_COVER);
  }

  private static void assertCoverFollows(
      final TestContext context,
      final DoorStructure door,
      final boolean open,
      final int[][] table) {
    final long[] clicked = new long[1];
    SlidingTestSupport.withSliding(
        sliding ->
            sliding.withSlidingDoorsEnabled(true).withSlideTicksPerBlock(TEN_TICKS_PER_BLOCK),
        () -> {
          clicked[0] = context.getWorld().getTime();
          SlidingTestSupport.interact(context, door.origin());
        });
    context.assertTrue(
        DoorTestSupport.isOpenAt(context, door.origin()) == open,
        "The click should have set the door " + (open ? "opening" : "closing"));

    context.runAtEveryTick(
        () -> {
          final int elapsed = (int) (context.getWorld().getTime() - clicked[0]);
          final int[] expected = table[Math.min(elapsed, table.length - 1)];
          for (int column = 0; column < door.width(); column++) {
            for (int row = 0; row < door.height(); row++) {
              final int felt = DoorTestSupport.coverAt(context, door.posAt(column, row));
              context.assertTrue(
                  felt == expected[column],
                  elapsed
                      + " ticks into the slide, column "
                      + column
                      + " should be "
                      + expected[column]
                      + " quarters covered but is "
                      + felt);
            }
          }
          if (elapsed >= table.length) {
            context.complete();
          }
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aCopiedBlockEntityDrawsNothingRatherThanASecondPanel(TestContext context) {
    final DoorStructure door = SlidingTestSupport.place(context, 3, HEIGHT);
    final SlidingDoorBlockEntity entity = SlidingTestSupport.entityOf(context, door);
    SlidingTestSupport.interact(context, door.origin());

    context.runAtTick(
        5,
        () -> {
          final ServerWorld world = context.getWorld();
          final BlockPos elsewhere = door.origin().up(DoorTestSupport.WALL_HEIGHT);
          final SlidingDoorBlockEntity copy =
              new SlidingDoorBlockEntity(elsewhere, world.getBlockState(door.origin()));
          copy.read(
              entity.toInitialChunkDataNbt(world.getRegistryManager()), world.getRegistryManager());

          context.assertTrue(
              copy.structure().isEmpty(), "A copy away from its door should know no door to draw");
          context.assertTrue(
              copy.offsetAt(world.getTime()) == 0.0, "A copy away from its door should not slide");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aClosingDoorGoesBackOpenForSomeoneInTheWay(TestContext context) {
    final DoorStructure door = SlidingTestSupport.place(context, WIDTH, HEIGHT);
    final int slide = SlidingTestSupport.fullSlideTicks(door);
    final BlockPos farCell = door.posAt(door.width() - 1, 0);
    SlidingTestSupport.interact(context, door.origin());

    context.runAtTick(
        slide + 1,
        () -> {
          final ArmorStandEntity standing =
              context.spawnEntity(
                  EntityType.ARMOR_STAND,
                  Vec3d.ofBottomCenter(DoorTestSupport.relative(context, farCell)));
          SlidingTestSupport.interact(context, door.origin());
          context.runAtTick(
              3L * slide + 4,
              () -> {
                context.assertTrue(
                    SlidingTestSupport.isSettled(context, door, true),
                    "The door should have gone back to fully open rather than close on someone, "
                        + "but its cells cover "
                        + SlidingTestSupport.coversOf(context, door)
                        + " with the stand at "
                        + standing.getPos()
                        + " and the far cell at "
                        + farCell);
                context.assertTrue(
                    standing.isAlive()
                        && Vec3d.ofBottomCenter(farCell).distanceTo(standing.getPos()) < 0.01,
                    "The one in the way should be neither hurt nor moved, but is at "
                        + standing.getPos());
                context.complete();
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aDoorThatWentBackOpenClosesOnTheNextClickOnceClear(TestContext context) {
    final DoorStructure door = SlidingTestSupport.place(context, WIDTH, HEIGHT);
    final int slide = SlidingTestSupport.fullSlideTicks(door);
    final BlockPos farCell = door.posAt(door.width() - 1, 0);
    SlidingTestSupport.interact(context, door.origin());

    context.runAtTick(
        slide + 1,
        () -> {
          final ArmorStandEntity standing =
              context.spawnEntity(
                  EntityType.ARMOR_STAND,
                  Vec3d.ofBottomCenter(DoorTestSupport.relative(context, farCell)));
          SlidingTestSupport.interact(context, door.origin());
          context.runAtTick(
              2L * slide + 4,
              () -> {
                standing.discard();
                SlidingTestSupport.interact(context, door.origin());
              });
          context.runAtTick(
              3L * slide + 6,
              () -> {
                context.assertTrue(
                    SlidingTestSupport.isSettled(context, door, false),
                    "With the way clear, the next click should shut the door");
                context.complete();
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void rapidClickingNeverLeavesTheDoorDisagreeingWithItself(TestContext context) {
    final DoorStructure door = SlidingTestSupport.place(context, 3, HEIGHT);
    final SlidingDoorBlockEntity entity = SlidingTestSupport.entityOf(context, door);
    final int slide = SlidingTestSupport.fullSlideTicks(door);
    final int clicks = 7;
    for (int click = 0; click < clicks; click++) {
      context.runAtTick(click + 1L, () -> SlidingTestSupport.interact(context, door.origin()));
    }

    context.runAtTick(
        clicks + slide + 2L,
        () -> {
          final boolean open = DoorTestSupport.isOpenAt(context, door.origin());
          context.assertTrue(open, "An odd number of clicks should leave the door open");
          context.assertTrue(
              entity.motion().open() == open
                  && entity.motion().settledAt(context.getWorld().getTime()),
              "The animation should have arrived where the door says it is, got "
                  + entity.motion());
          context.assertTrue(
              SlidingTestSupport.isSettled(context, door, open),
              "Every cell should agree with the door's state");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aPlayerJoiningMidSlideSeesThePanelWhereItIs(TestContext context) {
    final DoorStructure door = SlidingTestSupport.place(context, 3, HEIGHT);
    final SlidingDoorBlockEntity entity = SlidingTestSupport.entityOf(context, door);
    final int slide = SlidingTestSupport.fullSlideTicks(door);
    SlidingTestSupport.interact(context, door.origin());

    context.runAtTick(
        slide / 2,
        () -> {
          final ServerWorld world = context.getWorld();
          final NbtCompound sent = entity.toInitialChunkDataNbt(world.getRegistryManager());
          final SlidingDoorBlockEntity joined =
              new SlidingDoorBlockEntity(door.origin(), world.getBlockState(door.origin()));
          joined.read(sent, world.getRegistryManager());
          final double now = world.getTime();
          final double offset = joined.offsetAt(now);

          context.assertTrue(
              offset > 0.0 && offset < new SlidingPanel(door.width()).travel(),
              "A joining player should see the panel part way across, got " + offset);
          context.assertTrue(
              Math.abs(offset - entity.offsetAt(now)) < 1.0e-9
                  && joined.structure().equals(entity.structure()),
              "A joining player should see exactly what everyone else sees");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void redstoneSlidesTheDoorOpenAndShut(TestContext context) {
    final DoorStructure door = SlidingTestSupport.place(context, WIDTH, HEIGHT);
    final int slide = SlidingTestSupport.fullSlideTicks(door);
    final BlockPos beside = door.posAt(0, 0).offset(SlidingTestSupport.FACING.getOpposite());
    context
        .getWorld()
        .setBlockState(beside, Blocks.REDSTONE_BLOCK.getDefaultState(), Block.NOTIFY_ALL);

    context.runAtTick(
        slide + 2,
        () -> {
          context.assertTrue(
              SlidingTestSupport.isSettled(context, door, true),
              "Power should slide the door open");
          context.getWorld().setBlockState(beside, Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL);
        });
    context.runAtTick(
        2L * slide + 4,
        () -> {
          context.assertTrue(
              SlidingTestSupport.isSettled(context, door, false),
              "Cutting the power should slide the door shut");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aVillagerOpeningOneCellSlidesTheWholeDoor(TestContext context) {
    final DoorStructure door = SlidingTestSupport.place(context, WIDTH, HEIGHT);
    final int slide = SlidingTestSupport.fullSlideTicks(door);
    final BlockPos cell = door.posAt(1, 1);
    final BlockState state = context.getWorld().getBlockState(cell);

    ((DoorBlock) state.getBlock()).setOpen(null, context.getWorld(), state, cell, true);

    context.runAtTick(
        slide + 1,
        () -> {
          context.assertTrue(
              SlidingTestSupport.isSettled(context, door, true),
              "Opening any cell the vanilla way should slide the whole door open");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aLockedSlidingDoorStaysShut(TestContext context) {
    final DoorStructure door = SlidingTestSupport.place(context, WIDTH, HEIGHT);
    LockTestSupport.fit(context, DoorTestSupport.relative(context, door.origin()), true);

    final ActionResult result = SlidingTestSupport.interact(context, door.origin());

    context.assertTrue(
        result != ActionResult.SUCCESS, "A locked door should not open, got " + result);
    context.assertTrue(
        SlidingTestSupport.isSettled(context, door, false), "A locked door should stay shut");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void breakingAnyCellRemovesTheWholeDoorAndDropsOne(TestContext context) {
    final DoorStructure door = SlidingTestSupport.place(context, 3, HEIGHT);
    final ServerWorld world = context.getWorld();

    world.breakBlock(door.posAt(2, 1), true, DoorTestSupport.survivalPlayer(context));

    context.runAtTick(
        2,
        () -> {
          for (final BlockPos pos : door.positions()) {
            context.assertTrue(world.getBlockState(pos).isAir(), pos + " should be cleared");
          }
          context.assertTrue(
              world.getBlockEntity(door.origin()) == null,
              "The block entity should go with the door");
          int dropped = 0;
          for (final ItemEntity item :
              world.getEntitiesByClass(
                  ItemEntity.class,
                  new Box(door.origin()).expand(6.0),
                  found -> found.getStack().isOf(SlidingTestSupport.shoji().asItem()))) {
            dropped += item.getStack().getCount();
          }
          context.assertTrue(dropped == 1, "Exactly one door should drop, got " + dropped);
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void theItemRefusesADoorwayWithNoWallToSlideInto(TestContext context) {
    DoorTestSupport.buildSolidWall(context, SlidingTestSupport.FACING);
    final Direction across = Direction.EAST;
    final BlockPos origin = DoorTestSupport.WALL_CENTRE;
    DoorTestSupport.carve(context, origin, SlidingTestSupport.FACING, WIDTH, HEIGHT);
    DoorTestSupport.carve(context, origin.offset(across, -2), SlidingTestSupport.FACING, 1, HEIGHT);
    DoorTestSupport.carve(
        context, origin.offset(across, WIDTH + 1), SlidingTestSupport.FACING, 1, HEIGHT);
    final Opening opening =
        new Opening(context.getAbsolutePos(origin), SlidingTestSupport.FACING, WIDTH, HEIGHT);

    final ActionResult placed =
        DoorTestSupport.placeDoorItem(
            context,
            new ItemStack(SlidingTestSupport.shoji()),
            opening.origin(),
            SlidingTestSupport.FACING);

    context.assertTrue(placed == ActionResult.FAIL, "Placement should be refused, got " + placed);
    context.assertTrue(
        context.getWorld().getBlockState(opening.origin()).isAir(), "Nothing should be placed");
    context.assertTrue(
        DoorStructurePlacer.refusalFor(
                context.getWorld(),
                SlidingDoorLayout.plan(context.getWorld(), opening, opening.origin()))
            .filter(RefusalReason.NO_WALL_TO_SLIDE_INTO::equals)
            .isPresent(),
        "The refusal should say there is no wall to slide into");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aGlassWallIsNoPocketToSlideInto(TestContext context) {
    final BlockPos origin = SlidingTestSupport.buildPocketedWall(context, WIDTH, HEIGHT);
    final Direction across = Direction.EAST;
    for (int depth = 1; depth <= WIDTH; depth++) {
      for (int row = 0; row < HEIGHT; row++) {
        context.setBlockState(origin.offset(across, -depth).up(row), Blocks.GLASS);
        context.setBlockState(origin.offset(across, WIDTH - 1 + depth).up(row), Blocks.GLASS);
      }
    }
    final Opening opening =
        new Opening(context.getAbsolutePos(origin), SlidingTestSupport.FACING, WIDTH, HEIGHT);

    context.assertFalse(
        SlidingDoorLayout.hasWallFor(
            context.getWorld(),
            SlidingDoorLayout.plan(context.getWorld(), opening, opening.origin())),
        "Glass would show the panel through it, so it is no wall to slide into");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void theItemPicksTheSideThatHasAWall(TestContext context) {
    DoorTestSupport.buildSolidWall(context, SlidingTestSupport.FACING);
    final Direction across = Direction.EAST;
    final BlockPos origin = DoorTestSupport.WALL_CENTRE;
    DoorTestSupport.carve(context, origin, SlidingTestSupport.FACING, WIDTH, HEIGHT);
    DoorTestSupport.carve(context, origin.offset(across, -2), SlidingTestSupport.FACING, 1, HEIGHT);
    final BlockPos clicked = context.getAbsolutePos(origin);

    final ActionResult placed =
        DoorTestSupport.placeDoorItem(
            context, new ItemStack(SlidingTestSupport.shoji()), clicked, SlidingTestSupport.FACING);

    context.assertTrue(placed == ActionResult.SUCCESS, "Placement should succeed, got " + placed);
    context.assertTrue(
        context.getWorld().getBlockEntity(clicked) instanceof SlidingDoorBlockEntity entity
            && entity.structure().map(DoorStructure::motion).orElse(DoorMotion.SWING)
                == DoorMotion.SLIDE_TOWARD_LAST,
        "Clicked beside a thin jamb, the door should slide the other way, into the wall");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void withSlidingOffAPlacedDoorMovesAtOnce(TestContext context) {
    final DoorStructure door = SlidingTestSupport.place(context, 3, HEIGHT);

    SlidingTestSupport.withSliding(
        sliding -> sliding.withSlidingDoorsEnabled(false),
        () -> {
          DoorStructureToggle.setOpen(context.getWorld(), door, true, null);
          context.assertTrue(
              SlidingTestSupport.isSettled(context, door, true),
              "With sliding off, a placed door should open at once rather than stick");
          DoorStructureToggle.setOpen(context.getWorld(), door, false, null);
          context.assertTrue(
              SlidingTestSupport.isSettled(context, door, false),
              "With sliding off, a placed door should shut at once");
        });
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void withSlidingOffTheItemRefusesToPlace(TestContext context) {
    final BlockPos origin = SlidingTestSupport.buildPocketedWall(context, WIDTH, HEIGHT);
    final BlockPos clicked = context.getAbsolutePos(origin);

    SlidingTestSupport.withSliding(
        sliding -> sliding.withSlidingDoorsEnabled(false),
        () -> {
          final ActionResult placed =
              DoorTestSupport.placeDoorItem(
                  context,
                  new ItemStack(SlidingTestSupport.shoji()),
                  clicked,
                  SlidingTestSupport.FACING);
          context.assertTrue(
              placed == ActionResult.FAIL, "Placement should be refused, got " + placed);
          context.assertTrue(
              context.getWorld().getBlockState(clicked).isAir(), "Nothing should be placed");
        });
    context.complete();
  }

  private TestFunction test(final String name, final Consumer<TestContext> body) {
    return new TestFunction(BATCH, BATCH + "." + name, TEMPLATE, TICK_LIMIT, 0L, true, body);
  }
}
