package com.grahambartley.heistcraft.tools.doormodel.slice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class QuadSplitTest {

  private static final Set<String> BORDERED = Set.of("#b");

  private static Object json(final String text) {
    return JsonReader.parse(text);
  }

  @SuppressWarnings("unchecked")
  private static List<Object> list(final String text) {
    return (List<Object>) json(text);
  }

  @SuppressWarnings("unchecked")
  private static Map<String, Object> map(final String text) {
    return (Map<String, Object>) json(text);
  }

  static Stream<Arguments> spanCases() {
    return Stream.of(
        Arguments.of("[0,8]", "[[0,8]]"),
        Arguments.of("[2,6]", "[[2,6]]"),
        Arguments.of("[0.5,8.5]", "[[0.5,8.5]]"),
        Arguments.of("[0,16]", "[[0,8],[8,16]]"),
        Arguments.of("[2,14]", "[[2,8],[8,14]]"),
        Arguments.of("[3,12]", "[[3,8],[8,12]]"),
        Arguments.of("[-4,20]", "[[-4,0],[0,8],[8,16],[16,20]]"),
        Arguments.of("[0,24]", "[[0,8],[8,16],[16,24]]"));
  }

  @ParameterizedTest
  @MethodSource("spanCases")
  void cutsARunLongerThanAQuadAtEveryEightPixelLine(final String range, final String expected) {
    final List<Object> ends = list(range);
    final List<List<Object>> spans =
        QuadSplit.spans(ends.get(0), ends.get(1)).stream().map(Arrays::asList).toList();
    assertEquals(json(expected), spans);
  }

  static Stream<Arguments> windowCases() {
    return Stream.of(
        Arguments.of(2L, 6L, false, new QuadSplit.Window(0, 2L, 6L)),
        Arguments.of(10L, 14L, false, new QuadSplit.Window(1, 2L, 6L)),
        Arguments.of(6L, 10L, false, new QuadSplit.Window(0, 4L, 8L)),
        Arguments.of(0L, 8L, false, new QuadSplit.Window(0, 0L, 8L)),
        Arguments.of(2L, 6L, true, new QuadSplit.Window(1, 2L, 6L)),
        Arguments.of(8L, 16L, true, new QuadSplit.Window(0, 0L, 8L)),
        Arguments.of(1.5, 3.0, false, new QuadSplit.Window(0, 1.5, 3.0)));
  }

  @ParameterizedTest
  @MethodSource("windowCases")
  void placesARunInsideTheEightPixelWindowOfItsQuad(
      final Object lo, final Object hi, final boolean reversed, final QuadSplit.Window window) {
    assertEquals(window, QuadSplit.window(lo, hi, reversed));
  }

  static Stream<Arguments> uvCases() {
    return Stream.of(
        Arguments.of("north", "[0,0,0]", "[8,8,2]", "[4,4,12,12]"),
        Arguments.of("north", "[8,0,0]", "[16,8,2]", "[12,12,4,4]"),
        Arguments.of("up", "[2,0,10]", "[6,2,14]", "[10,10,6,6]"),
        Arguments.of("east", "[0,3,1]", "[2,8,6.5]", "[5.5,4,11,9]"));
  }

  @ParameterizedTest
  @MethodSource("uvCases")
  void mirrorsTheWindowOnEveryOtherQuadOfTheCheckerboard(
      final String name, final String from, final String to, final String expected) {
    assertEquals(list(expected), QuadSplit.uv(name, list(from), list(to)));
  }

  @Test
  void splitsABorderedPanelIntoFourQuadsWithTheirOwnUvs() {
    final Map<String, Object> panel =
        map(
            "{\"from\":[0,0,0],\"to\":[16,16,2],\"name\":\"p\",\"faces\":{"
                + "\"north\":{\"uv\":[0,0,16,16],\"texture\":\"#b\",\"rotation\":90},"
                + "\"south\":{\"uv\":[0,0,16,16],\"texture\":\"#b\"}}}");
    assertEquals(
        json(
            "[{\"from\":[0,0,0],\"to\":[8,8,2],\"faces\":{\"north\":{\"uv\":[4,4,12,12],"
                + "\"texture\":\"#b\"},\"south\":{\"uv\":[12,12,4,4],\"texture\":\"#b\"}},"
                + "\"name\":\"p\"},"
                + "{\"from\":[0,8,0],\"to\":[8,16,2],\"faces\":{\"north\":{\"uv\":[12,12,4,4],"
                + "\"texture\":\"#b\"},\"south\":{\"uv\":[4,4,12,12],\"texture\":\"#b\"}},"
                + "\"name\":\"p\"},"
                + "{\"from\":[8,0,0],\"to\":[16,8,2],\"faces\":{\"north\":{\"uv\":[12,12,4,4],"
                + "\"texture\":\"#b\"},\"south\":{\"uv\":[4,4,12,12],\"texture\":\"#b\"}},"
                + "\"name\":\"p\"},"
                + "{\"from\":[8,8,0],\"to\":[16,16,2],\"faces\":{\"north\":{\"uv\":[4,4,12,12],"
                + "\"texture\":\"#b\"},\"south\":{\"uv\":[12,12,4,4],\"texture\":\"#b\"}},"
                + "\"name\":\"p\"}]"),
        QuadSplit.split(panel, BORDERED));
  }

  @Test
  void dropsInnerQuadsThatShowNoFace() {
    final Map<String, Object> rail =
        map(
            "{\"from\":[0,0,0],\"to\":[24,2,2],\"faces\":{"
                + "\"east\":{\"uv\":[0,0,2,2],\"texture\":\"#b\"},"
                + "\"west\":{\"uv\":[0,0,2,2],\"texture\":\"#b\"}}}");
    assertEquals(
        json(
            "[{\"from\":[0,0,0],\"to\":[8,2,2],\"faces\":{\"west\":{\"uv\":[12,6,10,4],"
                + "\"texture\":\"#b\"}}},"
                + "{\"from\":[16,0,0],\"to\":[24,2,2],\"faces\":{\"east\":{\"uv\":[10,10,12,12],"
                + "\"texture\":\"#b\"}}}]"),
        QuadSplit.split(rail, BORDERED));
  }

  @Test
  void keepsACubeWholeWhenNoFaceIsBordered() {
    final Map<String, Object> cube =
        map(
            "{\"from\":[0,0,0],\"to\":[16,16,2],\"faces\":{"
                + "\"north\":{\"uv\":[0,0,16,16],\"texture\":\"#t0\"}}}");
    final List<Map<String, Object>> out = QuadSplit.split(cube, BORDERED);
    assertEquals(1, out.size());
    assertSame(cube, out.get(0));
  }

  @Test
  void keepsASampledCubeWholeAndDropsTheSampledMark() {
    final Map<String, Object> cube =
        map(
            "{\"from\":[0,0,0],\"to\":[16,16,1],\"faces\":{"
                + "\"north\":{\"uv\":[5,2,2,5],\"texture\":\"#b\",\"sampled\":true},"
                + "\"south\":{\"uv\":[2,2,5,5],\"texture\":\"#b\",\"sampled\":true}}}");
    assertEquals(
        json(
            "[{\"from\":[0,0,0],\"to\":[16,16,1],\"faces\":{"
                + "\"north\":{\"uv\":[5,2,2,5],\"texture\":\"#b\"},"
                + "\"south\":{\"uv\":[2,2,5,5],\"texture\":\"#b\"}}}]"),
        QuadSplit.split(cube, BORDERED));
    assertEquals(
        true,
        ((Map<?, ?>) ((Map<?, ?>) cube.get("faces")).get("north")).get("sampled"),
        "the source cube keeps its mark");
  }

  @Test
  void refusesACubeThatMixesABorderedTextureWithAnother() {
    final Map<String, Object> cube =
        map(
            "{\"from\":[0,0,0],\"to\":[16,16,2],\"faces\":{"
                + "\"north\":{\"uv\":[0,0,16,16],\"texture\":\"#b\"},"
                + "\"south\":{\"uv\":[0,0,16,16],\"texture\":\"#t0\"}}}");
    assertThrows(IllegalStateException.class, () -> QuadSplit.split(cube, BORDERED));
  }

  @Test
  void roundsEveryValueToFourPlacesAndWholeNumbersToIntegers() {
    assertEquals(
        List.of(1L, 2.1235, 3L, -0.5), QuadSplit.roundAll(List.of(1L, 2.12345678, 3.0, -0.5)));
  }
}
