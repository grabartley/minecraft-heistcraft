package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.command.ConfigCommandExecutor;
import com.grahambartley.heistcraft.command.ConfigEditRequests;
import com.grahambartley.heistcraft.command.OperatorGate;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.ServerConfigService;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;

public final class ConfigEditRequestsGameTest implements FabricGameTest {

  private static final String BATCH = "config-edit-requests";
  private static final String TEMPLATE = "heistcraft:door_pad";
  private static final int TICK_LIMIT = 20;

  private static final Map<String, String> RAISED_HEIGHTS =
      Map.of("size.minDoorHeight", "6", "size.maxDoorHeight", "8");

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anOperatorsEditReachesEveryConnectedPlayerOnce(TestContext context) {
    withDefaults(
        () -> {
          try (ConnectedTestPlayer first = ConnectedTestPlayer.join(context);
              ConnectedTestPlayer second = ConnectedTestPlayer.join(context)) {
            first.forgetReceived();
            second.forgetReceived();
            final RecordingCommandSource operator =
                RecordingCommandSource.at(context, OperatorGate.OP_PERMISSION_LEVEL);

            final int result = requests().apply(operator.source(), RAISED_HEIGHTS);

            final HeistCraftConfig current = ServerConfigHolder.current();
            context.assertTrue(
                result > 0, "The edit should be accepted, said " + operator.messages());
            context.assertTrue(
                current.multiBlock().minDoorHeight() == 6
                    && current.multiBlock().maxDoorHeight() == 8,
                "Both heights should land together, got " + current.multiBlock());
            context.assertTrue(
                first.receivedConfigs().equals(List.of(current))
                    && second.receivedConfigs().equals(List.of(current)),
                "Every connected player should be sent the change exactly once, got "
                    + first.receivedConfigs()
                    + " and "
                    + second.receivedConfigs());
          }
        });
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aConnectedPlayerWithoutOperatorPermissionIsRefused(TestContext context) {
    withDefaults(
        () -> {
          try (ConnectedTestPlayer player = ConnectedTestPlayer.join(context)) {
            player.forgetReceived();

            final int result = requests().apply(player.player().getCommandSource(), RAISED_HEIGHTS);

            context.assertTrue(result == 0, "A non-operator's edit should be refused");
            context.assertTrue(
                ServerConfigHolder.current().equals(HeistCraftConfig.DEFAULT),
                "Nothing should change, got " + ServerConfigHolder.current());
            context.assertTrue(
                player.receivedConfigs().isEmpty(),
                "A refused edit should announce nothing, got " + player.receivedConfigs());
          }
        });
    context.complete();
  }

  private static ConfigEditRequests requests() {
    return new ConfigEditRequests(ConfigCommandExecutor.installed());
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
