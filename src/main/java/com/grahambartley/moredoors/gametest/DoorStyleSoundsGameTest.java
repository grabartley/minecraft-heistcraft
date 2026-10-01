package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.sound.ModSounds;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.SculkSensorBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.registry.Registries;
import net.minecraft.sound.SoundEvents;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class DoorStyleSoundsGameTest implements FabricGameTest {

  private static final String TEMPLATE = LockTestSupport.FRAME_TEMPLATE;
  private static final String BATCH = "door-style-sounds";
  private static final int TICK_LIMIT = 60;
  private static final int SETTLE_TICKS = 5;
  private static final int LISTEN_TICKS = 30;
  private static final Direction FACING = Direction.NORTH;
  private static final BlockPos SENSOR = DoorTestSupport.WALL_CENTRE.north(3);
  private static final BlockPos BESIDE_THE_DOORWAY = DoorTestSupport.WALL_CENTRE.west();
  private static final BlockPos KNOCKER_SPOT = DoorTestSupport.WALL_CENTRE.south();
  private static final BlockPos LISTENER_SPOT = DoorTestSupport.WALL_CENTRE.south(2);
  private static final String CHIME =
      Registries.SOUND_EVENT.getId(SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME).toString();

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anAmethystDoorChimesAsItOpens(TestContext context) {
    final BlockPos door = placeInADoorway(context, "amethyst_door");
    final ConnectedTestPlayer listener = KnockTestSupport.listener(context, LISTENER_SPOT);

    useByHand(context, door);

    final List<String> heard = KnockTestSupport.soundsHeardAt(context, listener, door);
    context.assertTrue(DoorTestSupport.isOpen(context, door), "The amethyst door should open");
    context.assertTrue(
        heard.equals(List.of(CHIME)), "Opening an amethyst door should chime, heard " + heard);
    listener.close();
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anAmethystDoorChimesAsItCloses(TestContext context) {
    final BlockPos door = placeInADoorway(context, "amethyst_door");
    useByHand(context, door);
    final ConnectedTestPlayer listener = KnockTestSupport.listener(context, LISTENER_SPOT);

    useByHand(context, door);

    final List<String> heard = KnockTestSupport.soundsHeardAt(context, listener, door);
    context.assertFalse(DoorTestSupport.isOpen(context, door), "The amethyst door should close");
    context.assertTrue(
        heard.equals(List.of(CHIME)), "Closing an amethyst door should chime, heard " + heard);
    listener.close();
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aSculkDoorOpensAndClosesWithoutASound(TestContext context) {
    final BlockPos door = placeInADoorway(context, "sculk_door");
    final ConnectedTestPlayer listener = KnockTestSupport.listener(context, LISTENER_SPOT);

    useByHand(context, door);
    useByHand(context, door);

    final List<String> heard = KnockTestSupport.soundsHeardAt(context, listener, door);
    context.assertFalse(DoorTestSupport.isOpen(context, door), "The sculk door should close");
    context.assertTrue(
        heard.isEmpty(), "A sculk door should open and close silently, heard " + heard);
    listener.close();
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aSensorStaysStillWhileASculkDoorIsOpenedByHand(TestContext context) {
    final BlockPos door = placeInADoorway(context, "sculk_door");
    final AtomicInteger loudest = watchSensor(context);

    context.runAtTick(SETTLE_TICKS, () -> useByHand(context, door));
    context.runAtTick(SETTLE_TICKS + 2, () -> useByHand(context, door));
    context.runAtTick(
        SETTLE_TICKS + LISTEN_TICKS,
        () -> {
          context.assertTrue(
              loudest.get() == 0,
              "A sculk door opened and closed by hand should not wake a sensor, power "
                  + loudest.get());
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aSensorStaysStillWhileASculkDoorSwingsUnderRedstone(TestContext context) {
    final BlockPos door = placeInADoorway(context, "sculk_door");
    final AtomicInteger loudest = watchSensor(context);

    context.runAtTick(
        SETTLE_TICKS, () -> context.setBlockState(BESIDE_THE_DOORWAY, Blocks.REDSTONE_BLOCK));
    context.runAtTick(
        SETTLE_TICKS + 2,
        () -> {
          context.assertTrue(
              DoorTestSupport.isOpen(context, door), "Redstone should open the sculk door");
          context.setBlockState(BESIDE_THE_DOORWAY, Blocks.STONE);
        });
    context.runAtTick(
        SETTLE_TICKS + LISTEN_TICKS,
        () -> {
          context.assertFalse(
              DoorTestSupport.isOpen(context, door), "Losing power should close the sculk door");
          context.assertTrue(
              loudest.get() == 0,
              "A sculk door swung by redstone should not wake a sensor, power " + loudest.get());
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aSensorWakesWhenAQuartzDoorSwingsUnderRedstone(TestContext context) {
    final BlockPos door = placeInADoorway(context, "quartz_door");
    final AtomicInteger loudest = watchSensor(context);

    context.runAtTick(
        SETTLE_TICKS, () -> context.setBlockState(BESIDE_THE_DOORWAY, Blocks.REDSTONE_BLOCK));
    context.runAtTick(
        SETTLE_TICKS + LISTEN_TICKS,
        () -> {
          context.assertTrue(
              DoorTestSupport.isOpen(context, door), "Redstone should open the quartz door");
          context.assertTrue(
              loudest.get() > 0, "An ordinary door swung by redstone should wake the same sensor");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aLockedSculkDoorStillRattles(TestContext context) {
    final BlockPos door = placeInADoorway(context, "sculk_door");
    LockTestSupport.fit(context, door, true);
    final ConnectedTestPlayer opener =
        ConnectedTestPlayer.join(context).inSurvival().standingAt(context, KNOCKER_SPOT);
    final ConnectedTestPlayer listener = KnockTestSupport.listener(context, LISTENER_SPOT);

    opener
        .player()
        .interactionManager
        .interactBlock(
            opener.player(),
            context.getWorld(),
            ItemStack.EMPTY,
            Hand.MAIN_HAND,
            DoorTestSupport.hitOn(context, door));

    final List<String> heard = KnockTestSupport.soundsHeardAt(context, listener, door);
    context.assertFalse(DoorTestSupport.isOpen(context, door), "A locked sculk door stays shut");
    context.assertTrue(
        heard.equals(List.of(ModSounds.rattle().getId().toString())),
        "A locked sculk door should still rattle, heard " + heard);
    opener.close();
    listener.close();
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aSensorStaysStillWhileALooseSculkDoorIsOpened(TestContext context) {
    final BlockPos door = DoorTestSupport.WALL_CENTRE;
    DoorTestSupport.buildWall(context, FACING, 1, 2);
    DoorTestSupport.placeDoor(context, DoorTestSupport.doorNamed("sculk_door"), door);
    final AtomicInteger loudest = watchSensor(context);

    context.runAtTick(SETTLE_TICKS, () -> useByHand(context, door));
    context.runAtTick(
        SETTLE_TICKS + LISTEN_TICKS,
        () -> {
          context.assertTrue(
              DoorTestSupport.isOpen(context, door), "The loose sculk door should open");
          context.assertTrue(
              loudest.get() == 0,
              "A sculk door outside any structure should still not wake a sensor, power "
                  + loudest.get());
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aSensorStaysStillWhileALooseSculkDoorSwingsUnderRedstone(TestContext context) {
    final BlockPos door = DoorTestSupport.WALL_CENTRE;
    DoorTestSupport.buildWall(context, FACING, 1, 2);
    DoorTestSupport.placeDoor(context, DoorTestSupport.doorNamed("sculk_door"), door);
    final AtomicInteger loudest = watchSensor(context);

    context.runAtTick(
        SETTLE_TICKS, () -> context.setBlockState(BESIDE_THE_DOORWAY, Blocks.REDSTONE_BLOCK));
    context.runAtTick(
        SETTLE_TICKS + 2,
        () -> {
          context.assertTrue(
              DoorTestSupport.isOpen(context, door), "Redstone should open the loose sculk door");
          context.setBlockState(BESIDE_THE_DOORWAY, Blocks.STONE);
        });
    context.runAtTick(
        SETTLE_TICKS + LISTEN_TICKS,
        () -> {
          context.assertFalse(
              DoorTestSupport.isOpen(context, door),
              "Losing power should close the loose sculk door");
          context.assertTrue(
              loudest.get() == 0,
              "A loose sculk door swung by redstone should not wake a sensor, power "
                  + loudest.get());
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aSensorWakesWhenALooseQuartzDoorIsOpenedByHand(TestContext context) {
    final BlockPos door = DoorTestSupport.WALL_CENTRE;
    DoorTestSupport.buildWall(context, FACING, 1, 2);
    DoorTestSupport.placeDoor(context, DoorTestSupport.doorNamed("quartz_door"), door);
    final AtomicInteger loudest = watchSensor(context);

    context.runAtTick(SETTLE_TICKS, () -> useByHand(context, door));
    context.runAtTick(
        SETTLE_TICKS + LISTEN_TICKS,
        () -> {
          context.assertTrue(
              DoorTestSupport.isOpen(context, door), "The loose quartz door should open");
          context.assertTrue(
              loudest.get() > 0, "An ordinary loose door opened by hand should wake the sensor");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aSensorWakesWhenALooseQuartzDoorIsPowered(TestContext context) {
    final BlockPos door = DoorTestSupport.WALL_CENTRE;
    DoorTestSupport.buildWall(context, FACING, 1, 2);
    DoorTestSupport.placeDoor(context, DoorTestSupport.doorNamed("quartz_door"), door);
    final AtomicInteger loudest = watchSensor(context);

    context.runAtTick(
        SETTLE_TICKS, () -> context.setBlockState(BESIDE_THE_DOORWAY, Blocks.REDSTONE_BLOCK));
    context.runAtTick(
        SETTLE_TICKS + LISTEN_TICKS,
        () -> {
          context.assertTrue(
              DoorTestSupport.isOpen(context, door), "Redstone should open the loose quartz door");
          context.assertTrue(
              loudest.get() > 0, "An ordinary loose door swinging should wake the same sensor");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aSensorWakesWhenAQuartzDoorOpens(TestContext context) {
    final BlockPos door = placeInADoorway(context, "quartz_door");
    final AtomicInteger loudest = watchSensor(context);

    context.runAtTick(SETTLE_TICKS, () -> useByHand(context, door));
    context.runAtTick(
        SETTLE_TICKS + LISTEN_TICKS,
        () -> {
          context.assertTrue(
              loudest.get() > 0, "An ordinary door opening should wake the same sensor");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aKnockOnASculkDoorWakesASensor(TestContext context) {
    final BlockPos door = placeInADoorway(context, "sculk_door");
    final ConnectedTestPlayer knocker =
        ConnectedTestPlayer.join(context).inSurvival().standingAt(context, KNOCKER_SPOT);
    final AtomicInteger loudest = watchSensor(context);

    context.runAtTick(
        SETTLE_TICKS,
        () ->
            knocker
                .player()
                .interactionManager
                .processBlockBreakingAction(
                    context.getAbsolutePos(door),
                    PlayerActionC2SPacket.Action.START_DESTROY_BLOCK,
                    FACING,
                    context.getWorld().getTopY(),
                    0));
    context.runAtTick(
        SETTLE_TICKS + LISTEN_TICKS,
        () -> {
          context.assertTrue(
              loudest.get() > 0, "A knock is a sound a sensor hears, even on a sculk door");
          knocker.close();
          context.complete();
        });
  }

  private static BlockPos placeInADoorway(final TestContext context, final String style) {
    final BlockPos doorway = DoorTestSupport.buildWall(context, FACING, 1, 2);
    final ActionResult placed =
        DoorTestSupport.placeDoorItem(
            context,
            new ItemStack(DoorTestSupport.doorNamed(style)),
            context.getAbsolutePos(doorway),
            FACING);
    context.assertTrue(placed == ActionResult.SUCCESS, style + " should place into a doorway");
    return doorway;
  }

  private static void useByHand(final TestContext context, final BlockPos door) {
    final BlockState state = context.getBlockState(door);
    context.assertTrue(state.getBlock() instanceof DoorBlock, "Expected a door at " + door);
    state.onUse(
        context.getWorld(),
        DoorTestSupport.survivalPlayer(context),
        DoorTestSupport.hitOn(context, door));
  }

  private static AtomicInteger watchSensor(final TestContext context) {
    context.setBlockState(SENSOR, Blocks.SCULK_SENSOR);
    final AtomicInteger loudest = new AtomicInteger();
    context.runAtEveryTick(
        () ->
            loudest.accumulateAndGet(
                context.getBlockState(SENSOR).get(SculkSensorBlock.POWER), Math::max));
    return loudest;
  }
}
