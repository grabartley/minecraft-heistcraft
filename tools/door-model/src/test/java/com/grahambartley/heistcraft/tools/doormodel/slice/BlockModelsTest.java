package com.grahambartley.heistcraft.tools.doormodel.slice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BlockModelsTest {

  private static final String GLASS =
      "{\"from\":[0,0,0],\"to\":[16,16,2],"
          + "\"faces\":{\"north\":{\"uv\":[0,0,16,16],\"texture\":\"#t0\"}}}";
  private static final String OAK =
      "{\"from\":[2,2,2],\"to\":[4,4,4],"
          + "\"faces\":{\"up\":{\"uv\":[0,0,2,2],\"texture\":\"#t1\"}}}";
  private static final Map<String, Object> DOC = map("{\"a\":[1,2.5],\"b\":{\"c\":true}}");

  @TempDir Path root;

  private static Object json(final String text) {
    return JsonReader.parse(text);
  }

  @SuppressWarnings("unchecked")
  private static Map<String, Object> map(final String text) {
    return (Map<String, Object>) json(text);
  }

  private static Slots slots(final String... textures) {
    final Slots slots = new Slots();
    for (final String texture : textures) {
      slots.slot(texture);
    }
    return slots;
  }

  @Test
  void splitsCubesWithABorderedTextureIntoQuadsAndPassesTheRestThrough() {
    assertEquals(
        json(
            """
            {"ambientocclusion":false,
             "textures":{"t0":"minecraft:block/glass","t1":"block/oak",
               "particle":"minecraft:block/oak_planks"},
             "elements":[
              {"from":[0,0,0],"to":[8,8,2],"faces":{"north":{"uv":[4,4,12,12],"texture":"#t0"}}},
              {"from":[0,8,0],"to":[8,16,2],"faces":{"north":{"uv":[12,12,4,4],"texture":"#t0"}}},
              {"from":[8,0,0],"to":[16,8,2],"faces":{"north":{"uv":[12,12,4,4],"texture":"#t0"}}},
              {"from":[8,8,0],"to":[16,16,2],"faces":{"north":{"uv":[4,4,12,12],"texture":"#t0"}}},
              {"from":[2,2,2],"to":[4,4,4],"faces":{"up":{"uv":[0,0,2,2],"texture":"#t1"}}}]}"""),
        BlockModels.model(
            List.of(map(GLASS), map(OAK)),
            slots("minecraft:block/glass", "block/oak"),
            "minecraft:block/oak_planks"));
  }

  @Test
  void splitsCubesWhoseSlotIsNamedAsBordered() {
    final Slots slots = new Slots();
    slots.put("block/oak", "t1");
    assertEquals(
        json(
            """
            {"ambientocclusion":false,"textures":{"t1":"block/oak","particle":"p"},
             "elements":[{"from":[2,2,2],"to":[4,4,4],
               "faces":{"up":{"uv":[6,6,8,8],"texture":"#t1"}}}]}"""),
        BlockModels.model(List.of(map(OAK)), slots, "p", Set.of("#t1")));
  }

  @Test
  void listsTheSlotsInOrderWithTheParticleLast() {
    final Map<String, Object> model =
        BlockModels.model(List.of(), slots("block/b", "block/a"), "block/p");
    assertEquals(List.of("t0", "t1", "particle"), List.copyOf(textures(model).keySet()));
    assertEquals(List.of(), model.get("elements"));
    assertEquals(false, model.get("ambientocclusion"));
  }

  @SuppressWarnings("unchecked")
  private static Map<String, Object> textures(final Map<String, Object> model) {
    return (Map<String, Object>) model.get("textures");
  }

  @Test
  void refusesACubeThatMixesABorderedTextureWithAnother() {
    final Map<String, Object> mixed =
        map(
            "{\"from\":[0,0,0],\"to\":[16,16,2],\"faces\":{"
                + "\"north\":{\"uv\":[0,0,16,16],\"texture\":\"#t0\"},"
                + "\"up\":{\"uv\":[0,0,16,2],\"texture\":\"#t1\"}}}");
    assertThrows(
        IllegalStateException.class,
        () -> BlockModels.model(List.of(mixed), slots("minecraft:block/glass", "block/oak"), "p"));
  }

  @Test
  void pointsAParentDocumentAtItsParent() {
    assertEquals(
        map("{\"parent\":\"heistcraft:block/x_right\"}"),
        BlockModels.parent("heistcraft:block/x_right"));
  }

  @Test
  void writesCompactJsonWithATrailingNewlineCreatingFolders() throws IOException {
    final Path file = root.resolve("models/block/a.json");
    BlockModels.write(file, DOC);
    assertEquals("{\"a\":[1,2.5],\"b\":{\"c\":true}}\n", Files.readString(file));
  }

  @Test
  void writesIndentedJsonTheWayPythonIndentsIt() throws IOException {
    final Path file = root.resolve("models/item/a.json");
    BlockModels.writeIndented(file, DOC);
    assertEquals(
        """
        {
          "a": [
            1,
            2.5
          ],
          "b": {
            "c": true
          }
        }
        """,
        Files.readString(file));
  }

  @Test
  void overwritesAnExistingFile() throws IOException {
    final Path file = root.resolve("a.json");
    Files.writeString(file, "old contents that are longer than the new ones");
    BlockModels.writeText(file, "new\n");
    assertEquals("new\n", Files.readString(file));
  }

  @Test
  void wrapsAFailedWriteInAnUncheckedException() throws IOException {
    final Path blocker = root.resolve("models");
    Files.writeString(blocker, "");
    assertThrows(
        UncheckedIOException.class, () -> BlockModels.write(blocker.resolve("a.json"), DOC));
  }
}
