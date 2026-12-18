package com.grahambartley.heistcraft.tools.doormodel.slice;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SwingPanelTest {

  private static final String SIDES =
      "\"west\":{\"uv\":[0,0,16,16],\"texture\":\"#%1$s\"},"
          + "\"east\":{\"uv\":[16,0,0,16],\"texture\":\"#%1$s\"},"
          + "\"north\":{\"uv\":[3,0,0,16],\"texture\":\"#%1$s\"},"
          + "\"south\":{\"uv\":[0,0,3,16],\"texture\":\"#%1$s\"}";

  private static Object panel(final String slot, final String cap) {
    return JsonReader.parse(
        "{\"from\":[0,0,0],\"to\":[3,16,16],\"faces\":{"
            + SIDES.formatted(slot)
            + (cap.isEmpty()
                ? ""
                : ",\"%1$s\":{\"uv\":[16,13,0,16],\"texture\":\"#panel\",\"cullface\":\"%1$s\"}"
                    .formatted(cap))
            + "}}");
  }

  @ParameterizedTest
  @CsvSource({"bottom, down", "middle, ''", "top, up", "attic, ''"})
  void capsOnlyTheEndOfTheDoorASegmentSitsAt(final String seg, final String cap) {
    assertEquals(panel("panel", cap), SwingPanel.panel(seg, "panel"));
  }

  @Test
  void pointsEveryFaceAtTheGivenSlot() {
    assertEquals(panel("t3", ""), SwingPanel.panel("middle", "t3"));
  }
}
