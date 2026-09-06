package com.grahambartley.moredoors.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import java.nio.file.Path;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.WorldSavePath;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

@ExtendWith(MinecraftBootstrapExtension.class)
class ServerConfigLoaderTest {

  @TempDir Path worldDirectory;

  private MinecraftServer serverSavingTo(final Path directory) {
    final MinecraftServer server = mock(MinecraftServer.class);
    when(server.getSavePath(WorldSavePath.ROOT)).thenReturn(directory);
    return server;
  }

  @Test
  @DisplayName("config is resolved from the save root, so it travels with the world folder")
  void pathsComeFromTheSaveRoot() {
    assertEquals(
        worldDirectory.resolve("more-doors").resolve("server-config.json"),
        ServerConfigLoader.pathsFor(serverSavingTo(worldDirectory)).getServerConfigPath());
  }

  @Test
  @DisplayName("a world opened for the first time starts its service on the defaults")
  void firstOpenStartsOnDefaults() {
    assertEquals(
        MoreDoorsConfig.DEFAULT,
        ServerConfigLoader.serviceFor(serverSavingTo(worldDirectory), config -> {}).get());
  }

  @Test
  @DisplayName("a saved config is already loaded by the time the service is handed over")
  void savedConfigIsLoadedBeforeHandover() {
    final MoreDoorsConfig config =
        new MoreDoorsConfig(
            new MultiBlockConfig(2, 1, false),
            SlidingDoorConfig.DEFAULT,
            LockConfig.DEFAULT,
            KnockingConfig.DEFAULT);
    ConfigFile.save(ServerConfigLoader.pathsFor(serverSavingTo(worldDirectory)), config);

    assertEquals(
        config, ServerConfigLoader.serviceFor(serverSavingTo(worldDirectory), c -> {}).get());
  }

  @Test
  @DisplayName("two worlds load independent configuration")
  void twoWorldsLoadIndependently() {
    final Path otherWorld = worldDirectory.resolve("other");
    ConfigFile.save(
        ServerConfigLoader.pathsFor(serverSavingTo(worldDirectory)),
        new MoreDoorsConfig(
            MultiBlockConfig.DEFAULT,
            SlidingDoorConfig.DEFAULT,
            new LockConfig(false, false),
            KnockingConfig.DEFAULT));

    assertEquals(
        MoreDoorsConfig.DEFAULT.locks(),
        ServerConfigLoader.serviceFor(serverSavingTo(otherWorld), config -> {}).get().locks());
  }
}
