package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.command.HeistCraftCommands;
import com.grahambartley.heistcraft.command.KnockingCommands;
import com.grahambartley.heistcraft.command.OperatorGate;
import com.grahambartley.heistcraft.command.StatusCommand;
import com.grahambartley.heistcraft.config.ConfigFile;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.ServerConfigLoader;
import com.grahambartley.heistcraft.config.ServerConfigService;
import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import java.time.Instant;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;

public final class KnockingCommandsGameTest implements FabricGameTest {

  private static final String BATCH = "knocking-commands";
  private static final String TEMPLATE = LockTestSupport.DOOR_TEMPLATE;
  private static final int TICK_LIMIT = 20;
  private static final int OPERATOR = OperatorGate.OP_PERMISSION_LEVEL;
  private static final int ORDINARY_PLAYER = 0;

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aChangedCooldownSurvivesBeingReadBackFromTheWorldSave(TestContext context) {
    withDefaults(
        () -> {
          CommandRun.execute(context, OPERATOR, knocking("doorbellCooldown 77"));

          final HeistCraftConfig stored =
              ConfigFile.load(
                  ServerConfigLoader.pathsFor(context.getWorld().getServer()), Instant.EPOCH);
          context.assertTrue(
              stored.knocking().doorbells().cooldownTicks() == 77,
              "The saved file should carry the new cooldown, got " + stored.knocking());
        });
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void statusReportsKnockingAndDoorbells(TestContext context) {
    withDefaults(
        () -> {
          CommandRun.execute(context, OPERATOR, knocking("knockRadius 11"));
          final CommandRun run =
              CommandRun.execute(
                  context, ORDINARY_PLAYER, HeistCraftCommands.ROOT + " " + StatusCommand.NODE);

          context.assertTrue(
              run.said("Knocking: enabled true, heard within 11 blocks"),
              "Status should report knocking, got " + run.messages());
          context.assertTrue(
              run.said("Doorbells: enabled true"),
              "Status should report doorbells, got " + run.messages());
        });
    context.complete();
  }

  private static String knocking(final String option) {
    return HeistCraftCommands.ROOT + " " + KnockingCommands.NODE + " " + option;
  }

  private static void withDefaults(final Runnable body) {
    final ServerConfigService service =
        ServerConfigHolder.service()
            .orElseThrow(
                () -> new IllegalStateException("A started server should have a config service"));
    final HeistCraftConfig original = service.get();
    try {
      service.update(HeistCraftConfig.DEFAULT);
      body.run();
    } finally {
      service.update(original);
    }
  }
}
