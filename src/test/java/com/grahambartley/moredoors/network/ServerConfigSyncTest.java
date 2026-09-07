package com.grahambartley.moredoors.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.config.ConfigSerializer;
import com.grahambartley.moredoors.config.KnockingConfig;
import com.grahambartley.moredoors.config.LockConfig;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.MultiBlockConfig;
import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.grahambartley.moredoors.config.SlidingDoorConfig;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.WorldSavePath;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

@ExtendWith(MinecraftBootstrapExtension.class)
class ServerConfigSyncTest {

  private static final MoreDoorsConfig LOCKS_OFF =
      new MoreDoorsConfig(
          MultiBlockConfig.DEFAULT,
          SlidingDoorConfig.DEFAULT,
          new LockConfig(false, false),
          KnockingConfig.DEFAULT);

  private static final MoreDoorsConfig SLIDING_OFF =
      new MoreDoorsConfig(
          MultiBlockConfig.DEFAULT,
          new SlidingDoorConfig(false),
          LockConfig.DEFAULT,
          KnockingConfig.DEFAULT);

  private static final List<Map.Entry<ServerPlayerEntity, MoreDoorsConfig>> SENT =
      new ArrayList<>();

  @TempDir Path worldDirectory;

  private final List<ServerPlayerEntity> connected = new ArrayList<>();

  @BeforeAll
  static void wireSyncOnce() {
    ServerConfigSync.register(
        new ServerConfigBroadcaster((player, config) -> SENT.add(Map.entry(player, config))));
  }

  @BeforeEach
  void reset() {
    SENT.clear();
    connected.clear();
    ServerConfigHolder.clear();
  }

  @AfterEach
  void clearHolder() {
    ServerConfigHolder.clear();
  }

  private MinecraftServer startedServer() {
    final PlayerManager playerManager = mock(PlayerManager.class);
    when(playerManager.getPlayerList()).thenReturn(connected);
    final MinecraftServer server = mock(MinecraftServer.class);
    when(server.getSavePath(WorldSavePath.ROOT)).thenReturn(worldDirectory);
    when(server.getPlayerManager()).thenReturn(playerManager);
    ServerLifecycleEvents.SERVER_STARTING.invoker().onServerStarting(server);
    return server;
  }

  private ServerPlayerEntity join(final MinecraftServer server) {
    final ServerPlayerEntity player = mock(ServerPlayerEntity.class);
    final ServerPlayNetworkHandler handler = mock(ServerPlayNetworkHandler.class);
    handler.player = player;
    connected.add(player);
    ServerPlayConnectionEvents.JOIN.invoker().onPlayReady(handler, null, server);
    return player;
  }

  @Test
  @DisplayName("a starting server installs the service that owns its world's config")
  void startingServerInstallsItsService() {
    startedServer();

    assertTrue(ServerConfigHolder.service().isPresent());
    assertEquals(MoreDoorsConfig.DEFAULT, ServerConfigHolder.current());
  }

  @Test
  @DisplayName("a starting server loads what the world was left configured with")
  void startingServerLoadsTheWorldsConfig() throws IOException {
    writeSavedConfig(LOCKS_OFF);

    startedServer();

    assertEquals(LOCKS_OFF, ServerConfigHolder.current());
  }

  @Test
  @DisplayName("a stopped server leaves no config behind for the next world opened")
  void stoppedServerLeavesNothingBehind() {
    final MinecraftServer server = startedServer();

    ServerLifecycleEvents.SERVER_STOPPED.invoker().onServerStopped(server);

    assertTrue(ServerConfigHolder.service().isEmpty());
    assertEquals(MoreDoorsConfig.DEFAULT, ServerConfigHolder.current());
  }

  @Test
  @DisplayName("a joining player is sent the world's config before they can use a door")
  void joiningPlayerIsSentTheWorldsConfig() throws IOException {
    writeSavedConfig(LOCKS_OFF);
    final MinecraftServer server = startedServer();

    final ServerPlayerEntity player = join(server);

    assertEquals(List.of(Map.entry(player, LOCKS_OFF)), SENT);
  }

  @Test
  @DisplayName("a runtime change reaches every connected player without a reconnect")
  void runtimeChangeReachesEveryConnectedPlayer() {
    final MinecraftServer server = startedServer();
    final ServerPlayerEntity first = join(server);
    final ServerPlayerEntity second = join(server);
    SENT.clear();

    ServerConfigHolder.service().orElseThrow().update(SLIDING_OFF);

    assertEquals(List.of(Map.entry(first, SLIDING_OFF), Map.entry(second, SLIDING_OFF)), SENT);
  }

  @Test
  @DisplayName("a player joining after a change is sent the changed values, not the saved ones")
  void playerJoiningAfterAChangeIsSentTheChangedValues() {
    final MinecraftServer server = startedServer();
    ServerConfigHolder.service().orElseThrow().update(SLIDING_OFF);
    SENT.clear();

    final ServerPlayerEntity player = join(server);

    assertEquals(List.of(Map.entry(player, SLIDING_OFF)), SENT);
  }

  @Test
  @DisplayName("a change that alters nothing is not announced to anybody")
  void unchangedUpdateIsNotAnnounced() {
    final MinecraftServer server = startedServer();
    join(server);
    SENT.clear();

    ServerConfigHolder.service().orElseThrow().update(MoreDoorsConfig.DEFAULT);

    assertEquals(List.of(), SENT);
  }

  private void writeSavedConfig(final MoreDoorsConfig config) throws IOException {
    final Path configPath = worldDirectory.resolve("more-doors").resolve("server-config.json");
    Files.createDirectories(configPath.getParent());
    Files.writeString(configPath, ConfigSerializer.toJson(config));
  }
}
