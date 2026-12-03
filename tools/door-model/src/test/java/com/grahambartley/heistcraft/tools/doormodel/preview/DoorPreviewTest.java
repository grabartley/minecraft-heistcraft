package com.grahambartley.heistcraft.tools.doormodel.preview;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import com.grahambartley.heistcraft.tools.doormodel.ArtFolder;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DoorPreviewTest {

  @TempDir Path root;

  private DoorPreview.Options options(final String wall) {
    return options(wall, 0);
  }

  private DoorPreview.Options options(final String wall, final int perRow) {
    final PreviewAssets fixture =
        new PreviewAssets(root)
            .texture("block/oak", 16, 16)
            .vanillaTexture("block/stone", 16, 16)
            .cell("panel", "heistcraft:block/oak")
            .blockstate(
                "panel_door",
                "{\"variants\":{\"facing=south,segment=bottom,column=only\":"
                    + "{\"model\":\"heistcraft:block/panel\"}}}");
    return new DoorPreview.Options(
        "panel_door",
        fixture.assets,
        Size.parseList("1x1,1x1"),
        Opening.CLOSED,
        true,
        wall,
        List.of(),
        DoorPreview.DEFAULT_FLAP,
        false,
        perRow,
        root.resolve("out/door.bbmodel"),
        fixture.vanilla);
  }

  @ParameterizedTest
  @CsvSource(
      value = {"NULL, 2, 32", "block/stone, 18, 64"},
      nullValues = "NULL")
  void spacesEachSizeAndWallsItWhenAsked(final String wall, final int cubes, final long gap) {
    final DoorPreview.Options options = options(wall);
    assertEquals(options.out() + " " + cubes + " cubes", DoorPreview.render(options));
    final List<Object> elements = Docs.list(JsonReader.object(options.out()).get("elements"));
    assertEquals(cubes, elements.size());
    assertEquals(List.of(gap, 0L, 0L), Docs.map(elements.get(wall == null ? 1 : 9)).get("from"));
  }

  @ParameterizedTest
  @CsvSource(
      value = {"NULL, 1, 0, 32", "block/stone, 9, 0, 64"},
      nullValues = "NULL")
  void wrapsOntoRowsWhenAsked(
      final String wall, final int second, final long along, final long up) {
    final DoorPreview.Options options = options(wall, 1);
    DoorPreview.render(options);
    final List<Object> elements = Docs.list(JsonReader.object(options.out()).get("elements"));
    assertEquals(List.of(along, up, 0L), Docs.map(elements.get(second)).get("from"));
  }

  @Test
  void defaultsMatchTheDocumentedOnes() {
    final DoorPreview.Options defaults = DoorPreview.Options.defaults("oak_door", root);
    assertEquals(Size.parseList("1x2,2x3,3x3,4x4,5x5"), defaults.sizes());
    assertEquals(true, defaults.split());
    assertEquals(null, defaults.wall());
    assertEquals(Opening.CLOSED, defaults.opening());
    assertEquals(List.of(), defaults.dyes());
    assertEquals("shut", defaults.flap());
    assertEquals(false, defaults.mechanism());
    assertEquals(0, defaults.perRow());
    assertEquals(ArtFolder.preview("oak_door"), defaults.out());
  }
}
