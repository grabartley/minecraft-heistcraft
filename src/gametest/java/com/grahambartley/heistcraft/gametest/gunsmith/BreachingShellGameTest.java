package com.grahambartley.heistcraft.gametest.gunsmith;

import com.grahambartley.heistcraft.frame.Opening;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.DoorTestSupport;
import com.grahambartley.heistcraft.gametest.TestWaits;
import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.gunsmith.Round;
import com.grahambartley.heistcraft.lock.DoorLocks;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructurePlacer;
import com.grahambartley.heistcraft.structure.DoorStructureToggle;
import java.util.Comparator;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.AfterBatch;
import net.minecraft.test.BeforeBatch;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

public final class BreachingShellGameTest implements FabricGameTest {

  private static final String NO_ROOM_BATCH = "breaching-no-room";
  private static final String OPEN_DOOR_BATCH = "breaching-open-door";
  private static final String PROTECTED_DOOR_BATCH = "breaching-protected-door";
  private static final int LIMIT = 60;
  private static final String STYLE = "windowed_door";
  private static final String NO_ROOM_KEY = "heistcraft.refusal.no_room_to_swing";

  @BeforeBatch(batchId = NO_ROOM_BATCH)
  public void holdSteadyForNoRoom(final ServerWorld world) {
    FirearmTestSupport.holdSteady();
  }

  @AfterBatch(batchId = NO_ROOM_BATCH)
  public void letGoAfterNoRoom(final ServerWorld world) {
    FirearmTestSupport.letGo();
  }

  @BeforeBatch(batchId = OPEN_DOOR_BATCH)
  public void holdSteadyForOpenDoor(final ServerWorld world) {
    FirearmTestSupport.holdSteady();
  }

  @AfterBatch(batchId = OPEN_DOOR_BATCH)
  public void letGoAfterOpenDoor(final ServerWorld world) {
    FirearmTestSupport.letGo();
  }

  @BeforeBatch(batchId = PROTECTED_DOOR_BATCH)
  public void holdSteadyForProtectedDoor(final ServerWorld world) {
    FirearmTestSupport.holdSteady();
  }

  @AfterBatch(batchId = PROTECTED_DOOR_BATCH)
  public void letGoAfterProtectedDoor(final ServerWorld world) {
    FirearmTestSupport.letGo();
  }

  private static ConnectedTestPlayer breacher(final TestContext context) {
    return ConnectedTestPlayer.join(context)
        .inSurvival()
        .standingAt(context, FirearmTestSupport.SHOOTER);
  }

  private static DoorStructure lockedDoor(final TestContext context) {
    final BlockPos origin = DoorTestSupport.buildWall(context, Direction.NORTH, 3, 2);
    final DoorStructure door =
        DoorStructurePlacer.place(
                context.getWorld(),
                DoorTestSupport.multiBlockDoorNamed(STYLE),
                new Opening(context.getAbsolutePos(origin), Direction.NORTH, 3, 2),
                false)
            .orElseThrow(() -> new IllegalStateException("The door should have been placed"));
    LockTestSupport.fit(context, DoorTestSupport.relative(context, door.origin()), true);
    return door;
  }

  private static BlockPos panelAhead(final TestContext context, final DoorStructure door) {
    return door.positionsWhen(DoorStructureToggle.isOpen(context.getWorld(), door)).stream()
        .map(pos -> DoorTestSupport.relative(context, pos))
        .min(
            Comparator.comparingInt(
                pos -> Math.abs(pos.getX() - FirearmTestSupport.SHOOTER.getX())))
        .orElseThrow();
  }

  private static void breach(
      final TestContext context, final ServerPlayerEntity player, final DoorStructure door) {
    FirearmTestSupport.fireAtBlock(
        context,
        player,
        FirearmTestSupport.loaded(Firearm.PUMP_SHOTGUN, Round.BREACHING_SHELL),
        panelAhead(context, door));
  }

  private static void whenTheLockBreaks(
      final TestContext context, final DoorStructure door, final Runnable then) {
    TestWaits.when(
        context,
        FirearmTestSupport.FLIGHT_TICKS,
        () -> DoorLocks.store(context.getWorld()).get(door.origin()).isEmpty(),
        "The shell should break the lock",
        then);
  }

  @GameTest(templateName = FirearmTestSupport.TEMPLATE, batchId = NO_ROOM_BATCH, tickLimit = LIMIT)
  public void aDoorWithNoRoomToSwingLosesItsLockAndSaysWhyItStaysShut(final TestContext context) {
    final ConnectedTestPlayer breacher = breacher(context);
    final DoorStructure door = lockedDoor(context);
    context
        .getWorld()
        .setBlockState(
            door.swingOnlyPositions().getLast(),
            Blocks.OBSIDIAN.getDefaultState(),
            Block.NOTIFY_ALL);

    breach(context, breacher.player(), door);

    whenTheLockBreaks(
        context,
        door,
        () -> {
          context.assertFalse(
              DoorStructureToggle.isOpen(context.getWorld(), door), "The door should stay shut");
          context.assertTrue(
              breacher.receivedMessageKeys().contains(NO_ROOM_KEY),
              "The shooter should be told the door has no room");
          ConnectedTestPlayer.finish(context, breacher.player());
        });
  }

  @GameTest(
      templateName = FirearmTestSupport.TEMPLATE,
      batchId = OPEN_DOOR_BATCH,
      tickLimit = LIMIT)
  public void anOpenDoorLosesItsLockAndStaysOpen(final TestContext context) {
    final ConnectedTestPlayer breacher = breacher(context);
    final DoorStructure door = lockedDoor(context);
    DoorStructureToggle.setOpen(context.getWorld(), door, true, null);

    breach(context, breacher.player(), door);

    whenTheLockBreaks(
        context,
        door,
        () -> {
          context.assertTrue(
              DoorStructureToggle.isOpen(context.getWorld(), door), "The door should stay open");
          ConnectedTestPlayer.finish(context, breacher.player());
        });
  }

  @GameTest(
      templateName = FirearmTestSupport.TEMPLATE,
      batchId = PROTECTED_DOOR_BATCH,
      tickLimit = LIMIT)
  public void onlyAPlayerWhoCouldBreakTheDoorBreachesIt(final TestContext context) {
    final ServerPlayerEntity breacher = breacher(context).player();
    final DoorStructure door = lockedDoor(context);
    breacher.changeGameMode(GameMode.ADVENTURE);

    breach(context, breacher, door);

    context.waitAndRun(
        FirearmTestSupport.FLIGHT_TICKS,
        () -> {
          context.assertTrue(
              DoorLocks.store(context.getWorld()).get(door.origin()).isPresent(),
              "The lock should survive a player who may not break the door");
          context.assertFalse(
              DoorStructureToggle.isOpen(context.getWorld(), door), "The door should stay shut");
          breacher.changeGameMode(GameMode.SURVIVAL);
          FirearmTestSupport.drawThenFire(
              context,
              breacher,
              FirearmTestSupport.loaded(Firearm.PUMP_SHOTGUN, Round.BREACHING_SHELL),
              () -> Vec3d.ofCenter(context.getAbsolutePos(panelAhead(context, door))),
              () ->
                  whenTheLockBreaks(
                      context, door, () -> ConnectedTestPlayer.finish(context, breacher)));
        });
  }
}
