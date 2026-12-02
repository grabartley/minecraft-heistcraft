package com.grahambartley.heistcraft.tools.doormodel.preview;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import com.grahambartley.heistcraft.tools.doormodel.ArtFolder;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HatchPreviewTest {

  @TempDir Path root;

  private HatchPreview.Options options(
      final String style, final double degrees, final boolean underside) {
    final PreviewAssets fixture =
        new PreviewAssets(root)
            .texture("block/oak", 16, 16)
            .vanillaTexture("block/oak_planks", 16, 16)
            .vanillaTexture("block/stone_bricks", 16, 16)
            .cell("oak_hatch_only_only", "heistcraft:block/oak")
            .cell("oak_hatch_hinge", "heistcraft:block/oak")
            .model(
                "block/tilted_hatch_only_only",
                "{\"textures\":{\"all\":\"heistcraft:block/oak\"},\"elements\":[{\"from\":[0,0,0],"
                    + "\"to\":[16,3,16],\"faces\":{\"up\":{\"texture\":\"#all\"}},"
                    + "\"rotation\":{\"origin\":[8,8,8],\"axis\":\"x\",\"angle\":22.5}}]}")
            .cell("tilted_hatch_hinge", "heistcraft:block/oak");
    return new HatchPreview.Options(
        style,
        fixture.assets,
        Size.parseList("1x1"),
        degrees,
        true,
        HatchPreview.DEFAULT_FLOOR,
        HatchPreview.DEFAULT_WALL,
        1,
        1,
        underside,
        root.resolve("out/hatch.bbmodel"),
        fixture.vanilla);
  }

  private List<Object> elements(final HatchPreview.Options options) {
    return Docs.list(JsonReader.object(options.out()).get("elements"));
  }

  @ParameterizedTest
  @CsvSource({"oak_hatch, 0.0, 17", "oak_hatch, 45.0, 18", "tilted_hatch, 45.0, 17"})
  void stagesHatchFloorAndShaftAndDropsHiddenCubes(
      final String style, final double degrees, final int cubes) {
    final HatchPreview.Options options = options(style, degrees, false);
    assertEquals(options.out() + " " + cubes + " cubes", HatchPreview.render(options));
    assertEquals(cubes, elements(options).size());
  }

  @Test
  void undersideSkipsTheShaftAndFlipsAboutTheMiddle() {
    final HatchPreview.Options options = options("oak_hatch", 0.0, true);
    HatchPreview.render(options);
    final List<Object> cubes = elements(options);
    assertEquals(9, cubes.size());
    for (final Object cube : cubes) {
      final Map<String, Object> flipped = Docs.map(cube);
      assertEquals(List.of(32.0, 8L, 24L), flipped.get("origin"));
      assertEquals(List.of(180L, 0L, 0L), flipped.get("rotation"));
    }
  }

  @Test
  void defaultsMatchTheDocumentedOnes() {
    final HatchPreview.Options defaults = HatchPreview.Options.defaults("oak_hatch", root);
    assertEquals(Size.parseList("1x1,2x2,3x3,4x4,5x5"), defaults.sizes());
    assertEquals(0.0, defaults.degrees());
    assertEquals(2, defaults.ring());
    assertEquals(2, defaults.shaft());
    assertEquals(ArtFolder.preview("oak_hatch"), defaults.out());
    assertEquals(ArtFolder.vanilla(), defaults.vanilla());
  }
}
