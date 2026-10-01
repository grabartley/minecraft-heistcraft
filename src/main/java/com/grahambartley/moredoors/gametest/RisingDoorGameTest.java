package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.block.RisingDoorBlock;
import com.grahambartley.moredoors.block.entity.SlidingDoorBlockEntity;
import com.grahambartley.moredoors.structure.DoorMotion;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.SlidingPanel;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.test.CustomTestProvider;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.test.TestFunction;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

public final class RisingDoorGameTest implements FabricGameTest {

  private static final String TEMPLATE = RisingTestSupport.TEMPLATE;
  private static final String BATCH = "rising-doors";
  private static final int TICK_LIMIT = 160;
  private static final String SHUTTER = RisingTestSupport.ROLLER_SHUTTER;
  private static final String PORTCULLIS = RisingTestSupport.PORTCULLIS;
  private static final List<String> STYLES = List.of(PORTCULLIS, SHUTTER);
  private static final int MAX_WIDTH = 3;
  private static final List<Integer> HEIGHTS = List.of(2, 3);

  @CustomTestProvider
  public Collection<TestFunction> placesShutAtEverySize() {
    final List<TestFunction> tests = new ArrayList<>();
    for (final String style : STYLES) {
      for (int width = 1; width <= MAX_WIDTH; width++) {
        for (final int height : HEIGHTS) {
          final int placedWidth = width;
          final int placedHeight = height;
          tests.add(
              new TestFunction(
                  BATCH,
                  BATCH + ".placesatsize." + style + "." + width + "x" + height,
                  TEMPLATE,
                  TICK_LIMIT,
                  0L,
                  true,
                  context -> assertPlacesShut(context, style, placedWidth, placedHeight)));
        }
      }
    }
    return tests;
  }

