package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.config.AdvancementConfig;
import com.grahambartley.moredoors.config.ConfigFile;
import com.grahambartley.moredoors.config.KnockingConfig;
import com.grahambartley.moredoors.config.LockConfig;
import com.grahambartley.moredoors.config.LootConfig;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.MultiBlockConfig;
import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.grahambartley.moredoors.config.ServerConfigLoader;
import com.grahambartley.moredoors.config.ServerConfigService;
import com.grahambartley.moredoors.config.SlidingDoorConfig;
import java.nio.file.Files;
import java.time.Instant;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.server.MinecraftServer;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;

public final class ServerConfigSyncGameTest implements FabricGameTest {

  private static final String BATCH = "server-config-sync";
  private static final String TEMPLATE = "more-doors:door_pad";
  private static final int TICK_LIMIT = 20;

  private static final MoreDoorsConfig SLIDING_OFF =
      new MoreDoorsConfig(
          MultiBlockConfig.DEFAULT,
          new SlidingDoorConfig(false, 20),
          LockConfig.DEFAULT,
          KnockingConfig.DEFAULT,
          AdvancementConfig.DEFAULT,
          LootConfig.DEFAULT);

  private static final MoreDoorsConfig LOCKS_OFF =
      new MoreDoorsConfig(
          MultiBlockConfig.DEFAULT,
          SlidingDoorConfig.DEFAULT,
          LockConfig.DEFAULT.withLocksEnabled(false).withLockpickingEnabled(false),
          KnockingConfig.DEFAULT,
          AdvancementConfig.DEFAULT,
          LootConfig.DEFAULT);

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void serverStartLoadsTheWorldsConfig(TestContext context) {
    final MinecraftServer server = context.getWorld().getServer();

    context.assertTrue(
        ServerConfigHolder.service().isPresent(),
        "A started server should have installed its config service");
    context.assertTrue(
        Files.exists(ServerConfigLoader.pathsFor(server).getServerConfigPath()),
        "A started server should have written its config into the world save");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aChangeIsWrittenToTheWorldSaveAndBecomesCurrent(TestContext context) {
    final MinecraftServer server = context.getWorld().getServer();
    final ServerConfigService service = serviceOf(context);
    final MoreDoorsConfig original = service.get();

    try {
      context.assertTrue(service.update(SLIDING_OFF), "A valid change should be accepted");

      context.assertTrue(
          ServerConfigHolder.current().equals(SLIDING_OFF),
          "The change should be what every server-side reader now sees");
      context.assertTrue(
          ConfigFile.load(ServerConfigLoader.pathsFor(server), Instant.EPOCH).equals(SLIDING_OFF),
          "The change should survive being read back from the world save");
    } finally {
      service.update(original);
    }
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void joiningSendsTheWorldsConfigDownTheConnection(TestContext context) {
    final ServerConfigService service = serviceOf(context);
    final MoreDoorsConfig original = service.get();

    try {
      service.update(LOCKS_OFF);

      try (ConnectedTestPlayer player = ConnectedTestPlayer.join(context)) {
        final List<MoreDoorsConfig> received = player.receivedConfigs();

        context.assertTrue(
            received.equals(List.of(LOCKS_OFF)),
            "Joining should have sent the world's config exactly once, got " + received);
      }
    } finally {
      service.update(original);
    }
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aRuntimeChangeIsSentToAlreadyConnectedPlayers(TestContext context) {
    final ServerConfigService service = serviceOf(context);
    final MoreDoorsConfig original = service.get();

    try (ConnectedTestPlayer first = ConnectedTestPlayer.join(context);
        ConnectedTestPlayer second = ConnectedTestPlayer.join(context)) {
      first.forgetReceived();
      second.forgetReceived();

      service.update(SLIDING_OFF);

      context.assertTrue(
          first.receivedConfigs().equals(List.of(SLIDING_OFF)),
          "A connected player should have been sent the change, got " + first.receivedConfigs());
      context.assertTrue(
          second.receivedConfigs().equals(List.of(SLIDING_OFF)),
          "Every connected player should have been sent the change, got "
              + second.receivedConfigs());
    } finally {
      service.update(original);
    }
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void thePayloadOnTheWireCarriesTheConfigItWasBuiltFrom(TestContext context) {
    final ServerConfigService service = serviceOf(context);
    final MoreDoorsConfig original = service.get();

    try (ConnectedTestPlayer player = ConnectedTestPlayer.join(context)) {
      player.forgetReceived();

      service.update(LOCKS_OFF);

      final List<MoreDoorsConfig> received = player.receivedConfigs();
      context.assertTrue(
          received.size() == 1, "Exactly one config should have arrived, got " + received);
      context.assertTrue(
          received.getFirst().equals(LOCKS_OFF),
          "The config should survive the round trip unchanged, got " + received.getFirst());
    } finally {
      service.update(original);
    }
    context.complete();
  }

  private static ServerConfigService serviceOf(final TestContext context) {
    context.assertTrue(
        ServerConfigHolder.service().isPresent(),
        "A started server should have installed its config service");
    return ServerConfigHolder.service().orElseThrow();
  }
}
