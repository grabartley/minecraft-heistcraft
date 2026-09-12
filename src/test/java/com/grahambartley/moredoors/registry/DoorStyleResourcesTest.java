package com.grahambartley.moredoors.registry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class DoorStyleResourcesTest {

  private static final Path LANG =
      DoorStyleResources.RESOURCE_ROOT.resolve("assets/more-doors/lang/en_us.json");

  private static List<String> styles() {
    return ModDoors.DEFINITIONS.stream().map(DoorDefinition::name).toList();
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("styles")
  @DisplayName("a declared style ships every resource it needs to appear in the world")
  void aDeclaredStyleShipsEveryResourceItNeeds(final String style) {
    final List<Path> missing = new DoorStyleResources(style).missingFiles();

    assertTrue(missing.isEmpty(), style + " is missing " + missing);
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("styles")
  @DisplayName("a shipped texture still matches the text source it was generated from")
  void aShippedTextureStillMatchesItsSource(final String style) throws IOException {
    for (final Map.Entry<Path, Path> pair :
        new DoorStyleResources(style).spritePairs().entrySet()) {
      final Optional<String> mismatch =
          DoorStyleResources.firstPixelMismatch(pair.getKey(), pair.getValue());

      assertTrue(mismatch.isEmpty(), mismatch.orElse(""));
    }
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("styles")
  @DisplayName("a declared style has a name a player can read")
  void aDeclaredStyleHasATranslatedName(final String style) throws IOException {
    final JsonObject lang =
        new Gson().fromJson(Files.readString(LANG, StandardCharsets.UTF_8), JsonObject.class);
    final String key = new DoorStyleResources(style).translationKey();

    assertTrue(lang.has(key), LANG + " has no " + key);
    assertFalse(lang.get(key).getAsString().isBlank(), key + " is blank");
  }

  @Test
  @DisplayName("every blockstate variant a door can reach names a model that ships")
  void everyBlockstateVariantNamesAModelThatShips() throws IOException {
    for (final String style : styles()) {
      final Path blockstate =
          DoorStyleResources.RESOURCE_ROOT.resolve(
              "assets/more-doors/blockstates/" + style + ".json");
      final JsonObject variants =
          new Gson()
              .fromJson(Files.readString(blockstate, StandardCharsets.UTF_8), JsonObject.class)
              .getAsJsonObject("variants");

      assertEquals(32, variants.size(), style + " should cover facing, half, hinge, and open");
      for (final String key : variants.keySet()) {
        final String model =
            variants.getAsJsonObject(key).get("model").getAsString().replace("more-doors:", "");
        final Path path =
            DoorStyleResources.RESOURCE_ROOT.resolve("assets/more-doors/models/" + model + ".json");

        assertTrue(Files.isRegularFile(path), style + " variant " + key + " wants " + path);
      }
    }
  }
}
