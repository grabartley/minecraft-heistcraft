package com.grahambartley.heistcraft.tools.doormodel.slice;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class SwingPanelTest {

  private static final String WIDE =
      "\"west\":{\"uv\":[0,0,16,16],\"texture\":\"#panel\"%1$s},"
          + "\"east\":{\"uv\":[16,0,0,16],\"texture\":\"#panel\"%1$s}";
  private static final String EDGES =
      ",\"north\":{\"uv\":[3,0,0,16],\"texture\":\"#panel\"},"
          + "\"south\":{\"uv\":[0,0,3,16],\"texture\":\"#panel\"}";
  private static final String DOWN =
      ",\"down\":{\"uv\":[16,13,0,16],\"texture\":\"#panel\",\"cullface\":\"down\"}";
  private static final String UP =
      ",\"up\":{\"uv\":[16,13,0,16],\"texture\":\"#panel\",\"cullface\":\"up\"}";

  private static Object panel(final boolean turned, final String rest) {
    return JsonReader.parse(
        "{\"from\":[0,0,0],\"to\":[3,16,16],\"faces\":{"
            + WIDE.formatted(turned ? ",\"rotation\":90" : "")
            + rest
            + "}}");
  }

  static Stream<Arguments> panels() {
    return Stream.of(
        Arguments.of("bottom", false, false, panel(false, EDGES + DOWN)),
        Arguments.of("middle", false, false, panel(false, EDGES)),
        Arguments.of("top", false, false, panel(false, EDGES + UP)),
        Arguments.of("bottom", true, false, panel(true, EDGES + DOWN)),
        Arguments.of("middle", true, false, panel(true, EDGES)),
        Arguments.of("top", true, false, panel(true, EDGES + UP)),
        Arguments.of("bottom", false, true, panel(false, "")),
        Arguments.of("middle", false, true, panel(false, "")),
        Arguments.of("top", false, true, panel(false, "")),
        Arguments.of("bottom", true, true, panel(true, "")),
        Arguments.of("middle", true, true, panel(true, "")),
        Arguments.of("top", true, true, panel(true, "")));
  }

  @ParameterizedTest
  @MethodSource("panels")
  void buildsTheThreePixelPanelForEachSegment(
      final String seg, final boolean turned, final boolean framed, final Object expected) {
    assertEquals(expected, SwingPanel.panel(seg, "panel", turned, framed));
  }

  @Test
  void pointsEveryFaceAtTheGivenSlot() {
    assertEquals(
        JsonReader.parse(
            "{\"from\":[0,0,0],\"to\":[3,16,16],\"faces\":{"
                + "\"west\":{\"uv\":[0,0,16,16],\"texture\":\"#t3\"},"
                + "\"east\":{\"uv\":[16,0,0,16],\"texture\":\"#t3\"}}}"),
        SwingPanel.panel("middle", "t3", false, true));
  }

  @Test
  void addsNoEndCapForASegmentNameItDoesNotKnow() {
    assertEquals(panel(false, EDGES), SwingPanel.panel("attic", "panel", false, false));
  }
}
