package com.grahambartley.heistcraft.tools.doormodel.preview;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class StageTest {

  @TempDir Path root;

  private Stage stageWithOak() {
    final PreviewAssets fixture =
        new PreviewAssets(root).texture("block/oak", 16, 16).cell("oak", "heistcraft:block/oak");
    return fixture.stage();
  }

  private Map<String, Object> doc(final String json) {
    return Docs.map(JsonReader.parse(json));
  }

  @Test
  void placesCubesAtAnOffsetAndFillsMissingFaces() {
    final Stage stage = stageWithOak();
    stage.add(
        doc(
            "{\"textures\":{\"wood\":\"heistcraft:block/oak\",\"all\":\"#wood\"},"
                + "\"elements\":["
                + PreviewAssets.CUBE
                + "]}"),
        0L,
        Docs.numbers(16L, 0L, 1.5));
    final Map<String, Object> cube = stage.elements().get(0);
    assertEquals(List.of(16L, 0L, 1.5), cube.get("from"));
    assertEquals(List.of(32L, 16L, 17.5), cube.get("to"));
    assertEquals(List.of(24L, 8L, 9.5), cube.get("origin"));
    final Map<String, Object> faces = Docs.map(cube.get("faces"));
    assertEquals(YTurn.FACES, List.copyOf(faces.keySet()));
    assertEquals(0L, Docs.map(faces.get("north")).get("texture"));
    assertEquals(List.of(0L, 0L, 16L, 16L), Docs.map(faces.get("north")).get("uv"));
    assertEquals(null, Docs.map(faces.get("up")).get("texture"));
    assertEquals(List.of(0L, 0L, 0L, 0L), Docs.map(faces.get("up")).get("uv"));
  }

  @ParameterizedTest
  @CsvSource({"0, 48, 48, 48", "1, 48, 0, 48", "2, 48, 0, 0", "0, -16, -16, -16", "0, 0, 0, 0"})
  void raisesEveryCubeFromTheMarkOn(
      final int first, final long by, final long firstCube, final long secondCube) {
    final Stage stage = stageWithOak();
    final Map<String, Object> model =
        doc(
            "{\"textures\":{\"all\":\"heistcraft:block/oak\"},\"elements\":["
                + PreviewAssets.CUBE
                + "]}");
    stage.add(model, 0L, Docs.numbers(0L, 0L, 0L));
    stage.add(model, 0L, Docs.numbers(16L, 0L, 0L));
    stage.raise(first, by);
    assertEquals(firstCube, Docs.list(stage.elements().get(0).get("from")).get(1));
    assertEquals(secondCube, Docs.list(stage.elements().get(1).get("from")).get(1));
  }

  @Test
  void raisesOnlyTheCubesAddedSinceTheMark() {
    final Stage stage = stageWithOak();
    final Map<String, Object> model =
        doc(
            "{\"textures\":{\"all\":\"heistcraft:block/oak\"},\"elements\":["
                + PreviewAssets.CUBE
                + "]}");
    stage.add(model, 0L, Docs.numbers(0L, 0L, 0L));
    stage.add(model, 0L, Docs.numbers(16L, 0L, 0L));
    stage.raise(1, 48L);
    stage.raise(0, 0L);
    assertEquals(List.of(0L, 0L, 0L), stage.elements().get(0).get("from"));
    assertEquals(List.of(16L, 48L, 0L), stage.elements().get(1).get("from"));
    assertEquals(List.of(32L, 64L, 16L), stage.elements().get(1).get("to"));
    assertEquals(List.of(24L, 56L, 8L), stage.elements().get(1).get("origin"));
  }

  @Test
  void skipsFacesWhoseTextureNeverResolves() {
    final Stage stage = stageWithOak();
    stage.add(doc("{\"elements\":[" + PreviewAssets.CUBE + "]}"), 0L, Docs.numbers(0L, 0L, 0L));
    assertEquals(
        null, Docs.map(Docs.map(stage.elements().get(0).get("faces")).get("north")).get("texture"));
    assertTrue(stage.textures().isEmpty());
  }

  @Test
  void registersEachTextureOnce() {
    final Stage stage = stageWithOak();
    assertEquals(0L, stage.texture("heistcraft:block/oak"));
    assertEquals(0L, stage.texture("heistcraft:block/oak"));
    assertEquals(1, stage.textures().size());
  }

  @Test
  void turnsByTheVariantRotationAndKeepsElementRotation() {
    final Stage stage = stageWithOak();
    stage.add(
        doc(
            "{\"textures\":{\"all\":\"heistcraft:block/oak\"},\"elements\":[{\"from\":[0,0,0],"
                + "\"to\":[2,16,16],\"faces\":{\"west\":{\"texture\":\"#all\",\"rotation\":90}},"
                + "\"rotation\":{\"origin\":[1,8,8],\"axis\":\"y\",\"angle\":45}}]}"),
        -270L,
        Docs.numbers(0L, 0L, 0L));
    final Map<String, Object> cube = stage.elements().get(0);
    assertEquals(List.of(0L, 0L, 0L), cube.get("from"));
    assertEquals(List.of(16L, 16L, 2L), cube.get("to"));
    assertEquals(List.of(8L, 8L, 1L), cube.get("origin"));
    assertEquals(List.of(0L, 45L, 0L), cube.get("rotation"));
    assertEquals(90L, Docs.map(Docs.map(cube.get("faces")).get("north")).get("rotation"));
  }

  @Test
  void savesWithoutATrailingNewlineAndListsEveryCube() throws IOException {
    final Stage stage = stageWithOak();
    stage.add(stage.resolve("heistcraft:block/oak"), 0L, Docs.numbers(0L, 0L, 0L));
    final Path out = root.resolve("nested/preview.bbmodel");
    assertEquals(out + " 1 cubes", stage.save(out));
    final String text = Files.readString(out);
    assertFalse(text.endsWith("\n"));
    final Map<String, Object> saved = Docs.map(JsonReader.parse(text));
    assertEquals(Arrays.asList(stage.elements().get(0).get("uuid")), saved.get("outliner"));
    assertEquals(1, Docs.list(saved.get("textures")).size());
  }
}
