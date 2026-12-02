package com.grahambartley.heistcraft.locksmith;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class LocksmithShopTest {

  private static final Path STRUCTURES = Path.of("src/main/resources/data/heistcraft/structure");

  @ParameterizedTest
  @EnumSource(LocksmithShop.class)
  @DisplayName("each shop ships a template")
  void shipsATemplate(final LocksmithShop shop) {
    assertTrue(Files.exists(STRUCTURES.resolve(shop.template().getPath() + ".nbt")));
  }

  @ParameterizedTest
  @EnumSource(LocksmithShop.class)
  @DisplayName("each shop joins its biome's house pool")
  void joinsTheHousePool(final LocksmithShop shop) {
    final String biome = shop.name().toLowerCase();

    assertEquals("minecraft:village/" + biome + "/houses", shop.houses().getValue().toString());
  }
}
