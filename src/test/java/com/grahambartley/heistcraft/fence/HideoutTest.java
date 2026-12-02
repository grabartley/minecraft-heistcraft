package com.grahambartley.heistcraft.fence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class HideoutTest {

  private static final Path STRUCTURES = Path.of("src/main/resources/data/heistcraft/structure");

  @ParameterizedTest
  @EnumSource(Hideout.class)
  @DisplayName("each hideout ships a template")
  void shipsATemplate(final Hideout hideout) {
    assertTrue(Files.exists(STRUCTURES.resolve(hideout.template().getPath() + ".nbt")));
  }

  @ParameterizedTest
  @EnumSource(Hideout.class)
  @DisplayName("each hideout joins its biome's house pool")
  void joinsTheHousePool(final Hideout hideout) {
    final String biome = hideout.name().toLowerCase();

    assertEquals("minecraft:village/" + biome + "/houses", hideout.houses().getValue().toString());
  }
}
