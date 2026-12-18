package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import com.grahambartley.heistcraft.tools.doormodel.hatch.HatchDisplay;
import com.grahambartley.heistcraft.tools.doormodel.num.Py;
import com.grahambartley.heistcraft.tools.doormodel.preview.Docs;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class HatchModelsTest {

  private static List<Double> corner(final Object element, final String key) {
    return Docs.list(Docs.map(element).get(key)).stream().map(Py::d).toList();
  }

  @Test
  void theRailLiesAlongTheHingeEdgeAtTheTopOfTheCell() {
    final Map<String, Object> rail = HatchModels.rail("minecraft:block/oak_planks", Map.of());
    final List<Object> elements = Docs.list(rail.get("elements"));
    assertEquals(2, elements.size());
    assertEquals(List.of(0.0, 14.0, 0.0), corner(elements.get(0), "from"));
    assertEquals(List.of(2.0, 16.0, 16.0), corner(elements.get(0), "to"));
    assertEquals(List.of(0.0, 12.5, 2.0), corner(elements.get(1), "from"));
    assertEquals(List.of(1.0, 14.0, 14.0), corner(elements.get(1), "to"));
    assertEquals("minecraft:block/oak_planks", Docs.map(rail.get("textures")).get("particle"));
  }

  @Test
  void aRailWithStudsRivetsItTwiceAlongEachCell() {
    final List<Object> elements =
        Docs.list(HatchModels.rail("p", Map.of("studs", "@iron.stud")).get("elements"));
    assertEquals(4, elements.size());
    assertEquals(List.of(1.5, 15.0, 3.0), corner(elements.get(2), "from"));
    assertEquals(List.of(2.5, 15.5, 12.0), corner(elements.get(3), "to"));
  }

  @Test
  void theItemIsTheWholeOneByOneLeafHeldLikeAHatch(@TempDir final Path assets) {
    HatchModels.write("test_hatch", "minecraft:block/oak_planks", Map.of(), "abc123", assets);
    final Map<String, Object> item =
        JsonReader.object(assets.resolve("models/item/test_hatch.json"));
    assertEquals("heistcraft:block/leaf/test_hatch/abc123", item.get("parent"));
    assertEquals(HatchDisplay.DISPLAY.keySet(), Docs.map(item.get("display")).keySet());
    assertEquals(
        2,
        Docs.list(
                JsonReader.object(assets.resolve("models/block/test_hatch_hinge.json"))
                    .get("elements"))
            .size());
  }
}
