package com.grahambartley.heistcraft.tools.doormodel.slice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class FaceCullTest {

  private static final List<String> ALL = List.of("north", "south", "east", "west", "up", "down");
  private static final String ROTATION =
      ",\"rotation\":{\"origin\":[0,0,0],\"axis\":\"y\",\"angle\":45,\"rescale\":false}";

  private static Map<String, Object> box(
      final String from, final String to, final String texture, final List<String> names) {
    return box(from, to, texture, names, "");
  }

  @SuppressWarnings("unchecked")
  private static Map<String, Object> box(
      final String from,
      final String to,
      final String texture,
      final List<String> names,
      final String extra) {
    final List<String> faces = new ArrayList<>();
    for (final String name : names) {
      faces.add("\"%s\":{\"uv\":[0,0,1,1],\"texture\":\"#%s\"}".formatted(name, texture));
    }
    return (Map<String, Object>)
        JsonReader.parse(
            "{\"from\":%s,\"to\":%s,\"faces\":{%s}%s}"
                .formatted(from, to, String.join(",", faces), extra));
  }

  private static Map<String, Object> box(final String from, final String to, final String tex) {
    return box(from, to, tex, ALL);
  }

  private static Slots slots(final String... pairs) {
    final Slots slots = new Slots();
    for (int i = 0; i < pairs.length; i += 2) {
      slots.put(pairs[i], pairs[i + 1]);
    }
    return slots;
  }

  @SuppressWarnings("unchecked")
  private static List<String> faces(final Map<String, Object> e) {
    return List.copyOf(((Map<String, Object>) e.get("faces")).keySet());
  }

  static Stream<Arguments> scenes() {
    final Slots oak = slots("block/oak", "t0");
    return Stream.of(
        Arguments.of(
            "touching",
            List.of(box("[0,0,0]", "[4,16,16]", "t0"), box("[4,0,0]", "[8,16,16]", "t0")),
            oak,
            List.of(
                List.of("north", "south", "west", "up", "down"),
                List.of("north", "south", "east", "up", "down"))),
        Arguments.of(
            "partial",
            List.of(box("[0,0,0]", "[4,16,16]", "t0"), box("[4,0,0]", "[8,8,16]", "t0")),
            oak,
            List.of(ALL, List.of("north", "south", "east", "up", "down"))),
        Arguments.of(
            "clear next to opaque",
            List.of(box("[0,0,0]", "[4,16,16]", "t1"), box("[4,0,0]", "[8,16,16]", "t0")),
            slots("block/oak", "t0", "minecraft:block/glass", "t1"),
            List.of(List.of("west"), ALL)),
        Arguments.of(
            "ice on the seams",
            List.of(box("[2,0,0]", "[4,16,16]", "t0")),
            slots("minecraft:block/ice", "t0"),
            List.of(List.of("east", "west"))),
        Arguments.of(
            "opaque on the seams", List.of(box("[2,0,0]", "[4,16,16]", "t0")), oak, List.of(ALL)),
        Arguments.of(
            "rotated neighbour",
            List.of(
                box("[0,0,0]", "[4,16,16]", "t0"),
                box("[4,0,0]", "[8,16,16]", "t0", ALL, ROTATION)),
            oak,
            List.of(ALL, ALL)),
        Arguments.of(
            "swallowed",
            List.of(box("[0,0,0]", "[8,16,16]", "t0"), box("[2,2,2]", "[4,4,4]", "t0")),
            oak,
            List.of(ALL)),
        Arguments.of(
            "embedded sheet",
            List.of(
                box("[0,0,0]", "[8,16,16]", "t0"),
                box("[2,0,0]", "[4,16,16]", "t0", List.of("west", "east"))),
            oak,
            List.of(ALL)));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("scenes")
  void dropsTheFacesThePythonCullDropped(
      final String scene,
      final List<Map<String, Object>> elements,
      final Slots slots,
      final List<List<String>> kept) {
    final List<Map<String, Object>> out = FaceCull.cull(elements, slots);
    assertEquals(kept, out.stream().map(FaceCullTest::faces).toList());
  }

  @Test
  void keepsTheFaceDataAndTheRotationOfWhatItKeeps() {
    final Map<String, Object> turned = box("[4,0,0]", "[8,16,16]", "t0", ALL, ROTATION);
    final List<Map<String, Object>> out =
        FaceCull.cull(List.of(box("[0,0,0]", "[4,16,16]", "t0"), turned), slots("block/oak", "t0"));
    assertSame(turned, out.get(1));
    assertEquals(box("[4,0,0]", "[8,16,16]", "t0", ALL, ROTATION), turned);
    assertEquals(
        JsonReader.parse("{\"uv\":[0,0,1,1],\"texture\":\"#t0\"}"),
        ((Map<?, ?>) out.get(0).get("faces")).get("north"));
  }

  @Test
  void returnsNothingForNoElements() {
    assertEquals(List.of(), FaceCull.cull(List.of(), new Slots()));
  }

  static Stream<Arguments> seams() {
    return Stream.of(
        Arguments.of("[2,0,0]", "[4,16,16]", Set.of("north", "south", "up", "down")),
        Arguments.of("[0,1,1]", "[16,15,15]", Set.of()),
        Arguments.of("[0,0,1]", "[16,8,15]", Set.of("down")),
        Arguments.of("[0,8,4]", "[16,16,16]", Set.of("up", "south")));
  }

  @ParameterizedTest
  @MethodSource("seams")
  void findsTheFacesThatLieOnAYOrZCellSeam(
      final String from, final String to, final Set<String> onSeam) {
    final Map<String, Object> e = box(from, to, "t0");
    for (final String name : ALL) {
      assertEquals(onSeam.contains(name), FaceCull.onSeam(e, name), name);
    }
  }

  @Test
  void looksClearWhenAnyFaceUsesAClearSlot() {
    final Map<String, Object> e = box("[0,0,0]", "[1,1,1]", "t1", List.of("north"));
    assertEquals(true, FaceCull.looksClear(e, Set.of("#t1")));
    assertEquals(false, FaceCull.looksClear(e, Set.of("#t0")));
    assertEquals(false, FaceCull.looksClear(e, Set.of()));
  }

  static Stream<Arguments> burials() {
    return Stream.of(
        Arguments.of("east", "[4,0,0]", "[8,16,16]", true),
        Arguments.of("east", "[3,0,0]", "[8,16,16]", true),
        Arguments.of("east", "[5,0,0]", "[8,16,16]", false),
        Arguments.of("east", "[4,0,0]", "[8,16,8]", false),
        Arguments.of("east", "[4,-1,-1]", "[8,17,17]", true),
        Arguments.of("west", "[-4,0,0]", "[0,16,16]", true),
        Arguments.of("west", "[0,0,0]", "[4,16,16]", false),
        Arguments.of("west", "[-4,0,0]", "[-1,16,16]", false),
        Arguments.of("up", "[0,16,0]", "[4,20,16]", true),
        Arguments.of("down", "[0,-4,0]", "[4,0,16]", true),
        Arguments.of("north", "[0,0,-2]", "[4,16,0]", true),
        Arguments.of("south", "[0,0,16]", "[4,16,18]", true),
        Arguments.of("south", "[0,0,15]", "[4,16,16]", false));
  }

  @ParameterizedTest
  @MethodSource("burials")
  void buriesAFaceOnlyWhenOneCubeCoversAllOfItOnTheSideItLooksTo(
      final String name, final String from, final String to, final boolean buried) {
    final Map<String, Object> a = box("[0,0,0]", "[4,16,16]", "t0");
    assertEquals(buried, FaceCull.buried(a, name, List.of(box(from, to, "t0"))));
  }

  @Test
  void treatsIceAndGlassAsTheClearTextures() {
    final Slots slots =
        slots("minecraft:block/ice", "t0", "minecraft:block/glass", "t1", "block/oak", "t2");
    final List<Map<String, Object>> out =
        FaceCull.cull(
            List.of(
                box("[2,0,0]", "[4,16,16]", "t0"),
                box("[6,0,0]", "[8,16,16]", "t1"),
                box("[10,0,0]", "[12,16,16]", "t2")),
            slots);
    assertEquals(
        List.of(List.of("east", "west"), List.of("east", "west"), ALL),
        out.stream().map(FaceCullTest::faces).toList());
  }
}
