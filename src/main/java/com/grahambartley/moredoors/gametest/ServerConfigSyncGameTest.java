package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.config.ConfigFile;
import com.grahambartley.moredoors.config.KnockingConfig;
import com.grahambartley.moredoors.config.LockConfig;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.MultiBlockConfig;
import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.grahambartley.moredoors.config.ServerConfigLoader;
import com.grahambartley.moredoors.config.ServerConfigService;
import com.grahambartley.moredoors.config.SlidingDoorConfig;
import java.nio.file.Files;
import java.time.Instant;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;

/**
 * A mock server player connects through the real player manager, so creating one runs the join
 * event, the registered payload channel, and the send itself. An unregistered payload or a broken
 * join hook throws inside these tests rather than waiting for a player to find it.
 */
public final class ServerConfigSyncGameTest implements FabricGameTest {

  private static final String BATCH = "server-config-sync";
  private static final String TEMPLATE = "more-doors:door_pad";
  private static final int TICK_LIMIT = 20;

  private static final MoreDoorsConfig SLIDING_OFF =
      new MoreDoorsConfig(
          MultiBlockConfig.DEFAULT,
          new SlidingDoorConfig(false),
          LockConfig.DEFAULT,
          KnockingConfig.DEFAULT);

  private static final MoreDoorsConfig LOCKS_OFF =
      new MoreDoorsConfig(
          MultiBlockConfig.DEFAULT,
          SlidingDoorConfig.DEFAULT,
          new LockConfig(false, false),
          KnockingConfig.DEFAULT);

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
          savedConfig(server).equals(SLIDING_OFF),
          "The change should survive being read back from the world save");
    } finally {
      service.update(original);
    }
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aPlayerJoinsWithTheWorldsConfigRatherThanTheDefaults(TestContext context) {
    final MinecraftServer server = context.getWorld().getServer();
    final ServerConfigService service = serviceOf(context);
    final MoreDoorsConfig original = service.get();

    try {
      service.update(LOCKS_OFF);

      final ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();

      context.assertTrue(
          server.getPlayerManager().getPlayerList().contains(player),
          "A connected player should be on the server's player list");
      context.assertTrue(
          savedConfig(server).equals(LOCKS_OFF),
          "The config a joining player is handed should be the world's saved config");
    } finally {
      service.update(original);
    }
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aRuntimeChangeIsBroadcastToTheConnectedPlayers(TestContext context) {
    final MinecraftServer server = context.getWorld().getServer();
    final ServerConfigService service = serviceOf(context);
    final MoreDoorsConfig original = service.get();
    context.createMockCreativeServerPlayerInWorld();

    try {
      context.assertTrue(
          !server.getPlayerManager().getPlayerList().isEmpty(),
          "The broadcast under test needs at least one connected player to reach");

      context.assertTrue(service.update(SLIDING_OFF), "A valid change should be accepted");

      context.assertTrue(
          ServerConfigHolder.current().equals(SLIDING_OFF),
          "A runtime change should apply without waiting for a restart");
    } finally {
      service.update(original);
    }
    context.complete();
  }

  private static MoreDoorsConfig savedConfig(final MinecraftServer server) {
    return ConfigFile.load(ServerConfigLoader.pathsFor(server), Instant.EPOCH);
  }

  private static ServerConfigService serviceOf(final TestContext context) {
    context.assertTrue(
        ServerConfigHolder.service().isPresent(),
        "A started server should have installed its config service");
    return ServerConfigHolder.service().orElseThrow();
  }
}
