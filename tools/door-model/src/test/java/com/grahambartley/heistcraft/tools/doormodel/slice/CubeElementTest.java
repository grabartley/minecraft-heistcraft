package com.grahambartley.heistcraft.tools.doormodel.slice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class CubeElementTest {

  private static final String STUD =
      "{\"name\":\"@iron.bevel\",\"from\":[0,0,0],\"to\":[2,2,2],\"origin\":[1,1,1]}";

  private static final String TURNED =
      "{\"name\":\"@v:block/oak_planks\",\"from\":[16,16,0],\"to\":[32,32,2],"
          + "\"origin\":[24,24,1],\"rotation\":[0,%s,0],\"rescale\":%s}";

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

  private static Map<String, Object> turned(final String angle, final String rescale) {
    return map(TURNED.formatted(angle, rescale));
  }

  private static Map<String, Object> element(
      final Map<String, Object> cube, final Set<String> keep) {
    return CubeElement.element(
        cube,
        (List<Object>) cube.get("from"),
        (List<Object>) cube.get("to"),
        keep,
        new Slots(),
        list("[16,16,0]"));
  }

  private static Map<String, Object> wholeTurned(final Map<String, Object> cube) {
    return element(cube, CubeElement.ALL_FACES);
  }

  @Test
  void drawsTheNamedMaterialOnTheKeptFaces() {
    assertEquals(
        json(
            "{\"from\":[0,0,0],\"to\":[2,2,2],\"faces\":{"
                + "\"north\":{\"uv\":[0.75,0.75,1.25,1.25],\"texture\":\"#t0\"}}}"),
        CubeElement.element(
            map(STUD),
            list("[0,0,0]"),
            list("[2,2,2]"),
            Set.of("north"),
            new Slots(),
            list("[0,0,0]")));
  }

  @Test
  void givesNothingWhenNoFaceIsKept() {
    assertNull(element(map(STUD), Set.of()));
  }

  @Test
  void refusesACubeThatNamesNoMaterial() {
    final Map<String, Object> cube = map(STUD);
    cube.put("name", "stud");
    assertEquals(
        "cube stud names no material",
        assertThrows(IllegalStateException.class, () -> wholeTurned(cube)).getMessage());
  }

  @Test
  void shiftsAnUncutTurnedCubeAndKeepsItsTurn() {
    final Map<String, Object> element = wholeTurned(turned("-22.5", "1"));
    assertEquals(json("[0,0,0]"), element.get("from"));
    assertEquals(json("[16,16,2]"), element.get("to"));
    assertEquals(
        json("{\"origin\":[8,8,1],\"axis\":\"y\",\"angle\":-22.5,\"rescale\":true}"),
        element.get("rotation"));
  }

  @ParameterizedTest
  @ValueSource(strings = {"45", "-45", "22.5"})
  void acceptsEveryAngleABlockModelAllows(final String angle) {
    @SuppressWarnings("unchecked")
    final Map<String, Object> rotation =
        (Map<String, Object>) wholeTurned(turned(angle, "false")).get("rotation");
    assertEquals(json(angle), rotation.get("angle"));
    assertEquals(false, rotation.get("rescale"));
  }

  @ParameterizedTest
  @ValueSource(strings = {"30", "90", "-11.25"})
  void refusesAnAngleABlockModelCannotTurnBy(final String angle) {
    final Map<String, Object> cube = turned(angle, "false");
    assertThrows(IllegalStateException.class, () -> wholeTurned(cube));
  }

  @Test
  void refusesACubeTurnedAboutTwoAxes() {
    final Map<String, Object> cube = turned("45", "false");
    cube.put("rotation", list("[22.5,45,0]"));
    assertThrows(IllegalStateException.class, () -> wholeTurned(cube));
  }

  @Test
  void leavesOutTheTurnWhenTheCubeHasNone() {
    final Map<String, Object> cube = turned("0", "false");
    cube.put("rotation", null);
    assertEquals(Set.of("from", "to", "faces"), wholeTurned(cube).keySet());
  }

  @Test
  void keepsAllSixFaces() {
    assertEquals(Set.of("north", "south", "east", "west", "up", "down"), CubeElement.ALL_FACES);
  }
}
