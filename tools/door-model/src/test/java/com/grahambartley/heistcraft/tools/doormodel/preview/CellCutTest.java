package com.grahambartley.heistcraft.tools.doormodel.preview;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import com.grahambartley.heistcraft.tools.common.JsonWriter;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class CellCutTest {

  private static final String ELEMENT =
      "{\"from\":[0,0,6],\"to\":[16,16,10],\"faces\":{"
          + "\"north\":{\"uv\":[0,0,16,16],\"texture\":\"#a\"},"
          + "\"up\":{\"uv\":[0,6,16,10],\"texture\":\"#a\"}}}";

  private static Map<String, Object> element() {
    return Docs.map(JsonReader.parse(ELEMENT));
  }

  @Test
  void cutsTheTopOffAndCropsTheFaces() {
    assertEquals(
        "{\"from\": [0, 0, 6], \"to\": [16, 8.0, 10], \"faces\": {"
            + "\"north\": {\"uv\": [0.0, 8.0, 16.0, 16.0], \"texture\": \"#a\"}, "
            + "\"up\": {\"uv\": [0.0, 6.0, 16.0, 10.0], \"texture\": \"#a\"}}}",
        JsonWriter.spaced(
            CellCut.clip(element(), Docs.numbers(0L, 0L, -16L), Docs.numbers(16L, 8.0, 32L))));
  }

  @Test
  void cutsTheSideOffAndLeavesTheSourceAlone() {
    final Map<String, Object> source = element();
    assertEquals(
        "{\"from\": [4.5, 0, 6], \"to\": [16, 16, 10], \"faces\": {"
            + "\"north\": {\"uv\": [0.0, 0.0, 11.5, 16.0], \"texture\": \"#a\"}, "
            + "\"up\": {\"uv\": [4.5, 6.0, 16.0, 10.0], \"texture\": \"#a\"}}}",
        JsonWriter.spaced(
            CellCut.clip(source, Docs.numbers(4.5, 0L, -16L), Docs.numbers(16L, 16L, 32L))));
    assertEquals(ELEMENT.replace(" ", ""), JsonWriter.compact(source));
  }

  @Test
  void dropsAnElementOutsideTheBox() {
    assertNull(CellCut.clip(element(), Docs.numbers(0L, 0L, -16L), Docs.numbers(16L, 0L, 32L)));
  }

  @Test
  void keepsAFlatElementLyingOnTheBoxEdge() {
    final Map<String, Object> flat =
        Docs.map(
            JsonReader.parse(
                "{\"from\":[0,4,8],\"to\":[16,4,8],\"faces\":{\"up\":{\"uv\":[0,0,16,16],\"texture\":\"#a\"}}}"));
    assertEquals(
        "{\"from\": [0, 4, 8], \"to\": [16, 4, 8], \"faces\": {"
            + "\"up\": {\"uv\": [0.0, 0, 16.0, 16], \"texture\": \"#a\"}}}",
        JsonWriter.spaced(
            CellCut.clip(flat, Docs.numbers(0L, 4L, -16L), Docs.numbers(16L, 8.0, 32L))));
  }

  @Test
  void clipAllKeepsTheRestOfTheDocAndDropsWhatFallsOutside() {
    final Map<String, Object> doc =
        Docs.map(JsonReader.parse("{\"textures\":{\"a\":\"x\"},\"elements\":[" + ELEMENT + "]}"));
    final Map<String, Object> outside =
        CellCut.clipAll(doc, Docs.numbers(0L, 0L, -16L), Docs.numbers(16L, 0L, 32L));
    assertEquals(List.of(), outside.get("elements"));
    assertEquals(Map.of("a", "x"), outside.get("textures"));
    assertEquals(
        1,
        Docs.list(
                CellCut.clipAll(doc, Docs.numbers(0L, 0L, -16L), Docs.numbers(16L, 8.0, 32L))
                    .get("elements"))
            .size());
  }
}
