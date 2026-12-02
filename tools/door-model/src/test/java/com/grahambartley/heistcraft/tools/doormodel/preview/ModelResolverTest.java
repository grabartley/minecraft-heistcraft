package com.grahambartley.heistcraft.tools.doormodel.preview;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ModelResolverTest {

  @TempDir Path root;

  @Test
  void mergesParentTexturesAndKeepsParentKeyOrder() {
    final PreviewAssets fixture =
        new PreviewAssets(root)
            .vanillaModel(
                "block/cube",
                "{\"ambientocclusion\":false,\"textures\":{\"all\":\"a\",\"side\":\"s\"},"
                    + "\"elements\":[{\"from\":[0,0,0]}]}")
            .model(
                "block/door",
                "{\"parent\":\"block/cube\",\"textures\":{\"all\":\"b\"},\"extra\":1}");
    final Map<String, Object> doc =
        ModelResolver.resolve("heistcraft:block/door", fixture.assets, fixture.vanilla);
    assertEquals(
        List.of("ambientocclusion", "textures", "elements", "parent", "extra"),
        List.copyOf(doc.keySet()));
    assertEquals(Map.of("all", "b", "side", "s"), doc.get("textures"));
    assertEquals(1, Docs.list(doc.get("elements")).size());
  }

  @Test
  void givesEmptyElementsWhenNoAncestorHasAny() {
    final PreviewAssets fixture =
        new PreviewAssets(root)
            .vanillaModel("block/base", "{}")
            .model("block/door", "{\"parent\":\"minecraft:block/base\"}");
    final Map<String, Object> doc =
        ModelResolver.resolve("heistcraft:block/door", fixture.assets, fixture.vanilla);
    assertEquals(List.of(), doc.get("elements"));
    assertEquals(Map.of(), doc.get("textures"));
  }

  @ParameterizedTest
  @CsvSource({
    "heistcraft:block/oak, assets/textures/block/oak.png",
    "block/stone, vanilla/minecraft/textures/block/stone.png",
    "minecraft:block/stone, vanilla/minecraft/textures/block/stone.png"
  })
  void findsTexturesByNamespace(final String id, final String expected) {
    assertEquals(
        root.resolve(expected),
        ModelResolver.texturePath(id, root.resolve("assets"), root.resolve("vanilla")));
  }

  @Test
  void rejectsAnIdWithTwoColons() {
    assertThrows(
        IllegalArgumentException.class, () -> ModelResolver.texturePath("a:b:c", root, root));
  }
}
