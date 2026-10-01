package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.PanelSound;
import com.grahambartley.moredoors.structure.RisingDoorSounds;
import java.util.Collections;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;

public final class RisingDoorSoundsGameTest implements FabricGameTest {

  private static final String TEMPLATE = RisingTestSupport.TEMPLATE;
  private static final String BATCH = "rising-door-sounds";
  private static final int TICK_LIMIT = 160;
  private static final String RATTLE = "more-doors:block.roller_shutter.rattle";
  private static final String STOW = "more-doors:block.roller_shutter.stow";
  private static final String CHAIN = "more-doors:block.portcullis.chain";
  private static final String SLAM = "more-doors:block.portcullis.slam";

  private static BlockPos inFrontOf(final TestContext context, final DoorStructure door) {
    return RisingTestSupport.relative(context, door.origin()).offset(RisingTestSupport.FACING, 2);
  }

  private static List<String> heardFrom(
      final TestContext context,
      final ConnectedTestPlayer listener,
      final DoorStructure door,
      final PanelSound sound) {
    return KnockTestSupport.soundsHeardAt(
        context,
        listener,
        RisingTestSupport.relative(context, RisingDoorSounds.heardFrom(door, sound)));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aRollerShutterRattlesAsItRollsUpAndStowsOnce(TestContext context) {
    final DoorStructure door =
        RisingTestSupport.place(context, RisingTestSupport.ROLLER_SHUTTER, 1, 2);
    final int rise = RisingTestSupport.fullRiseTicks(door);
    final ConnectedTestPlayer listener =
        KnockTestSupport.listener(context, inFrontOf(context, door));
    RisingTestSupport.interact(context, RisingTestSupport.ROLLER_SHUTTER, door.origin());

    context.runAtTick(
        rise + 4,
        () -> {
          final List<String> heard = heardFrom(context, listener, door, PanelSound.TRAVEL);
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
    final int rise = RisingTestSupport.fullRiseTicks(door);
    final ConnectedTestPlayer listener =
        KnockTestSupport.listener(context, inFrontOf(context, door));
    final BlockPos power =
        RisingTestSupport.relative(context, door.origin())
            .offset(RisingTestSupport.FACING.getOpposite());
    context.setBlockState(power, Blocks.REDSTONE_BLOCK);

    context.runAtTick(
        rise + 3,
        () -> {
          final List<String> rising = heardFrom(context, listener, door, PanelSound.TRAVEL);
          context.assertTrue(
              Collections.frequency(rising, CHAIN) >= 2,
              "The portcullis should clank its chains on the way up, but was heard as " + rising);
          final List<String> floor = heardFrom(context, listener, door, PanelSound.SHUT);
          context.assertTrue(
              !floor.contains(SLAM),
              "Nothing should slam down while the portcullis goes up, but was heard as " + floor);
          context.setBlockState(power, Blocks.AIR);
        });
    context.runAtTick(
        2L * rise + 6,
        () -> {
          final List<String> landed = heardFrom(context, listener, door, PanelSound.SHUT);
          context.assertTrue(
              Collections.frequency(landed, SLAM) == 1 && landed.getLast().equals(SLAM),
              "The portcullis should slam down on the floor once, but was heard as " + landed);
          listener.close();
          context.complete();
        });
  }
}
