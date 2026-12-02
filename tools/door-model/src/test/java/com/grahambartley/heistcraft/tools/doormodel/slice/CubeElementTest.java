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

  private static final List<Project.Texture> TEXTURES =
      List.of(new Project.Texture("block/oak", 16, 16), new Project.Texture("block/big", 32, 64));

  private static final String RAIL =
      "{\"name\":\"rail\",\"from\":[0,0,0],\"to\":[16,16,2],\"origin\":[8,8,1],\"faces\":{"
          + "\"north\":{\"uv\":[0,0,32,64],\"texture\":1,\"tint\":0},"
          + "\"south\":{\"uv\":[0,0,16,16],\"texture\":0},"
          + "\"east\":{\"uv\":[0,0,2,16],\"texture\":0,\"tint\":-1},"
          + "\"west\":{\"uv\":[0,0,2,16],\"texture\":null},"
          + "\"up\":{\"uv\":[0,0,16,2],\"texture\":0,\"tint\":null},"
          + "\"down\":{\"uv\":[0,0,16,2],\"texture\":0}}}";

  private static final String TURNED =
      "{\"name\":\"brace\",\"from\":[16,16,0],\"to\":[32,32,2],\"origin\":[24,24,1],"
          + "\"rotation\":[0,%s,0],\"rescale\":%s,"
          + "\"faces\":{\"north\":{\"uv\":[0,0,16,16],\"texture\":0,\"rotation\":180}}}";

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

  private static Map<String, Object> wholeTurned(final Map<String, Object> cube) {
    return CubeElement.element(
        cube,
        TEXTURES,
        list("[16,16,0]"),
        list("[32,32,2]"),
        CubeElement.ALL_FACES,
        new Slots(),
        list("[16,16,0]"));
  }

  @Test
  void clipsScalesAndSlotsTheKeptFacesOfACutCube() {
    final Slots slots = new Slots();
    final Map<String, Object> e =
        CubeElement.element(
            map(RAIL),
            TEXTURES,
            list("[4,0,0]"),
            list("[16,8,2]"),
            Set.of("north", "south", "east", "west", "up"),
            slots,
            list("[0,0,0]"));
    assertEquals(
        json(
            "{\"from\":[4,0,0],\"to\":[16,8,2],\"faces\":{"
                + "\"north\":{\"uv\":[0,8,12,16],\"texture\":\"#t0\",\"tintindex\":0},"
                + "\"south\":{\"uv\":[4,8,16,16],\"texture\":\"#t1\"},"
                + "\"east\":{\"uv\":[0,8,2,16],\"texture\":\"#t1\"},"
                + "\"up\":{\"uv\":[4,0,16,2],\"texture\":\"#t1\"}}}"),
        e);
    assertEquals(Map.of("block/big", "t0", "block/oak", "t1"), slots.byTexture());
  }

  @Test
  void shiftsAnUncutTurnedCubeAndKeepsItsTurnAndFaceRotation() {
    assertEquals(
        json(
            "{\"from\":[0,0,0],\"to\":[16,16,2],\"faces\":{"
                + "\"north\":{\"uv\":[0,0,16,16],\"texture\":\"#t0\",\"rotation\":180}},"
                + "\"rotation\":{\"origin\":[8,8,1],\"axis\":\"y\",\"angle\":-22.5,"
                + "\"rescale\":true}}"),
        wholeTurned(turned("-22.5", "1")));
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
  void refusesToCutACubeWhoseFacesAreRotated() {
    final Map<String, Object> cube = turned("0", "false");
    assertThrows(
        IllegalStateException.class,
        () ->
            CubeElement.element(
                cube,
                TEXTURES,
                list("[16,16,0]"),
                list("[24,32,2]"),
                CubeElement.ALL_FACES,
                new Slots(),
                list("[16,16,0]")));
  }

  @Test
  void givesNothingWhenNoFaceIsKept() {
    assertNull(
        CubeElement.element(
            map(RAIL),
            TEXTURES,
            list("[0,0,0]"),
            list("[16,16,2]"),
            Set.of("west"),
            new Slots(),
            list("[0,0,0]")));
  }

  @Test
  void drawsANamedMaterialInsteadOfTheProjectFaces() {
    final Map<String, Object> cube = map(RAIL);
    cube.put("name", "@iron.bevel");
    assertEquals(
        json(
            "{\"from\":[0,0,0],\"to\":[2,2,2],\"faces\":{"
                + "\"north\":{\"uv\":[0.75,0.75,1.25,1.25],\"texture\":\"#t0\"}}}"),
        CubeElement.element(
            cube,
            TEXTURES,
            list("[0,0,0]"),
            list("[2,2,2]"),
            Set.of("north"),
            new Slots(),
            list("[0,0,0]")));
  }

  @Test
  void givesNothingForANamedMaterialWithNoKeptFace() {
    final Map<String, Object> cube = map(RAIL);
    cube.put("name", "@iron.bevel");
    assertNull(
        CubeElement.element(
            cube,
            TEXTURES,
            list("[0,0,0]"),
            list("[2,2,2]"),
            Set.of(),
            new Slots(),
            list("[0,0,0]")));
  }

  @Test
  void keepsAllSixFaces() {
    assertEquals(Set.of("north", "south", "east", "west", "up", "down"), CubeElement.ALL_FACES);
  }
}
