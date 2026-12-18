package com.grahambartley.heistcraft.client.gui.gunsmith;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.gunsmith.menu.GunsmithTab;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class GunsmithTexturesTest {

  @ParameterizedTest
  @EnumSource(GunsmithTab.class)
  @DisplayName("each tab has its own shipped background texture")
  void backgrounds(final GunsmithTab tab) {
    final String path = GunsmithTextures.background(tab).getPath();
    assertEquals("textures/gui/gunsmith_bench/" + tab.id() + ".png", path);
    assertTrue(Files.exists(Path.of("src/main/resources/assets/heistcraft").resolve(path)));
  }

  @Test
  @DisplayName("tabs use the creative inventory's top tab sprites, numbered from 1")
  void tabSprites() {
    assertEquals(
        "minecraft:container/creative_inventory/tab_top_selected_1",
        GunsmithTextures.tab(0, true).toString());
    assertEquals(
        "minecraft:container/creative_inventory/tab_top_unselected_3",
        GunsmithTextures.tab(2, false).toString());
  }
}
