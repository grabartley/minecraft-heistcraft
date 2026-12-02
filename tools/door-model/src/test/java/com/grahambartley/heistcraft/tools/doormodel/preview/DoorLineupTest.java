package com.grahambartley.heistcraft.tools.doormodel.preview;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import com.grahambartley.heistcraft.tools.doormodel.ArtFolder;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DoorLineupTest {

  @TempDir Path root;

  @Test
  void linesUpEveryDoorInNameOrderAndWrapsRowsDownward() {
    final String states =
        "{\"variants\":{\"facing=south,segment=bottom,column=only\":"
            + "{\"model\":\"heistcraft:block/STYLE\"}}}";
    final PreviewAssets fixture =
        new PreviewAssets(root)
            .texture("block/oak", 16, 16)
            .texture("block/pine", 16, 16)
            .cell("b_door", "heistcraft:block/oak")
            .cell("a_door", "heistcraft:block/pine")
            .blockstate("b_door", states.replace("STYLE", "b_door"))
            .blockstate("a_door", states.replace("STYLE", "a_door"))
            .blockstate("c_hatch", "{}");
    final DoorLineup.Options options =
        new DoorLineup.Options(
            fixture.assets,
            Size.parse("1x1"),
            1,
            List.of(),
            null,
            root.resolve("lineup.bbmodel"),
            fixture.vanilla);
    assertEquals(options.out() + " 2 cubes", DoorLineup.render(options));
    final List<Object> elements = Docs.list(JsonReader.object(options.out()).get("elements"));
    final List<Object> origins = elements.stream().map(e -> Docs.map(e).get("origin")).toList();
    assertEquals(List.of(List.of(8L, 8L, 8L), List.of(8L, -24L, 8L)), origins);
    final List<Object> textures = Docs.list(JsonReader.object(options.out()).get("textures"));
    assertEquals("pine", Docs.map(textures.get(0)).get("name"));
  }

  @Test
  void defaultsMatchTheDocumentedOnes() {
    final DoorLineup.Options defaults = DoorLineup.Options.defaults(root);
    assertEquals(new Size(1, 2), defaults.size());
    assertEquals(12, defaults.perRow());
    assertEquals(ArtFolder.preview("lineup"), defaults.out());
  }
}
