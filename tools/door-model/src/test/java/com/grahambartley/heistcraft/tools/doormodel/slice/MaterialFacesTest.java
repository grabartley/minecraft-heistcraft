package com.grahambartley.heistcraft.tools.doormodel.slice;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

class MaterialFacesTest {

  private static final Set<String> ALL = Set.copyOf(Faces.ORDER);

  private static Object json(final String text) {
    return JsonReader.parse(text);
  }

  @SuppressWarnings("unchecked")
  private static List<Object> list(final String text) {
    return (List<Object>) json(text);
  }

  static Stream<Arguments> faceCases() {
    return Stream.of(
        Arguments.of(
            "@gold.stud",
            "[0,0,0]",
            "[4,1,2]",
            ALL,
            "[0,0,0]",
            "{\"north\":{\"uv\":[4,4.75,6,5.25],\"texture\":\"#t0\"},"
                + "\"south\":{\"uv\":[4,4.75,6,5.25],\"texture\":\"#t0\"},"
                + "\"east\":{\"uv\":[4.75,4.75,5.25,5.25],\"texture\":\"#t0\"},"
                + "\"west\":{\"uv\":[4.75,4.75,5.25,5.25],\"texture\":\"#t0\"},"
                + "\"up\":{\"uv\":[4,4.75,6,5.25],\"texture\":\"#t0\"},"
                + "\"down\":{\"uv\":[4,4.75,6,5.25],\"texture\":\"#t0\"}}",
            "heistcraft:block/door_hardware"),
        Arguments.of(
            "@m:block/pane[1,2,3,4]",
            "[0,0,0]",
            "[2,3,1]",
            Set.of("north", "up"),
            "[0,0,0]",
            "{\"north\":{\"uv\":[1,2,3,4],\"texture\":\"#t0\"},"
                + "\"up\":{\"uv\":[1,2,3,4],\"texture\":\"#t0\"}}",
            "heistcraft:block/pane"),
        Arguments.of(
            "@v:block/glass[2,2,5,5]^",
            "[0,0,0]",
            "[3,3,1]",
            ALL,
            "[0,0,0]",
            "{\"north\":{\"uv\":[5,2,2,5],\"texture\":\"#t0\",\"sampled\":true},"
                + "\"south\":{\"uv\":[2,2,5,5],\"texture\":\"#t0\",\"sampled\":true}}",
            "minecraft:block/glass"),
        Arguments.of(
            "@v:block/oak_planks",
            "[18,3,5]",
            "[22,9,7]",
            ALL,
            "[16,0,0]",
            "{\"north\":{\"uv\":[10,7,14,13],\"texture\":\"#t0\"},"
                + "\"south\":{\"uv\":[2,7,6,13],\"texture\":\"#t0\"},"
                + "\"east\":{\"uv\":[9,7,11,13],\"texture\":\"#t0\"},"
                + "\"west\":{\"uv\":[5,7,7,13],\"texture\":\"#t0\"},"
                + "\"up\":{\"uv\":[2,5,6,7],\"texture\":\"#t0\"},"
                + "\"down\":{\"uv\":[2,5,6,7],\"texture\":\"#t0\"}}",
            "minecraft:block/oak_planks"),
        Arguments.of(
            "@m:block/plank~",
            "[2,0,0]",
            "[6,20,1]",
            Set.of("north", "west", "down"),
            "[0,0,0]",
            "{\"north\":{\"uv\":[16,2,12,6],\"texture\":\"#t0\",\"rotation\":90},"
                + "\"west\":{\"uv\":[16,15,12,16],\"texture\":\"#t0\",\"rotation\":90},"
                + "\"down\":{\"uv\":[1,10,0,14],\"texture\":\"#t0\",\"rotation\":90}}",
            "heistcraft:block/plank"),
        Arguments.of(
            "@m:block/cloth*",
            "[0,0,0]",
            "[1,4,4]",
            Set.of("west", "up"),
            "[0,0,0]",
            "{\"west\":{\"uv\":[0,12,4,16],\"texture\":\"#t0\",\"tintindex\":0},"
                + "\"up\":{\"uv\":[0,0,1,4],\"texture\":\"#t0\",\"tintindex\":0}}",
            "heistcraft:block/cloth"),
        Arguments.of(
            "@iron.flat",
            "[0,0,0]",
            "[0,4,4]",
            ALL,
            "[0,0,0]",
            "{\"east\":{\"uv\":[2,0,4,2],\"texture\":\"#t0\"},"
                + "\"west\":{\"uv\":[2,0,4,2],\"texture\":\"#t0\"}}",
            "heistcraft:block/door_hardware"));
  }

  @ParameterizedTest
  @MethodSource("faceCases")
  void drawsEachKeptFaceFromTheNamedMaterial(
      final String name,
      final String from,
      final String to,
      final Set<String> keep,
      final String shift,
      final String faces,
      final String texture) {
    final Slots slots = new Slots();
    assertEquals(
        json(faces),
        MaterialFaces.faces(
            NamedMaterial.parse(name), list(from), list(to), keep, slots, list(shift)));
    assertEquals(Map.of(texture, "t0"), slots.byTexture());
  }

  @Test
  void addsANewSlotAfterTheOnesAlreadyTaken() {
    final Slots slots = new Slots();
    slots.slot("block/oak");
    final Map<String, Object> faces =
        MaterialFaces.faces(
            NamedMaterial.parse("@iron.bevel"),
            list("[0,0,0]"),
            list("[2,2,2]"),
            Set.of("up"),
            slots,
            list("[0,0,0]"));
    assertEquals(json("{\"up\":{\"uv\":[0.75,0.75,1.25,1.25],\"texture\":\"#t1\"}}"), faces);
  }

  @Test
  void drawsNothingWhenNoFaceIsKept() {
    final Slots slots = new Slots();
    assertEquals(
        Map.of(),
        MaterialFaces.faces(
            NamedMaterial.parse("@iron.bevel"),
            list("[0,0,0]"),
            list("[2,2,2]"),
            Set.of(),
            slots,
            list("[0,0,0]")));
    assertEquals(Map.of(), slots.byTexture());
  }

  @ParameterizedTest
  @CsvSource({
    "0, 3.9, 0.75, 1.25",
    "4, 4, 4, 6",
    "4, 7.5, 4, 6",
    "6, 8, 6.75, 7.25",
    "0, 16, 0.75, 1.25"
  })
  void takesTheWholeSwatchOnlyForAPartFourToEightPixelsLong(
      final long start, final double size, final double lo, final double hi) {
    final Object[] span = MaterialFaces.span(start, size);
    assertEquals(lo, ((Number) span[0]).doubleValue());
    assertEquals(hi, ((Number) span[1]).doubleValue());
  }

  @ParameterizedTest
  @CsvSource({
    "north, 5, 2, 2, 5",
    "south, 2, 2, 5, 5",
    "east, 5, 2, 2, 5",
    "west, 2, 2, 5, 5",
    "up, 2, 2, 5, 5",
    "down, 2, 5, 5, 2"
  })
  void flipsASampledWindowSoEveryFaceShowsItTheRightWayRound(
      final String name, final double u0, final double v0, final double u1, final double v1) {
    assertEquals(List.of(u0, v0, u1, v1), MaterialFaces.sampledUv(name, new double[] {2, 2, 5, 5}));
  }
}
