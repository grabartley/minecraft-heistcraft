package com.grahambartley.heistcraft.tools.doormodel.preview;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ModelSwapTest {

  private static Map<String, Object> doc() {
    return Docs.map(
        JsonReader.parse(
            "{\"parent\":\"p\",\"textures\":{\"a\":\"minecraft:block/stone\","
                + "\"b\":\"minecraft:block/oak_planks\"},\"elements\":[]}"));
  }

  @Test
  void aDyeDrawsTheLeafPiecesRecolouredForIt() {
    assertEquals(
        "heistcraft:block/leaf/s/red/abc",
        ModelSwap.dye("s", "red").ref("heistcraft:block/leaf/s/abc"));
    assertEquals(
        "heistcraft:block/leaf/s/abc",
        ModelSwap.dye("s", "undyed").ref("heistcraft:block/leaf/s/abc"));
    assertEquals(
        "heistcraft:block/leaf/other/abc",
        ModelSwap.dye("s", "red").ref("heistcraft:block/leaf/other/abc"));
  }

  @Test
  void aTextureSwapChangesOnlyThatTexture() {
    final Map<String, Object> source = doc();
    final Map<String, Object> swapped = ModelSwap.texture("stone", "deepslate").doc(source);
    assertEquals(
        Map.of("a", "minecraft:block/deepslate", "b", "minecraft:block/oak_planks"),
        swapped.get("textures"));
    assertEquals("minecraft:block/stone", Docs.map(source.get("textures")).get("a"));
    assertEquals("p", swapped.get("parent"));
  }

  @Test
  void aTextureSwapGivesADocWithoutTexturesAnEmptySet() {
    assertEquals(Map.of(), ModelSwap.texture("stone", "deepslate").doc(Map.of()).get("textures"));
  }

  @Test
  void noneChangesNothing() {
    final Map<String, Object> source = doc();
    assertSame(source, ModelSwap.NONE.doc(source));
    assertEquals("x_undyed_y", ModelSwap.NONE.ref("x_undyed_y"));
  }
}
