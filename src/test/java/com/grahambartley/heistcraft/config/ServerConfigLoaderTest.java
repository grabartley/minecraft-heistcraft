package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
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
        worldDirectory.resolve("heistcraft").resolve("server-config.json"),
        ServerConfigLoader.pathsFor(serverSavingTo(worldDirectory)).getServerConfigPath());
  }

  @Test
  @DisplayName("the service is handed over already loaded, so nothing reads it before it is ready")
  void serviceIsHandedOverAlreadyLoaded() {
    final HeistCraftConfig config =
        HeistCraftConfig.DEFAULT.withMultiBlock(
            new MultiBlockConfig(
                MultiBlockConfig.DEFAULT_MIN_DOOR_HEIGHT,
                2,
                MultiBlockConfig.DEFAULT_MIN_DOOR_WIDTH,
                1,
                false));
    ConfigFile.save(ServerConfigLoader.pathsFor(serverSavingTo(worldDirectory)), config);

    assertEquals(
        config, ServerConfigLoader.serviceFor(serverSavingTo(worldDirectory), c -> {}).get());
  }
}
