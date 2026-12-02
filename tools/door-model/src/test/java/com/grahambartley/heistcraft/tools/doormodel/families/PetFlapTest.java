package com.grahambartley.heistcraft.tools.doormodel.families;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PetFlapTest {

  private static final String FACES =
      "{\"north\":{\"uv\":[1,2,3,4],\"texture\":\"#f\",\"cullface\":\"north\"},"
          + "\"east\":{\"uv\":[1,2,3,4],\"texture\":\"#f\",\"cullface\":\"east\"},"
          + "\"south\":{\"uv\":[1,2,3,4],\"texture\":\"#f\"},"
          + "\"west\":{\"uv\":[1,2,3,4],\"texture\":\"#f\"},"
          + "\"up\":{\"uv\":[1,2,3,4],\"texture\":\"#f\"},"
          + "\"down\":{\"uv\":[1,2,3,4],\"texture\":\"#f\",\"cullface\":\"down\"}}";

  @SuppressWarnings("unchecked")
  private static Map<String, Object> source() {
    return (Map<String, Object>)
        JsonReader.parse(
            "{\"elements\":["
                + "{\"from\":[0,0,5],\"to\":[3,4,11],\"faces\":"
                + FACES
                + "},"
                + "{\"from\":[0,4,0],\"to\":[3,8,5],\"faces\":"
                + FACES
                + "},"
                + "{\"from\":[0,4,11],\"to\":[3,8,16],\"faces\":"
                + FACES
                + "},"
                + "{\"from\":[1,1,1],\"to\":[2,2,2],\"rotation\":{\"angle\":45},"
                + "\"faces\":"
                + FACES
                + "}]}");
  }

  @SuppressWarnings("unchecked")
  private static Map<String, Object> faces(final Map<String, Object> piece) {
    return (Map<String, Object>) piece.get("faces");
  }

  @ParameterizedTest
  @CsvSource({"0,'east,west'", "1,'east,south,west,down'", "2,'north,east,west,down'"})
  void keepsOnlyTheFacesThatShowAroundTheFlap(final int index, final String kept) {
    final Map<String, Object> piece = PetFlap.pieces(source(), "panel").get(index);
    assertEquals(List.of(kept.split(",")), List.copyOf(faces(piece).keySet()));
  }

  @Test
  @SuppressWarnings("unchecked")
  void turnsSideFacesAndPaintsEveryFaceWithThePanel() {
    final Map<String, Object> piece = PetFlap.pieces(source(), "panel").get(1);
    final Map<String, Object> west = (Map<String, Object>) faces(piece).get("west");
    assertEquals(List.of(2L, 1L, 4L, 3L), west.get("uv"));
    assertEquals(90L, west.get("rotation"));
    assertEquals("#panel", west.get("texture"));
    final Map<String, Object> down = (Map<String, Object>) faces(piece).get("down");
    assertEquals(List.of(1L, 2L, 3L, 4L), down.get("uv"));
    assertEquals("#panel", down.get("texture"));
    assertFalse(down.containsKey("cullface"));
    assertFalse(down.containsKey("rotation"));
  }

  @Test
  void theLeafIsTheFourthElementWithItsTurnTakenOff() {
    final Map<String, Object> source = source();
    final Map<String, Object> leaf = PetFlap.leaf(source);
    assertEquals(List.of(1L, 1L, 1L), leaf.get("from"));
    assertFalse(leaf.containsKey("rotation"));
    assertTrue(((Map<?, ?>) ((List<?>) source.get("elements")).get(3)).containsKey("rotation"));
  }
}
