package com.grahambartley.heistcraft.client.render.siren;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SirenLightmapPassTest {

  @Test
  @DisplayName("the world pass carries the room's red strength")
  void worldPassIsTinted() {
    assertEquals(0.7, new SirenLightmapPass().strength(5.0, ticks -> 0.7));
  }

  @Test
  @DisplayName("the redraw after the world is untinted, so hand and interface keep their colours")
  void redrawIsUntinted() {
    final SirenLightmapPass pass = new SirenLightmapPass();
    final List<Double> drawn = new ArrayList<>();
    pass.afterWorld(true, () -> drawn.add(pass.strength(5.0, ticks -> 0.7)));
    assertEquals(List.of(0.0), drawn);
    assertEquals(0.7, pass.strength(5.0, ticks -> 0.7));
  }

  @Test
  @DisplayName("with no siren running the lightmap is not redrawn")
  void noRedrawWithoutASiren() {
    final List<Double> drawn = new ArrayList<>();
    new SirenLightmapPass().afterWorld(false, () -> drawn.add(1.0));
    assertEquals(List.of(), drawn);
  }
}
