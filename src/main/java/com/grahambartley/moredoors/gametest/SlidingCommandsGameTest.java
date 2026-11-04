package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.command.MoreDoorsCommands;
import com.grahambartley.moredoors.command.OperatorGate;
import com.grahambartley.moredoors.command.SlidingCommands;
import com.grahambartley.moredoors.command.StatusCommand;
import com.grahambartley.moredoors.config.ConfigFile;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.grahambartley.moredoors.config.ServerConfigLoader;
import com.grahambartley.moredoors.config.SlidingDoorConfig;
import java.time.Instant;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;

public final class SlidingCommandsGameTest implements FabricGameTest {

  private static final String BATCH = "sliding-commands";
  private static final String TEMPLATE = SlidingTestSupport.TEMPLATE;
  private static final int TICK_LIMIT = 20;
  private static final int OPERATOR = OperatorGate.OP_PERMISSION_LEVEL;
  private static final int ORDINARY_PLAYER = 0;

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anOperatorCanTurnSlidingDoorsOff(TestContext context) {
    withDefaults(
        () -> {
          final CommandRun run =
              CommandRun.execute(context, OPERATOR, sliding("slidingDoorsEnabled false"));
          context.assertTrue(run.succeeded(), "An operator should be obeyed, got " + run);
          context.assertTrue(
              ServerConfigHolder.current().slidingDoors().equals(new SlidingDoorConfig(false)),
              "Sliding doors should be off, got " + ServerConfigHolder.current().slidingDoors());
        });
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aNonOperatorCannotTurnSlidingDoorsOff(TestContext context) {
    withDefaults(
        () -> {
          final CommandRun run =
              CommandRun.execute(context, ORDINARY_PLAYER, sliding("slidingDoorsEnabled false"));

          context.assertFalse(run.succeeded(), "A non-operator must be refused, got " + run);
          context.assertTrue(
              ServerConfigHolder.current().slidingDoors().slidingDoorsEnabled(),
              "Sliding doors should still be on");
        });
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aChangedSlidingSwitchSurvivesBeingReadBackFromTheWorldSave(TestContext context) {
    withDefaults(
        () -> {
          CommandRun.execute(context, OPERATOR, sliding("slidingDoorsEnabled false"));

          final MoreDoorsConfig stored =
              ConfigFile.load(
                  ServerConfigLoader.pathsFor(context.getWorld().getServer()), Instant.EPOCH);
          context.assertTrue(
              !stored.slidingDoors().slidingDoorsEnabled(),
              "The saved file should carry the new sliding switch, got " + stored.slidingDoors());
        });
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void statusReportsSlidingDoors(TestContext context) {
    withDefaults(
        () -> {
          CommandRun.execute(context, OPERATOR, sliding("slidingDoorsEnabled false"));
          final CommandRun run =
              CommandRun.execute(
                  context, ORDINARY_PLAYER, MoreDoorsCommands.ROOT + " " + StatusCommand.NODE);

          context.assertTrue(
              run.said("Sliding doors: enabled false"),
              "Status should report sliding doors, got " + run.messages());
        });
    context.complete();
  }

  private static String sliding(final String option) {
    return MoreDoorsCommands.ROOT + " " + SlidingCommands.NODE + " " + option;
  }

  private static void withDefaults(final Runnable body) {
    SlidingTestSupport.withSliding(sliding -> SlidingDoorConfig.DEFAULT, body);
  }
}
