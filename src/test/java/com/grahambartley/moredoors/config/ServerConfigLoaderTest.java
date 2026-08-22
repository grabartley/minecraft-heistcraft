package com.grahambartley.moredoors.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import java.nio.file.Path;
import net.minecraft.util.WorldSavePath;
import net.minecraft.world.level.storage.LevelStorage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

@ExtendWith(MinecraftBootstrapExtension.class)
class ServerConfigLoaderTest {

  @TempDir Path worldDirectory;

  private LevelStorage.Session sessionFor(final Path directory) {
    final LevelStorage.Session session = mock(LevelStorage.Session.class);
    when(session.getDirectory(WorldSavePath.ROOT)).thenReturn(directory);
    return session;
  }

  @Test
  @DisplayName("config is resolved from the save root, so it travels with the world folder")
  void pathsComeFromTheSaveRoot() {
    assertEquals(
        worldDirectory.resolve("more-doors").resolve("server-config.json"),
        ServerConfigLoader.pathsFor(sessionFor(worldDirectory)).getServerConfigPath());
  }

  @Test
  @DisplayName("a world opened for the first time loads the defaults")
  void firstOpenLoadsDefaults() {
    assertEquals(MoreDoorsConfig.DEFAULT, ServerConfigLoader.loadFrom(sessionFor(worldDirectory)));
  }

  @Test
  @DisplayName("a saved config is what the next server start loads")
  void savedConfigIsLoadedOnNextStart() {
    final MoreDoorsConfig config =
        new MoreDoorsConfig(
            new MultiBlockConfig(2, 1, false),
            SlidingDoorConfig.DEFAULT,
            LockConfig.DEFAULT,
            KnockingConfig.DEFAULT);
    ConfigFile.save(ServerConfigLoader.pathsFor(sessionFor(worldDirectory)), config);

    assertEquals(config, ServerConfigLoader.loadFrom(sessionFor(worldDirectory)));
  }

  @Test
  @DisplayName("two worlds load independent configuration")
  void twoWorldsLoadIndependently() {
    final Path otherWorld = worldDirectory.resolve("other");
    ConfigFile.save(
        ServerConfigLoader.pathsFor(sessionFor(worldDirectory)),
        new MoreDoorsConfig(
            MultiBlockConfig.DEFAULT,
            SlidingDoorConfig.DEFAULT,
            new LockConfig(false, false),
            KnockingConfig.DEFAULT));

    assertEquals(
        MoreDoorsConfig.DEFAULT.locks(),
        ServerConfigLoader.loadFrom(sessionFor(otherWorld)).locks());
  }
}
