package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.block.AnimatedLeafDoor;
import com.grahambartley.heistcraft.block.BaseDoorBlock;
import com.grahambartley.heistcraft.block.VaultDoorBlock;
import com.grahambartley.heistcraft.block.VaultSwing;
import com.grahambartley.heistcraft.block.entity.AnimatedLeafBlockEntity;
import com.grahambartley.heistcraft.config.BuiltInLockConfig;
import com.grahambartley.heistcraft.frame.Opening;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.DoorTestSupport;
import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import com.grahambartley.heistcraft.sound.DoorSoundEvents;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructurePlacer;
import com.grahambartley.heistcraft.structure.DoorStructureToggle;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.test.CustomTestProvider;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.test.TestFunction;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class VaultDoorGameTest implements FabricGameTest {

  private static final String TEMPLATE = LockTestSupport.FRAME_TEMPLATE;
  private static final String BATCH = "vault-doors";
  private static final int SWING =
      VaultSwing.ticksFor(BuiltInLockConfig.VAULT_DOOR_SECONDS.defaultValue());
  private static final int TICK_LIMIT = 300;
  private static final String STYLE = "vault_door";
  private static final Direction FACING = Direction.NORTH;

  private static VaultDoorBlock vault() {
    return (VaultDoorBlock) DoorTestSupport.doorNamed(STYLE);
  }

  private static DoorStructure place(final TestContext context, final int width, final int height) {
    final BlockPos origin = DoorTestSupport.buildWall(context, FACING, width, height);
    return DoorStructurePlacer.place(
            context.getWorld(),
            vault(),
            new Opening(context.getAbsolutePos(origin), FACING, width, height),
            true)
        .orElseThrow(() -> new IllegalStateException("the vault door should place"));
  }

  private static boolean toggle(final TestContext context, final DoorStructure door) {
    return DoorStructureToggle.setOpen(
        context.getWorld(), door, !DoorStructureToggle.isOpen(context.getWorld(), door), null);
  }

  private static boolean isMoving(final TestContext context, final DoorStructure door) {
    return context.getWorld().getBlockState(door.origin()).get(AnimatedLeafDoor.MOVING);
  }

  private static boolean isRestingAs(
      final TestContext context, final DoorStructure door, final boolean open) {
    if (isMoving(context, door)) {
      return false;
    }
    for (int column = 0; column < door.width(); column++) {
      for (int row = 0; row < door.height(); row++) {
        final BlockState kept = context.getWorld().getBlockState(door.cellPos(column, row, open));
        if (!(kept.getBlock() instanceof VaultDoorBlock) || kept.get(DoorBlock.OPEN) != open) {
          return false;
        }
        final BlockPos other = door.cellPos(column, row, !open);
        if (!other.equals(door.cellPos(column, row, open))
            && context.getWorld().getBlockState(other).getBlock() instanceof VaultDoorBlock) {
          return false;
        }
      }
    }
    return true;
  }

  private static double progress(final TestContext context, final DoorStructure door) {
    return ((AnimatedLeafBlockEntity) context.getWorld().getBlockEntity(door.origin()))
        .motion()
        .progressAt(context.getWorld().getTime());
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void theRumbleIsCutAsTheLeafStops(final TestContext context) {
    final ConnectedTestPlayer listener =
        ConnectedTestPlayer.join(context).inSurvival().standingAt(context, new BlockPos(4, 1, 2));
    final DoorStructure door = place(context, 2, 3);
    final Identifier rumble = DoorSoundEvents.VAULT_RUMBLE.getId();
    toggle(context, door);
    context.waitAndRun(
        SWING + 5L,
        () -> {
          context.assertTrue(
              listener.receivedStops().contains(rumble), "Landing should cut the opening rumble");
          listener.forgetReceived();
          toggle(context, door);
          final long leafEnds = (long) Math.ceil(SWING * (1.0 - VaultSwing.LEAF_STARTS)) + 2L;
          context.waitAndRun(
              leafEnds,
              () -> {
                context.assertTrue(isMoving(context, door), "The handle should still be turning");
                context.assertTrue(
                    listener.receivedStops().contains(rumble),
                    "The rumble should stop with the leaf, before the handle ends");
                ConnectedTestPlayer.finish(context, listener.player());
              });
        });
  }

  @CustomTestProvider
  public Collection<TestFunction> swingsOpenFromSmallestToBiggest() {
    final List<TestFunction> tests = new ArrayList<>();
    for (final DoorTestSupport.DoorSize size :
        List.of(
            new DoorTestSupport.DoorSize(1, 2),
            new DoorTestSupport.DoorSize(2, 3),
            new DoorTestSupport.DoorSize(3, 3))) {
      tests.add(
          new TestFunction(
              BATCH,
              BATCH + ".swingsopen." + size.width() + "x" + size.height(),
              TEMPLATE,
              TICK_LIMIT,
              0L,
              true,
              context -> assertSwingsOpen(context, size.width(), size.height())));
    }
    return tests;
  }

  private static void assertSwingsOpen(
      final TestContext context, final int width, final int height) {
    final DoorStructure door = place(context, width, height);
    context.assertTrue(isRestingAs(context, door, false), "the vault door should place shut");
    context.assertTrue(toggle(context, door), "the vault door should start to open");
    context.runAtTick(
        SWING / 2,
        () -> {
          context.assertTrue(isMoving(context, door), "half way, the door should still be moving");
          context.assertTrue(
              Math.abs(progress(context, door) - 0.5) < 0.1,
              "half way, the door should be half open, got " + progress(context, door));
        });
    context.runAtTick(
        SWING + 5,
        () -> {
          context.assertTrue(
              isRestingAs(context, door, true),
              "after two seconds a " + width + "x" + height + " vault door should rest open");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void whileSwingingItIsFeltAtBothEndsOfItsSwing(final TestContext context) {
    final DoorStructure door = place(context, 2, 2);
    toggle(context, door);

    context.runAtTick(
        5,
        () -> {
          for (int column = 0; column < door.width(); column++) {
            for (final boolean open : new boolean[] {false, true}) {
              final BlockPos pos = door.cellPos(column, 0, open);
              context.assertFalse(
                  context
                      .getWorld()
                      .getBlockState(pos)
                      .getCollisionShape(context.getWorld(), pos)
                      .isEmpty(),
                  "the swinging door should be solid where it started and where it is going, "
                      + pos);
            }
          }
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void usingItMidSwingTurnsItBackFromWhereItIs(final TestContext context) {
    final DoorStructure door = place(context, 1, 2);
    toggle(context, door);

    context.runAtTick(
        10,
        () -> {
          final double turnedAt = progress(context, door);
          context.assertTrue(toggle(context, door), "using it mid swing should turn it back");
          context.assertTrue(
              Math.abs(progress(context, door) - turnedAt) < 1.0e-9,
              "turning back should start from where the door is, not jump");
        });
    context.runAtTick(
        25,
        () -> {
          context.assertTrue(
              isRestingAs(context, door, false),
              "a door turned back after half a second should be shut again half a second later");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void someoneWalkingInMidSwingCannotStopItTurningBack(final TestContext context) {
    final DoorStructure door = place(context, 1, 2);
    toggle(context, door);

    context.runAtTick(
        10,
        () -> {
          context.spawnEntity(EntityType.PIG, context.getRelativePos(door.cellPos(0, 0, true)));
          context.assertTrue(toggle(context, door), "a swing under way should still reverse");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void itWillNotSwingOntoSomeoneInItsWay(final TestContext context) {
    final DoorStructure door = place(context, 2, 2);
    final ZombieEntity zombie =
        context.spawnEntity(
            EntityType.ZOMBIE, DoorTestSupport.relative(context, door.openPosAt(1, 0)));
    zombie.setAiDisabled(true);

    context.assertFalse(toggle(context, door), "a vault door should not swing onto someone");
    context.assertTrue(isRestingAs(context, door, false), "the door should stay shut");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void itWillNotCloseOnSomeoneInTheDoorway(final TestContext context) {
    final DoorStructure door = place(context, 2, 2);
    toggle(context, door);

    context.runAtTick(
        SWING + 5,
        () -> {
          final ZombieEntity zombie =
              context.spawnEntity(
                  EntityType.ZOMBIE, DoorTestSupport.relative(context, door.posAt(1, 0)));
          zombie.setAiDisabled(true);
          context.assertFalse(
              toggle(context, door), "a vault door should not close on someone in the doorway");
          context.assertTrue(isRestingAs(context, door, true), "the door should stay open");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aLockedVaultDoorStaysShut(final TestContext context) {
    final DoorStructure door = place(context, 1, 2);
    LockTestSupport.fit(context, DoorTestSupport.relative(context, door.origin()), true);

    context.assertFalse(toggle(context, door), "a locked vault door should not open");
    context.assertTrue(isRestingAs(context, door, false), "the door should stay shut");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void atRestItSchedulesNoWorkOnceShut(final TestContext context) {
    final DoorStructure door = place(context, 1, 2);
    toggle(context, door);

    context.runAtTick(SWING + 5, () -> toggle(context, door));
    context.runAtTick(
        2 * SWING + 15,
        () -> {
          context.assertTrue(isRestingAs(context, door, false), "the door should be shut");
          context.assertFalse(
              context.getWorld().getBlockTickScheduler().isQueued(door.origin(), vault()),
              "a shut vault door should have nothing scheduled");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void breakingAnyPartMidSwingRemovesTheWholeDoor(final TestContext context) {
    final DoorStructure door = place(context, 2, 2);
    toggle(context, door);

    context.runAtTick(
        10,
        () -> {
          final BlockPos broken = door.openPosAt(1, 1);
          ((BaseDoorBlock) vault())
              .onBreak(
                  context.getWorld(),
                  broken,
                  context.getWorld().getBlockState(broken),
                  DoorTestSupport.survivalPlayer(context));
          for (final BlockPos pos : door.reservedPositions()) {
            context.assertFalse(
                context.getWorld().getBlockState(pos).getBlock() instanceof VaultDoorBlock,
                "every part of the door should go, but " + pos + " is left");
          }
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void itWillNotCloseIntoABlockInTheDoorway(final TestContext context) {
    final DoorStructure door = place(context, 3, 2);
    toggle(context, door);

    context.runAtTick(
        SWING + 5,
        () -> {
          final BlockPos blocked = door.posAt(2, 1);
          context.setBlockState(DoorTestSupport.relative(context, blocked), Blocks.STONE);
          context.assertFalse(toggle(context, door), "it should not close into a block");
          context.assertTrue(
              context.getWorld().getBlockState(blocked).isOf(Blocks.STONE),
              "the block in the doorway should be left alone");
          context.assertTrue(isRestingAs(context, door, true), "the door should stay open");
          context.complete();
        });
  }
}
