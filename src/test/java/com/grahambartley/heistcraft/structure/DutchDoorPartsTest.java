package com.grahambartley.heistcraft.structure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

class DutchDoorPartsTest {

  private static final Path RECIPE = Path.of("tools/door-model/recipes/dutch_door.json");
  private static final int PIXELS = 16;

  private static Stream<Arguments> heights() {
    return Stream.of(
        Arguments.of(2, 1, 1),
        Arguments.of(3, 1, 2),
        Arguments.of(4, 2, 2),
        Arguments.of(5, 2, 3),
        Arguments.of(6, 3, 3));
  }

  @ParameterizedTest(name = "{0} high")
  @MethodSource("heights")
  @DisplayName("the upper part is the top half rounded down, and never less than one block")
  void theUpperPartIsTheTopHalfRoundedDown(
      final int height, final int upperRows, final int firstUpperRow) {
    assertEquals(upperRows, DutchDoorParts.upperRows(height));
    assertEquals(firstUpperRow, DutchDoorParts.firstUpperRow(height));
  }

  @ParameterizedTest(name = "{0} high")
  @MethodSource("heights")
  @DisplayName("every row belongs to exactly the part its height puts it in")
  void everyRowBelongsToOnePart(final int height, final int upperRows, final int firstUpperRow) {
    for (int row = 0; row < height; row++) {
      assertEquals(row >= firstUpperRow, DutchDoorParts.isUpper(row, height), "row " + row);
    }
  }

  @Test
  @DisplayName("a door one block tall cannot be split")
  void aDoorOneBlockTallCannotBeSplit() {
    assertThrows(IllegalArgumentException.class, () -> DutchDoorParts.upperRows(1));
  }

  @ParameterizedTest(name = "{0} high")
  @ValueSource(ints = {2, 3, 4, 5})
  @DisplayName("the door model splits and carries its shelf where the halves part")
  void theDoorModelSplitsWhereTheHalvesPart(final int height) throws IOException {
    final JsonObject recipe = JsonParser.parseString(Files.readString(RECIPE)).getAsJsonObject();
    final double split = DutchDoorParts.firstUpperRow(height) * PIXELS;
    final JsonObject rails = recipe.getAsJsonObject("layout").getAsJsonObject("rails");
    assertEquals(split, byHeight(rails.get("at"), height));
    final JsonObject shelf =
        recipe.getAsJsonArray("parts").asList().stream()
            .map(JsonElement::getAsJsonObject)
            .filter(part -> part.get("material").getAsString().equals("@v:block/stripped_oak_log"))
            .findFirst()
            .orElseThrow();
    assertEquals(
        split, byHeight(shelf.get("at"), height) + shelf.get("thickness").getAsDouble() / 2);
  }

  private static double byHeight(final JsonElement rule, final int height) {
    final JsonArray values =
        rule.getAsJsonObject().getAsJsonArray("values").get(height - 1).getAsJsonArray();
    assertEquals(1, values.size());
    return values.get(0).getAsDouble();
  }
}
