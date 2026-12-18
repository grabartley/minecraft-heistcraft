package com.grahambartley.heistcraft.tools.doormodel.hatch;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.common.JsonWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HatchBlockstateTest {

  @SuppressWarnings("unchecked")
  private static Map<String, Object> variants(final String style) {
    return (Map<String, Object>) HatchBlockstate.variants(style).get("variants");
  }

  @Test
  void writesTheShippedVaultHatchBlockstate() throws IOException {
    assertEquals(
        Files.readString(
            Path.of("../../src/main/resources/assets/heistcraft/blockstates/vault_hatch.json")),
        JsonWriter.indented(HatchBlockstate.variants("vault_hatch")) + "\n");
  }

  @Test
  void coversEveryFacingCellAndOpenState() {
    assertEquals(128, variants("vault_hatch").size());
  }

  @Test
  void ordersVariantsByFacingThenColumnThenRowThenShutBeforeOpen() {
    final List<String> keys = List.copyOf(variants("vault_hatch").keySet());
    assertEquals(
        List.of(
            "column=first,facing=east,open=false,row=first",
            "column=first,facing=east,open=true,row=first",
            "column=first,facing=east,open=false,row=inner"),
        keys.subList(0, 3));
    assertEquals("column=only,facing=north,open=true,row=only", keys.get(keys.size() - 1));
  }

  @ParameterizedTest
  @CsvSource({
    "'column=first,facing=east,open=false,row=first', heistcraft:block/birch_hatch_first_first, -1",
    "'column=first,facing=east,open=true,row=first', heistcraft:block/birch_hatch_hinge, -1",
    "'column=inner,facing=south,open=false,row=only', heistcraft:block/birch_hatch_inner_only, 90",
    "'column=inner,facing=west,open=false,row=last', heistcraft:block/birch_hatch_inner_last, 180",
    "'column=only,facing=north,open=true,row=only', heistcraft:block/birch_hatch_hinge, 270"
  })
  void pointsEachVariantAtItsCellOrTheHingeTurnedToFace(
      final String key, final String model, final long y) {
    final Map<String, Object> expected =
        y < 0 ? Map.of("model", model) : Map.of("model", model, "y", y);
    assertEquals(expected, variants("birch_hatch").get(key));
  }

  @SuppressWarnings("unchecked")
  @ParameterizedTest
  @CsvSource({"south, 90", "west, 180", "north, 270"})
  void aComposedHatchDrawsOnlyItsHingeTurnedToFace(final String facing, final long y) {
    final Map<String, Object> variants =
        (Map<String, Object>) HatchBlockstate.composed("oak_hatch").get("variants");
    assertEquals(8, variants.size());
    assertEquals(
        Map.of("model", "heistcraft:block/oak_hatch"),
        variants.get("facing=" + facing + ",open=false"));
    assertEquals(
        Map.of("model", "heistcraft:block/oak_hatch_hinge", "y", y),
        variants.get("facing=" + facing + ",open=true"));
  }

  @SuppressWarnings("unchecked")
  @Test
  void anEastFacingComposedHatchDrawsItsHingeUnturned() {
    assertEquals(
        Map.of("model", "heistcraft:block/oak_hatch_hinge"),
        ((Map<String, Object>) HatchBlockstate.composed("oak_hatch").get("variants"))
            .get("facing=east,open=true"));
  }
}
