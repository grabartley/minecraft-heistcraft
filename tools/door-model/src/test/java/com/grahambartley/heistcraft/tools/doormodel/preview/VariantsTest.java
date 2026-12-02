package com.grahambartley.heistcraft.tools.doormodel.preview;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VariantsTest {

  private static final Map<String, Object> STATES =
      Docs.map(
          JsonReader.parse(
              "{\"facing=south,open=false\":\"closed\",\"facing=south,open=true\":\"open\","
                  + "\"facing=north\":\"north\"}"));

  @ParameterizedTest
  @CsvSource({"south, false, closed", "south, true, open", "north, true, north"})
  void findsTheFirstVariantMatchingEveryWantedProperty(
      final String facing, final String open, final String expected) {
    final Map<String, String> want = new LinkedHashMap<>();
    want.put("facing", facing);
    want.put("open", open);
    assertEquals(expected, Variants.lookup(STATES, want));
  }

  @Test
  void namesTheWantedPropertiesWhenNothingMatches() {
    final Map<String, String> want = new LinkedHashMap<>();
    want.put("facing", "east");
    want.put("segment", "top");
    final IllegalArgumentException error =
        assertThrows(IllegalArgumentException.class, () -> Variants.lookup(STATES, want));
    assertEquals("no variant for {'facing': 'east', 'segment': 'top'}", error.getMessage());
  }
}
