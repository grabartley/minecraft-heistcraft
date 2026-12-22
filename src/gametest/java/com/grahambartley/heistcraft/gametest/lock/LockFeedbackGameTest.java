package com.grahambartley.heistcraft.gametest.lock;

import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.KnockTestSupport;
import com.grahambartley.heistcraft.lock.LockFeedback;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.LockOutcome;
import com.grahambartley.heistcraft.sound.ModSounds;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.block.SculkSensorBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;

public final class LockFeedbackGameTest implements FabricGameTest {

  private static final String BATCH = "lock-feedback";
  private static final String TEMPLATE = LockTestSupport.DOOR_TEMPLATE;
  private static final int TICK_LIMIT = 20;
  private static final int SENSOR_LIMIT = 60;
  private static final int SENSOR_HEARS_TICKS = 30;
  private static final BlockPos DOOR = LockTestSupport.LOWER_HALF;

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aRattleIsHeardByEveryoneNearTheDoor(TestContext context) {
    final ConnectedTestPlayer onlooker = KnockTestSupport.listener(context, DOOR.south(3));

    LockFeedback.give(context.getWorld(), context.getAbsolutePos(DOOR), null, LockOutcome.REFUSED);

    context.assertTrue(
        KnockTestSupport.soundsHeardAt(context, onlooker, DOOR)
            .equals(List.of(ModSounds.rattle().getId().toString())),
        "A player near a refused door should hear it rattle, got " + onlooker.receivedSounds());
    onlooker.close();
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aStuckLockIsHeardByEveryoneNearTheDoor(TestContext context) {
    final ConnectedTestPlayer onlooker = KnockTestSupport.listener(context, DOOR.south(3));

    LockFeedback.stuck(context.getWorld(), context.getAbsolutePos(DOOR));

    context.assertTrue(
        KnockTestSupport.soundsHeardAt(context, onlooker, DOOR)
            .equals(List.of(ModSounds.rattle().getId().toString())),
        "A player near a door being picked should hear the lock stick");
    onlooker.close();
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = SENSOR_LIMIT)
  public void aScrapeOutsideAVaultIsNotASoundASensorCanHear(TestContext context) {
    final BlockPos sensor = DOOR.south(3);
    context.setBlockState(sensor, Blocks.SCULK_SENSOR);
    final ConnectedTestPlayer picker = ConnectedTestPlayer.join(context).inSurvival();
    picker.player().setStackInHand(Hand.MAIN_HAND, new ItemStack(LockItems.lockpick()));
    context.waitAndRun(
        2,
        () -> {
          LockFeedback.scrape(context.getWorld(), context.getAbsolutePos(DOOR), picker.player());
          context.waitAndRun(
              SENSOR_HEARS_TICKS,
              () -> {
                context.assertTrue(
                    SculkSensorBlock.isInactive(context.getBlockState(sensor)),
                    "A sensor away from any vault should stay asleep");
                ConnectedTestPlayer.finish(context, picker.player());
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anOutcomeThatChangesNothingIsSilent(TestContext context) {
    final ConnectedTestPlayer onlooker = KnockTestSupport.listener(context, DOOR.south(3));

    LockFeedback.give(context.getWorld(), context.getAbsolutePos(DOOR), null, LockOutcome.PASS);

    context.assertTrue(
        KnockTestSupport.heardAt(context, onlooker, DOOR).isEmpty(), "Nothing happened");
    onlooker.close();
    context.complete();
  }
}
