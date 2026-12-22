package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.structure.DoorStructure;
import java.util.Collections;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.ChickenEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class RisingDoorSoundsGameTest implements FabricGameTest {

  private static final String TEMPLATE = RisingTestSupport.TEMPLATE;
  private static final String BATCH = "rising-door-sounds";
  private static final int TICK_LIMIT = 160;
  private static final String RATTLE = "heistcraft:block.roller_shutter.rattle";
  private static final String STOW = "heistcraft:block.roller_shutter.stow";
  private static final String CHAIN = "heistcraft:block.portcullis.chain";
  private static final String SLAM = "heistcraft:block.portcullis.slam";
  private static final String CATCH = "heistcraft:block.portcullis.catch";
  private static final String SHUT = "heistcraft:block.roller_shutter.shut";

  private static BlockPos inFrontOf(final TestContext context, final DoorStructure door) {
    return DoorTestSupport.relative(context, door.origin()).offset(RisingTestSupport.FACING, 2);
  }

  private static List<String> heardAtRow(
      final TestContext context,
      final ConnectedTestPlayer listener,
      final DoorStructure door,
      final int row) {
    return KnockTestSupport.soundsHeardAt(
        context,
        listener,
        DoorTestSupport.relative(context, door.posAt((door.width() - 1) / 2, row)));
  }

  private static List<String> heardFromTheTop(
      final TestContext context, final ConnectedTestPlayer listener, final DoorStructure door) {
    return heardAtRow(context, listener, door, door.height() - 1);
  }

  private static List<String> heardFromTheFloor(
      final TestContext context, final ConnectedTestPlayer listener, final DoorStructure door) {
    return heardAtRow(context, listener, door, 0);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aRollerShutterRattlesAsItRollsUpAndStowsOnce(TestContext context) {
    final DoorStructure door =
        RisingTestSupport.place(context, RisingTestSupport.ROLLER_SHUTTER, 1, 2);
    final int rise = RisingTestSupport.fullRiseTicks(context, door);
    final ConnectedTestPlayer listener =
        KnockTestSupport.listener(context, inFrontOf(context, door));
    RisingTestSupport.interact(context, RisingTestSupport.ROLLER_SHUTTER, door.origin());

    context.runAtTick(
        rise + 4,
        () -> {
          final List<String> heard = heardFromTheTop(context, listener, door);
          context.assertTrue(
              Collections.frequency(heard, RATTLE) >= 3,
              "The shutter should rattle all the way up, but was heard as " + heard);
          context.assertTrue(
              Collections.frequency(heard, STOW) == 1 && heard.getLast().equals(STOW),
              "The shutter should roll up into its housing once, at the end, but was heard as "
                  + heard);
          listener.close();
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aPortcullisClanksUpAndSlamsDownOnTheFloor(TestContext context) {
    final DoorStructure door = RisingTestSupport.place(context, RisingTestSupport.PORTCULLIS, 1, 2);
    final int rise = RisingTestSupport.fullRiseTicks(context, door);
    final ConnectedTestPlayer listener =
        KnockTestSupport.listener(context, inFrontOf(context, door));
    final BlockPos power =
        DoorTestSupport.relative(context, door.origin())
            .offset(RisingTestSupport.FACING.getOpposite());
    context.setBlockState(power, Blocks.REDSTONE_BLOCK);

    context.runAtTick(
        rise + 3,
        () -> {
          final List<String> rising = heardFromTheTop(context, listener, door);
          context.assertTrue(
              Collections.frequency(rising, CHAIN) >= 2,
              "The portcullis should clank its chains on the way up, but was heard as " + rising);
          context.assertTrue(
              Collections.frequency(rising, CATCH) == 1 && rising.getLast().equals(CATCH),
              "The portcullis should catch once at the top, but was heard as " + rising);
          final List<String> floor = heardFromTheFloor(context, listener, door);
          context.assertTrue(
              floor.isEmpty(),
              "Only the portcullis's own sounds should play as it goes up, but the floor was heard as "
                  + floor);
          context.setBlockState(power, Blocks.AIR);
        });
    context.runAtTick(
        2L * rise + 6,
        () -> {
          final List<String> landed = heardFromTheFloor(context, listener, door);
          context.assertTrue(
              landed.equals(List.of(SLAM)),
              "The portcullis should slam down on the floor once, but was heard as " + landed);
          listener.close();
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aRollerShutterShutsWithABangOnTheFloor(TestContext context) {
    final DoorStructure door =
        RisingTestSupport.place(context, RisingTestSupport.ROLLER_SHUTTER, 1, 2);
    final int rise = RisingTestSupport.fullRiseTicks(context, door);
    RisingTestSupport.interact(context, RisingTestSupport.ROLLER_SHUTTER, door.origin());
    final ConnectedTestPlayer listener =
        KnockTestSupport.listener(context, inFrontOf(context, door));

    context.runAtTick(
        rise + 2,
        () -> RisingTestSupport.interact(context, RisingTestSupport.ROLLER_SHUTTER, door.origin()));
    context.runAtTick(
        2L * rise + 6,
        () -> {
          final List<String> landed = heardFromTheFloor(context, listener, door);
          context.assertTrue(
              landed.equals(List.of(SHUT)),
              "The shutter should bang shut once on the floor, but was heard as " + landed);
          listener.close();
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aShutterTurningBackForSomeoneNeverSoundsShut(TestContext context) {
    final DoorStructure door =
        RisingTestSupport.place(context, RisingTestSupport.ROLLER_SHUTTER, 1, 2);
    final int rise = RisingTestSupport.fullRiseTicks(context, door);
    RisingTestSupport.interact(context, RisingTestSupport.ROLLER_SHUTTER, door.origin());
    final ConnectedTestPlayer listener =
        KnockTestSupport.listener(context, inFrontOf(context, door));

    context.runAtTick(
        rise + 2,
        () -> {
          final ChickenEntity underneath =
              context.spawnEntity(
                  EntityType.CHICKEN,
                  Vec3d.ofBottomCenter(DoorTestSupport.relative(context, door.origin())));
          underneath.setAiDisabled(true);
          listener.forgetReceived();
          RisingTestSupport.interact(context, RisingTestSupport.ROLLER_SHUTTER, door.origin());
        });
    context.runAtTick(
        3L * rise + 6,
        () -> {
          final List<String> floor = heardFromTheFloor(context, listener, door);
          final List<String> top = heardFromTheTop(context, listener, door);
          context.assertTrue(
              !floor.contains(SHUT),
              "A shutter that went back up should never sound shut, but was heard as " + floor);
          context.assertTrue(
              Collections.frequency(top, RATTLE) >= 2
                  && Collections.frequency(top, STOW) == 1
                  && top.getLast().equals(STOW),
              "A shutter that came down and went back up should rattle and stow once, but was heard as "
                  + top);
          listener.close();
          context.complete();
        });
  }
}