  private static void assertPlacesShut(
      final TestContext context, final String style, final int width, final int height) {
    final DoorStructure door = RisingTestSupport.place(context, style, width, height);

    context.assertTrue(
        door.motion() == DoorMotion.RISE, style + " should rise, got " + door.motion());
    context.assertTrue(
        door.leftLeafWidth() == width, style + " should never split, got " + door.leftLeafWidth());
    context.assertTrue(
        RisingTestSupport.isSettled(context, door, false),
        style + " should stand shut, but covers " + RisingTestSupport.coversOf(context, door));
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aShutterRisesRatherThanSnapping(TestContext context) {
    final DoorStructure door = RisingTestSupport.place(context, SHUTTER, 1, 2);
    RisingTestSupport.interact(context, SHUTTER, door.origin());

    context.runAtTick(
        8,
        () -> {
          final int bottom = RisingTestSupport.coverAt(context, door.posAt(0, 0));
          final int top = RisingTestSupport.coverAt(context, door.posAt(0, 1));
          context.assertTrue(
              RisingTestSupport.isOpen(context, door.origin()),
              "The door should count as open as soon as it starts to rise");
          context.assertTrue(
              bottom > 0 && bottom < RisingTestSupport.SHUT_COVER,
              "Part way up, the bottom cell should be partly clear, got " + bottom);
          context.assertTrue(
              top == RisingTestSupport.SHUT_COVER,
              "Part way up, the top cell should still be covered, got " + top);
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anOpenDoorHasNoCollisionAndLeavesTheFullHeightWalkable(TestContext context) {
    final DoorStructure door = RisingTestSupport.place(context, SHUTTER, 2, 3);
    final int rise = RisingTestSupport.fullRiseTicks(door);
    RisingTestSupport.interact(context, SHUTTER, door.origin());

    context.runAtTick(
        rise + 2,
        () -> {
          context.assertTrue(
              RisingTestSupport.isSettled(context, door, true),
              "The door should be fully up, but covers "
                  + RisingTestSupport.coversOf(context, door));
          for (final BlockPos pos : door.positions()) {
            final BlockState state = context.getWorld().getBlockState(pos);
            context.assertTrue(
                state.getCollisionShape(context.getWorld(), pos, ShapeContext.absent()).isEmpty(),
                "An open rising door should have no collision at " + pos);
          }
          final BlockPos band = door.posAt(0, door.height() - 1);
          context.assertFalse(
              context
                  .getWorld()
                  .getBlockState(band)
                  .getOutlineShape(context.getWorld(), band)
                  .isEmpty(),
              "The stowed band should still be there to aim at");
          final SlidingDoorBlockEntity entity =
              (SlidingDoorBlockEntity) context.getWorld().getBlockEntity(door.origin());
          final double stowed = entity.offsetAt(context.getWorld().getTime());
          context.assertTrue(
              Math.abs(stowed - (door.height() - SlidingPanel.EDGE_LEFT_SHOWING)) < 1.0e-9,
              "The panel should be stowed as a band at the top, got an offset of " + stowed);
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aPlayerAimingAtTheBandOfAnOpenShutterPullsItDown(TestContext context) {
    final DoorStructure door = RisingTestSupport.place(context, SHUTTER, 1, 2);
    final int rise = RisingTestSupport.fullRiseTicks(door);
    RisingTestSupport.interact(context, SHUTTER, door.origin());

    context.runAtTick(
        rise + 2,
        () -> {
          final BlockPos band = door.posAt(0, door.height() - 1);
          final Vec3d aim =
              Vec3d.ofCenter(band).add(0, 0.5 - SlidingPanel.EDGE_LEFT_SHOWING / 2, 0);
          final Vec3d from = aim.offset(RisingTestSupport.FACING, 2.0);
          final Vec3d to = aim.offset(RisingTestSupport.FACING.getOpposite(), 2.0);
          final PlayerEntity player = DoorTestSupport.survivalPlayer(context);
          final BlockHitResult hit =
              context
                  .getWorld()
                  .raycast(
                      new RaycastContext(
                          from,
                          to,
                          RaycastContext.ShapeType.OUTLINE,
                          RaycastContext.FluidHandling.NONE,
                          player));
          context.assertTrue(
              hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(band),
              "Aiming at the band of an open shutter should find it, got "
                  + hit.getType()
                  + " at "
                  + hit.getBlockPos());
          final ActionResult used =
              context.getWorld().getBlockState(band).onUse(context.getWorld(), player, hit);
          context.assertTrue(
              used == ActionResult.SUCCESS, "Using the band should pull it down, got " + used);
          context.runAtTick(
              2L * rise + 4,
              () -> {
                context.assertTrue(
                    RisingTestSupport.isSettled(context, door, false),
                    "The shutter should have come down, but it covers "
                        + RisingTestSupport.coversOf(context, door));
                context.complete();
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anArrowFliesThroughAShutPortcullis(TestContext context) {
    final DoorStructure door = RisingTestSupport.place(context, PORTCULLIS, 1, 2);
    final Vec3d panel =
        Vec3d.ofCenter(RisingTestSupport.relative(context, door.origin())).add(0, 0.5, 0);
    final Vec3d start = panel.offset(RisingTestSupport.FACING, 1.25);
    final ArrowEntity arrow = context.spawnEntity(EntityType.ARROW, start);
    arrow.setNoGravity(true);
    final Vec3d heading = Vec3d.of(RisingTestSupport.FACING.getOpposite().getVector());
    arrow.setVelocity(heading.multiply(0.1));

    context.runAtTick(
        60,
        () -> {
          final double past =
              context.getRelative(arrow.getPos()).subtract(panel).dotProduct(heading);
          context.assertTrue(
              past > 0.5,
              "An arrow should fly on through a shut portcullis, but it is "
                  + past
                  + " past the panel");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aDoorComingDownOnSomeoneStopsAndGoesBackUp(TestContext context) {
    final DoorStructure door = RisingTestSupport.place(context, SHUTTER, 1, 2);
    final int rise = RisingTestSupport.fullRiseTicks(door);
    RisingTestSupport.interact(context, SHUTTER, door.origin());

    context.runAtTick(
        rise + 2,
        () -> {
          final Vec3d standingAt =
              Vec3d.ofBottomCenter(RisingTestSupport.relative(context, door.origin()));
          final ArmorStandEntity standing = context.spawnEntity(EntityType.ARMOR_STAND, standingAt);
          final float health = standing.getHealth();
          RisingTestSupport.interact(context, SHUTTER, door.origin());
          context.runAtTick(
              3L * rise + 6,
              () -> {
                context.assertTrue(
                    RisingTestSupport.isSettled(context, door, true),
                    "The door should have gone back up rather than land on someone, but covers "
                        + RisingTestSupport.coversOf(context, door));
                context.assertTrue(
                    standing.isAlive()
                        && standing.getHealth() == health
                        && context.getAbsolute(standingAt).distanceTo(standing.getPos()) < 0.01,
                    "The one underneath should be neither hurt nor moved, but is at "
                        + standing.getPos());
                context.complete();
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aDoorThatWentBackUpComesDownOnTheNextClickOnceClear(TestContext context) {
    final DoorStructure door = RisingTestSupport.place(context, SHUTTER, 1, 2);
    final int rise = RisingTestSupport.fullRiseTicks(door);
    RisingTestSupport.interact(context, SHUTTER, door.origin());

    context.runAtTick(
        rise + 2,
        () -> {
          final ArmorStandEntity standing =
              context.spawnEntity(
                  EntityType.ARMOR_STAND,
                  Vec3d.ofBottomCenter(RisingTestSupport.relative(context, door.origin())));
          RisingTestSupport.interact(context, SHUTTER, door.origin());
          context.runAtTick(
              2L * rise + 6,
              () -> {
                standing.discard();
                RisingTestSupport.interact(context, SHUTTER, door.origin());
              });
          context.runAtTick(
              3L * rise + 10,
              () -> {
                context.assertTrue(
                    RisingTestSupport.isSettled(context, door, false),
                    "With the way clear, the next click should bring the door down, but it covers "
                        + RisingTestSupport.coversOf(context, door));
                context.complete();
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aLockedShutterStaysDown(TestContext context) {
    final DoorStructure door = RisingTestSupport.place(context, SHUTTER, 2, 2);
    LockTestSupport.fit(context, RisingTestSupport.relative(context, door.origin()), true);

    final ActionResult result = RisingTestSupport.interact(context, SHUTTER, door.origin());

    context.assertTrue(
        result != ActionResult.SUCCESS, "A locked shutter should not open, got " + result);
    context.runAtTick(
        5,
        () -> {
          context.assertTrue(
              RisingTestSupport.isSettled(context, door, false),
              "A locked shutter should stay down, but it covers "
                  + RisingTestSupport.coversOf(context, door));
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aPortcullisIgnoresAHand(TestContext context) {
    final DoorStructure door = RisingTestSupport.place(context, PORTCULLIS, 2, 2);

    final ActionResult result = RisingTestSupport.interact(context, PORTCULLIS, door.origin());

    context.assertTrue(
        result != ActionResult.SUCCESS, "A portcullis should not answer a hand, got " + result);
    context.runAtTick(
        5,
        () -> {
          context.assertTrue(
              RisingTestSupport.isSettled(context, door, false),
              "A portcullis should stay down when a player uses it");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void redstoneRaisesAndLowersAPortcullis(TestContext context) {
    final DoorStructure door = RisingTestSupport.place(context, PORTCULLIS, 2, 2);
    final int rise = RisingTestSupport.fullRiseTicks(door);
    final BlockPos inFront =
        RisingTestSupport.relative(context, door.origin())
            .offset(RisingTestSupport.FACING.getOpposite());
    context.setBlockState(inFront, Blocks.REDSTONE_BLOCK);

    context.runAtTick(
        rise + 2,
        () -> {
          context.assertTrue(
              RisingTestSupport.isSettled(context, door, true),
              "Power should raise the portcullis, but it covers "
                  + RisingTestSupport.coversOf(context, door));
          context.setBlockState(inFront, Blocks.AIR);
        });
    context.runAtTick(
        2L * rise + 4,
        () -> {
          context.assertTrue(
              RisingTestSupport.isSettled(context, door, false),
              "Cutting the power should lower the portcullis, but it covers "
                  + RisingTestSupport.coversOf(context, door));
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aShutPortcullisStopsWalkersButLetsArrowsThrough(TestContext context) {
    final DoorStructure door = RisingTestSupport.place(context, PORTCULLIS, 1, 2);
    final BlockPos pos = door.origin();
    final BlockState state = context.getWorld().getBlockState(pos);
    final BlockPos relative = RisingTestSupport.relative(context, pos);
    final ArmorStandEntity walker =
        context.spawnEntity(
            EntityType.ARMOR_STAND,
            Vec3d.ofBottomCenter(relative.offset(RisingTestSupport.FACING)));
    final ArrowEntity arrow =
        context.spawnEntity(
            EntityType.ARROW, Vec3d.ofCenter(relative.offset(RisingTestSupport.FACING)));

    context.assertFalse(
        state.getCollisionShape(context.getWorld(), pos, ShapeContext.of(walker)).isEmpty(),
        "A shut portcullis should block anyone walking into it");
    context.assertTrue(
        state.getCollisionShape(context.getWorld(), pos, ShapeContext.of(arrow)).isEmpty(),
        "A shut portcullis should let an arrow through its grid");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void villagersAreNeverOfferedARisingDoor(TestContext context) {
    for (final String style : STYLES) {
      final RisingDoorBlock block = RisingTestSupport.rising(style);
      context.assertFalse(
          block.getDefaultState().isIn(BlockTags.MOB_INTERACTABLE_DOORS),
          style + " should not be a door villagers open on their way through");
    }
    context.complete();
  }
}
