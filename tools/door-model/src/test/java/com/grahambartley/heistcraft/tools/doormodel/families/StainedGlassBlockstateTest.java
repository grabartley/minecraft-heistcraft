package com.grahambartley.heistcraft.tools.doormodel.families;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class StainedGlassBlockstateTest {

  private static final String STATES =
      "{\"variants\":{"
          + "\"segment=bottom,facing=north\":{\"model\":\"heistcraft:block/s_undyed_bottom_left\",\"y\":90},"
          + "\"column=only,facing=east,segment=top\":{\"model\":\"heistcraft:block/s_top_only_left\"}}}";

  @TempDir Path folder;

  @Test
  @SuppressWarnings("unchecked")
  void splitsEachStateIntoOneStatePerColumnWithSortedKeys() {
    final Map<String, Object> variants =
        StainedGlassBlockstate.withColumns((Map<String, Object>) JsonReader.parse(STATES));
    assertEquals(
        List.of(
            "column=first,facing=north,segment=bottom",
            "column=inner,facing=north,segment=bottom",
            "column=last,facing=north,segment=bottom",
            "column=only,facing=north,segment=bottom",
            "column=only,facing=east,segment=top"),
        List.copyOf(variants.keySet()));
    final Map<String, Object> inner =
        (Map<String, Object>) variants.get("column=inner,facing=north,segment=bottom");
    assertEquals("heistcraft:block/s_undyed_bottom_inner_left", inner.get("model"));
    assertEquals(90L, inner.get("y"));
    assertEquals(
        Map.of("model", "heistcraft:block/s_top_only_left"),
        variants.get("column=only,facing=east,segment=top"));
  }

  @Test
  void rewritesTheFileOnceAndThenLeavesItAlone() throws IOException {
    final Path file = folder.resolve("s.json");
    Files.writeString(file, STATES);
    StainedGlassBlockstate.rewrite(file);
    final String once = Files.readString(file);
    StainedGlassBlockstate.rewrite(file);
    assertEquals(once, Files.readString(file));
    assertTrue(once.startsWith("{\n  \"variants\": {\n"));
    assertTrue(once.endsWith("}\n"));
  }
}
