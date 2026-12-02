package com.grahambartley.heistcraft.tools.doormodel.slice;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class HeadCutTest {

  private static final String FACE = "{\"uv\":[0,0,1,1],\"texture\":\"#t0\"}";

  @SuppressWarnings("unchecked")
  private static Map<String, Object> element(final Object top, final String... faces) {
    final StringBuilder text = new StringBuilder();
    for (final String face : faces) {
      text.append(text.isEmpty() ? "" : ",").append('"').append(face).append("\":").append(FACE);
    }
    return (Map<String, Object>)
        JsonReader.parse("{\"from\":[0,0,0],\"to\":[3,%s,2],\"faces\":{%s}}".formatted(top, text));
  }

  @SuppressWarnings("unchecked")
  private static List<String> faces(final Map<String, Object> e) {
    return List.copyOf(((Map<String, Object>) e.get("faces")).keySet());
  }

  static Stream<Arguments> tops() {
    return Stream.of(
        Arguments.of(0.25, "10", List.of("north")),
        Arguments.of(0.25, "12", List.of("north")),
        Arguments.of(0.25, "12.0000005", List.of("north")),
        Arguments.of(0.25, "12.01", List.of("north", "down")),
        Arguments.of(0.25, "16", List.of("north", "down")),
        Arguments.of(0.5, "8", List.of("north")),
        Arguments.of(0.5, "9", List.of("north", "down")),
        Arguments.of(1.0, "0", List.of("north")),
        Arguments.of(0.0, "16", List.of("north")));
  }

  @ParameterizedTest
  @MethodSource("tops")
  void dropsTheDownFaceOfACubeThatEndsBelowTheHeadLine(
      final double head, final String top, final List<String> kept) {
    final List<Map<String, Object>> out =
        HeadCut.apply(new ArrayList<>(List.of(element(top, "north", "down"))), head);
    assertEquals(1, out.size());
    assertEquals(kept, faces(out.get(0)));
  }

  @Test
  void dropsACubeLeftWithNoFaces() {
    final Map<String, Object> lip = element("10", "down");
    final Map<String, Object> tall = element("14", "down");
    final Map<String, Object> low = element("6", "north", "down");
    assertEquals(List.of(tall, low), HeadCut.apply(List.of(lip, tall, low), 0.25));
    assertEquals(List.of("north"), faces(low));
  }

  @Test
  void keepsACubeWithoutADownFaceAsItIs() {
    final Map<String, Object> e = element("4", "north", "up");
    assertEquals(List.of(element("4", "north", "up")), HeadCut.apply(List.of(e), 0.25));
  }

  @Test
  void dropsACubeThatAlreadyHadNoFaces() {
    assertEquals(List.of(), HeadCut.apply(List.of(element("14")), 0.25));
  }

  @Test
  void returnsNothingForNoElements() {
    assertEquals(List.of(), HeadCut.apply(List.of(), 0.25));
  }
}
