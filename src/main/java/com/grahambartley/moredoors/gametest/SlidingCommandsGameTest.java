package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.block.entity.SlidingDoorBlockEntity;
import com.grahambartley.moredoors.command.MoreDoorsCommands;
import com.grahambartley.moredoors.command.OperatorGate;
import com.grahambartley.moredoors.command.SlidingCommands;
import com.grahambartley.moredoors.command.StatusCommand;
import com.grahambartley.moredoors.config.ConfigFile;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.grahambartley.moredoors.config.ServerConfigLoader;
import com.grahambartley.moredoors.config.SlidingDoorConfig;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.SlidingPanel;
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
  public void anOperatorCanChangeBothSlidingOptions(TestContext context) {
    withDefaults(
        () -> {
          for (final String command :
              new String[] {"slidingDoorsEnabled false", "slideTicksPerBlock 25"}) {
            final CommandRun run = CommandRun.execute(context, OPERATOR, sliding(command));
            context.assertTrue(run.succeeded(), "An operator should be obeyed, got " + run);
          }
          context.assertTrue(
              ServerConfigHolder.current().slidingDoors().equals(new SlidingDoorConfig(false, 25)),
              "Both sliding values should be in force, got "
                  + ServerConfigHolder.current().slidingDoors());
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
  public void aSlideTimeOutsideTheRangeIsRefusedWithoutChangingAnything(TestContext context) {
    withDefaults(
        () -> {
          for (final int value :
              new int[] {
                SlidingDoorConfig.FASTEST_SLIDE_TICKS_PER_BLOCK - 1,
                SlidingDoorConfig.SLOWEST_SLIDE_TICKS_PER_BLOCK + 1
              }) {
            final CommandRun run =
                CommandRun.execute(context, OPERATOR, sliding("slideTicksPerBlock " + value));
            context.assertTrue(run.refusedBySyntax(), value + " should be refused, got " + run);
          }
          context.assertTrue(
              ServerConfigHolder.current().slidingDoors().equals(SlidingDoorConfig.DEFAULT),
              "A refused change must leave sliding alone");
        });
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aNewSlideTimeAppliesToTheNextSlideWithoutARestart(TestContext context) {
    final DoorStructure door = SlidingTestSupport.place(context, 3, 2);
    final SlidingDoorBlockEntity entity = SlidingTestSupport.entityOf(context, door);
    withDefaults(
        () -> {
          CommandRun.execute(context, OPERATOR, sliding("slideTicksPerBlock 30"));
          SlidingTestSupport.interact(context, door.origin());

          final double expected = 30 * new SlidingPanel(door.width()).travel();
          context.assertTrue(
              Math.abs(entity.motion().fullTravelTicks() - expected) < 1.0e-9,
              "The slide should take " + expected + " ticks, got " + entity.motion());
        });
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aChangedSlideTimeSurvivesBeingReadBackFromTheWorldSave(TestContext context) {
    withDefaults(
        () -> {
          CommandRun.execute(context, OPERATOR, sliding("slideTicksPerBlock 33"));

          final MoreDoorsConfig stored =
              ConfigFile.load(
                  ServerConfigLoader.pathsFor(context.getWorld().getServer()), Instant.EPOCH);
          context.assertTrue(
              stored.slidingDoors().slideTicksPerBlock() == 33,
              "The saved file should carry the new slide time, got " + stored.slidingDoors());
        });
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void statusReportsSlidingDoors(TestContext context) {
    withDefaults(
        () -> {
          CommandRun.execute(context, OPERATOR, sliding("slideTicksPerBlock 12"));
          final CommandRun run =
              CommandRun.execute(
                  context, ORDINARY_PLAYER, MoreDoorsCommands.ROOT + " " + StatusCommand.NODE);

          context.assertTrue(
              run.said("Sliding doors: enabled true, 12 ticks to slide one block"),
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
