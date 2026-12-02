package com.grahambartley.heistcraft.tools.doormodel.hatch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class HatchDisplayTest {

  @Test
  void matchesThePythonItemDisplay() {
    assertEquals(
        JsonReader.parse(
            "{\"gui\":{\"rotation\":[30,225,0],\"translation\":[0,-3.5,0],"
                + "\"scale\":[0.625,0.625,0.625]},"
                + "\"ground\":{\"translation\":[0,-1,0],\"scale\":[0.25,0.25,0.25]},"
                + "\"fixed\":{\"rotation\":[90,0,0],\"translation\":[0,0,3],"
                + "\"scale\":[0.5,0.5,0.5]},"
                + "\"firstperson_righthand\":{\"rotation\":[0,45,0],\"translation\":[0,-2,0],"
                + "\"scale\":[0.4,0.4,0.4]},"
                + "\"firstperson_lefthand\":{\"rotation\":[0,225,0],\"translation\":[0,-2,0],"
                + "\"scale\":[0.4,0.4,0.4]},"
                + "\"thirdperson_righthand\":{\"rotation\":[75,45,0],"
                + "\"scale\":[0.375,0.375,0.375]},"
                + "\"thirdperson_lefthand\":{\"rotation\":[75,225,0],"
                + "\"scale\":[0.375,0.375,0.375]}}"),
        HatchDisplay.DISPLAY);
  }

  @Test
  void listsTheContextsInThePythonOrder() {
    assertEquals(
        List.of(
            "gui",
            "ground",
            "fixed",
            "firstperson_righthand",
            "firstperson_lefthand",
            "thirdperson_righthand",
            "thirdperson_lefthand"),
        List.copyOf(HatchDisplay.DISPLAY.keySet()));
  }

  @ParameterizedTest
  @ValueSource(strings = {"gui", "ground", "thirdperson_lefthand"})
  void writesEachTransformInRotationTranslationScaleOrder(final String context) {
    @SuppressWarnings("unchecked")
    final Map<String, Object> transform = (Map<String, Object>) HatchDisplay.DISPLAY.get(context);
    final List<String> order =
        List.of("rotation", "translation", "scale").stream()
            .filter(transform::containsKey)
            .toList();
    assertEquals(order, List.copyOf(transform.keySet()));
  }

  @Test
  void cannotBeChanged() {
    assertThrows(UnsupportedOperationException.class, () -> HatchDisplay.DISPLAY.put("head", 1L));
    @SuppressWarnings("unchecked")
    final Map<String, Object> gui = (Map<String, Object>) HatchDisplay.DISPLAY.get("gui");
    assertThrows(UnsupportedOperationException.class, () -> gui.remove("scale"));
  }
}
