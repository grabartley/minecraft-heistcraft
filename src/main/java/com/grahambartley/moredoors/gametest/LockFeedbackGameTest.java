package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.lock.LockFeedback;
import com.grahambartley.moredoors.lock.LockOutcome;
import com.grahambartley.moredoors.lock.PickEvent;
import com.grahambartley.moredoors.sound.ModSounds;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;

public final class LockFeedbackGameTest implements FabricGameTest {

  private static final String BATCH = "lock-feedback";
  private static final String TEMPLATE = LockTestSupport.DOOR_TEMPLATE;
  private static final int TICK_LIMIT = 20;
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
  public void aSetPinIsHeardByEveryoneNearTheDoor(TestContext context) {
    final ConnectedTestPlayer onlooker = KnockTestSupport.listener(context, DOOR.south(3));

    LockFeedback.pinMoved(context.getWorld(), context.getAbsolutePos(DOOR), PickEvent.SET);

    context.assertTrue(
        KnockTestSupport.soundsHeardAt(context, onlooker, DOOR)
            .equals(List.of(ModSounds.pick().getId().toString())),
        "A player near a door being picked should hear the pin set");
    onlooker.close();
    context.complete();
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
