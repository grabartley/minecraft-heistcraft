package com.grahambartley.heistcraft.tools.doormodel.hatch;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.common.JsonWriter;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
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
  void writesTheSameFileAsThePythonSlicer() throws NoSuchAlgorithmException {
    final String text = JsonWriter.indented(HatchBlockstate.variants("oak_hatch")) + "\n";
    assertEquals(
        "6bd4be6341d6dd78b8d04d4d5413f8a617aa7d43e0c3d2b3d273548c2efd0e97",
        HexFormat.of()
            .formatHex(
                MessageDigest.getInstance("SHA-256")
                    .digest(text.getBytes(StandardCharsets.UTF_8))));
  }

  @Test
  void coversEveryFacingCellAndOpenState() {
    assertEquals(128, variants("oak_hatch").size());
  }

  @Test
  void ordersVariantsByFacingThenColumnThenRowThenShutBeforeOpen() {
    final List<String> keys = List.copyOf(variants("oak_hatch").keySet());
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
}
