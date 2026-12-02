package com.grahambartley.heistcraft.tools.doormodel.preview;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class UndersideTest {

  private static Map<String, Object> cube(final List<Object> rotation) {
    final Map<String, Object> cube = new LinkedHashMap<>();
    cube.put("from", Docs.numbers(0L, 2L, 4L));
    cube.put("to", Docs.numbers(16L, 6L, 10L));
    cube.put("origin", Docs.numbers(8L, 3L, 5L));
    if (rotation != null) {
      cube.put("rotation", rotation);
    }
    return cube;
  }

  @Test
  void spinsFlatCubesAboutTheCentre() {
    final Stage stage = new Stage(Path.of("assets"), Path.of("vanilla"));
    stage.elements().add(cube(null));
    stage.elements().add(cube(Docs.numbers(0L, 0L, 0L)));
    Underside.flip(stage, Docs.numbers(40.0, 8L, 24L));
    for (final Map<String, Object> flipped : stage.elements()) {
      assertEquals(List.of(40.0, 8L, 24L), flipped.get("origin"));
      assertEquals(List.of(180L, 0L, 0L), flipped.get("rotation"));
      assertEquals(List.of(0L, 2L, 4L), flipped.get("from"));
    }
  }

  @Test
  void mirrorsTiltedCubesInHeightAndDepth() {
    final Stage stage = new Stage(Path.of("assets"), Path.of("vanilla"));
    stage.elements().add(cube(Docs.numbers(0L, 0L, 45.0)));
    Underside.flip(stage, Docs.numbers(40.0, 8L, 24L));
    final Map<String, Object> flipped = stage.elements().get(0);
    assertEquals(List.of(0L, 10L, 38L), flipped.get("from"));
    assertEquals(List.of(16L, 14L, 44L), flipped.get("to"));
    assertEquals(List.of(8L, 13L, 43L), flipped.get("origin"));
    assertEquals(List.of(0L, 0L, -45.0), flipped.get("rotation"));
  }
}
