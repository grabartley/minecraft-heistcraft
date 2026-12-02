package com.grahambartley.heistcraft.tools.doormodel.preview;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PanelPreviewTest {

  @TempDir Path root;

  private PreviewAssets fixture(final String style) throws IOException {
    final Path cloth = root.resolve("assets/textures/block/" + style + "_cloth.png");
    Files.createDirectories(cloth.getParent());
    final BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
    image.setRGB(0, 0, 0xFFC86432);
    ImageIO.write(image, "png", cloth.toFile());
    return new PreviewAssets(root)
        .vanillaTexture("block/oak_planks", 16, 16)
        .vanillaTexture("block/stone", 16, 16)
        .cell("cell", "heistcraft:block/" + style + "_cloth", PreviewAssets.UV_CUBE)
        .blockstate(
            style,
            "{\"variants\":{\"facing=south,segment=bottom,column=only\":"
                + "{\"model\":\"heistcraft:block/cell\"}}}");
  }

  private static PanelPreview.Options options(
      final PreviewAssets fixture,
      final String style,
      final String wall,
      final int[] tint,
      final Path out) {
    return new PanelPreview.Options(
        style,
        fixture.assets,
        Size.parseList("1x1"),
        0,
        wall,
        Optional.ofNullable(tint),
        out,
        fixture.vanilla);
  }

  @Test
  void setsTheDoorInItsOwnWallByDefault() throws IOException {
    final PreviewAssets fixture = fixture("curtain_door");
    final Path out = root.resolve("a.bbmodel");
    assertEquals(
        out + " 11 cubes", PanelPreview.render(options(fixture, "curtain_door", null, null, out)));
    final List<Object> textures = Docs.list(JsonReader.object(out).get("textures"));
    assertEquals("oak_planks", Docs.map(textures.get(0)).get("name"));
  }

  @Test
  void aChosenWallAndATintApply() throws IOException {
    final PreviewAssets fixture = fixture("curtain_door");
    final Path plain = root.resolve("plain.bbmodel");
    final Path tinted = root.resolve("tinted.bbmodel");
    PanelPreview.render(options(fixture, "curtain_door", "block/stone", null, plain));
    PanelPreview.render(
        options(fixture, "curtain_door", "block/stone", new int[] {10, 20, 30}, tinted));
    final List<Object> before = Docs.list(JsonReader.object(plain).get("textures"));
    final List<Object> after = Docs.list(JsonReader.object(tinted).get("textures"));
    assertEquals("stone", Docs.map(before.get(0)).get("name"));
    assertEquals(Docs.map(before.get(0)).get("source"), Docs.map(after.get(0)).get("source"));
    final Map<String, Object> cloth = Docs.map(after.get(1));
    assertEquals("curtain_door_cloth", cloth.get("name"));
    assertNotEquals(Docs.map(before.get(1)).get("source"), cloth.get("source"));
  }

  @Test
  void rejectsADoorThatIsNotAPanelDoor() throws IOException {
    final PreviewAssets fixture = fixture("oak_door");
    assertThrows(
        IllegalArgumentException.class,
        () ->
            PanelPreview.render(
                options(fixture, "oak_door", null, null, root.resolve("x.bbmodel"))));
  }
}
