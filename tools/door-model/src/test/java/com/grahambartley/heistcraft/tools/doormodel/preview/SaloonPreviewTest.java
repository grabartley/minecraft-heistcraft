package com.grahambartley.heistcraft.tools.doormodel.preview;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SaloonPreviewTest {

  @TempDir Path root;

  private PreviewAssets fixture(final boolean complete) {
    final StringBuilder states = new StringBuilder("{\"variants\":{");
    String separator = "";
    for (final String half : List.of("lower", "upper")) {
      for (final String hinge : complete ? List.of("left", "right") : List.of("left")) {
        states
            .append(separator)
            .append("\"facing=south,half=")
            .append(half)
            .append(",hinge=")
            .append(hinge)
            .append(",swing=forward\":{\"model\":\"heistcraft:block/leaf\"}");
        separator = ",";
      }
    }
    return new PreviewAssets(root)
        .texture("block/oak", 16, 16)
        .cell("leaf", "heistcraft:block/oak")
        .blockstate("saloon_door", states.append("}}").toString());
  }

  @Test
  void standsBothHingesAndASingleLeaf() {
    final PreviewAssets fixture = fixture(true);
    final Path out = root.resolve("saloon.bbmodel");
    assertEquals(
        out + " 6 cubes",
        SaloonPreview.render(
            new SaloonPreview.Options(fixture.assets, "forward", out, fixture.vanilla)));
    final List<Object> froms =
        Docs.list(JsonReader.object(out).get("elements")).stream()
            .map(e -> Docs.map(e).get("from"))
            .toList();
    assertEquals(
        List.of(
            List.of(0L, 0L, 0L),
            List.of(0L, 16L, 0L),
            List.of(16L, 0L, 0L),
            List.of(16L, 16L, 0L),
            List.of(48L, 0L, 0L),
            List.of(48L, 16L, 0L)),
        froms);
  }

  @Test
  void rejectsAnUnknownSwingAndAMissingState() {
    final PreviewAssets fixture = fixture(false);
    final Path out = root.resolve("saloon.bbmodel");
    assertThrows(
        IllegalArgumentException.class,
        () ->
            SaloonPreview.render(
                new SaloonPreview.Options(fixture.assets, "sideways", out, fixture.vanilla)));
    assertThrows(
        IllegalArgumentException.class,
        () ->
            SaloonPreview.render(
                new SaloonPreview.Options(fixture.assets, "forward", out, fixture.vanilla)));
  }
}
