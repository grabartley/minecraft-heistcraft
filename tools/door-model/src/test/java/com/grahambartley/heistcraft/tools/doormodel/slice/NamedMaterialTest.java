package com.grahambartley.heistcraft.tools.doormodel.slice;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

class NamedMaterialTest {

  @ParameterizedTest
  @ValueSource(strings = {"", "rail", "iron.bevel", " @iron.bevel", "v:block/oak_planks"})
  void ignoresANameThatDoesNotStartWithAnAt(final String name) {
    assertNull(NamedMaterial.parse(name));
  }

  @ParameterizedTest
  @CsvSource({
    "@iron.bevel, 0, 0",
    "@darkiron.flat, 1, 1",
    "@gold.stud, 2, 2",
    "@copper.rough, 3, 3",
    "@brass.bevel, 4, 0",
    "@bronze.flat, 5, 1",
    "@netherite.rough, 6, 3",
    "'@ gold.stud # knob', 2, 2"
  })
  void readsAHardwareSwatchAsMetalAndKind(final String name, final int metal, final int kind) {
    assertEquals(new NamedMaterial.Swatch(metal, kind), NamedMaterial.parse(name));
  }

  @ParameterizedTest
  @CsvSource({
    "@v:block/oak_planks, minecraft:block/oak_planks, false, false",
    "@m:block/door_plank, heistcraft:block/door_plank, false, false",
    "@v:block/oak_planks~, minecraft:block/oak_planks, true, false",
    "@m:block/door_plank~ #turned, heistcraft:block/door_plank, true, false",
    "@m:block/cloth*, heistcraft:block/cloth, false, true",
    "@m:block/cloth~* #folds, heistcraft:block/cloth, true, true"
  })
  void readsAWholeTextureAndWhetherItIsTurnedOrDyed(
      final String name, final String texture, final boolean turned, final boolean dyed) {
    assertEquals(new NamedMaterial.Whole(texture, turned, dyed), NamedMaterial.parse(name));
  }

  static Stream<Arguments> windowCases() {
    return Stream.of(
        Arguments.of(
            "@v:block/glass[2,2,5,5]^", "minecraft:block/glass", new double[] {2, 2, 5, 5}, true),
        Arguments.of(
            "@m:block/pane[1.5,0,3,4.25]",
            "heistcraft:block/pane",
            new double[] {1.5, 0, 3, 4.25},
            false),
        Arguments.of(
            "@v:block/glass[12,12,14,14]^ # glint",
            "minecraft:block/glass",
            new double[] {12, 12, 14, 14},
            true),
        Arguments.of("@x:pane[0,0,1,1]", "heistcraft:pane", new double[] {0, 0, 1, 1}, false));
  }

  @ParameterizedTest
  @MethodSource("windowCases")
  void readsAWindowOfATextureAndWhetherItIsSampled(
      final String name, final String texture, final double[] area, final boolean sampled) {
    final NamedMaterial.Window window =
        assertInstanceOf(NamedMaterial.Window.class, NamedMaterial.parse(name));
    assertEquals(texture, window.texture());
    assertArrayEquals(area, window.area());
    assertEquals(sampled, window.sampled());
  }

  @ParameterizedTest
  @ValueSource(strings = {"@gold", "@gold.shiny", "@tin.flat", "@iron.bevel.stud", "@"})
  void rejectsATagThatIsNoKnownSwatch(final String name) {
    assertThrows(IllegalArgumentException.class, () -> NamedMaterial.parse(name));
  }

  @ParameterizedTest
  @ValueSource(strings = {"@m:block/cloth*~", "@v:block/white_wool*~ #folds"})
  void rejectsADyedMarkBeforeATurnedOne(final String name) {
    assertThrows(IllegalArgumentException.class, () -> NamedMaterial.parse(name));
  }
}
