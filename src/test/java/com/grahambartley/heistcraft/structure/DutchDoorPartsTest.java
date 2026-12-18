package com.grahambartley.heistcraft.structure;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.leaf.DutchRows;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class DutchDoorPartsTest {

  private static final Path RECIPE = Path.of("tools/door-model/recipes/dutch_door.json");
  private static final int PIXELS = 16;

  @ParameterizedTest(name = "{0} high")
  @CsvSource({"2,1", "3,2", "5,3", "9,5"})
  @DisplayName("a Dutch door swings as a lower band and an upper band that meet at the split")
  void aDutchDoorSwingsAsTwoBands(final int height, final int firstUpperRow) {
    assertEquals(
        List.of(
            new LeafBand(0, firstUpperRow), new LeafBand(firstUpperRow, height - firstUpperRow)),
        DutchDoorParts.bands(height));
  }

  @ParameterizedTest(name = "{0} high")
  @ValueSource(ints = {2, 3, 4, 5})
  @DisplayName("the door model splits and carries its shelf where the halves part")
  void theDoorModelSplitsWhereTheHalvesPart(final int height) throws IOException {
    final JsonObject recipe = JsonParser.parseString(Files.readString(RECIPE)).getAsJsonObject();
    final double split = DutchRows.firstUpperRow(height) * PIXELS;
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
