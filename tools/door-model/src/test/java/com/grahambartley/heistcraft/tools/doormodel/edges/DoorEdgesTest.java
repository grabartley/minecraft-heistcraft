package com.grahambartley.heistcraft.tools.doormodel.edges;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DoorEdgesTest {

  private static final String DIRTY_BOTTOM =
      "{\"textures\":{\"t0\":\"x\"},\"elements\":["
          + "{\"from\":[0,0.1,0.2],\"to\":[16,16,2],\"faces\":{\"down\":{},\"north\":{}}},"
          + "{\"from\":[2,0,0],\"to\":[14,1,1],\"faces\":{\"down\":{},\"north\":{}}}]}";
  private static final String CLEAN_TOP =
      "{\n \"elements\": [{\"from\": [0, 0, 0], \"to\": [16, 16, 16],"
          + " \"faces\": {\"north\": {}, \"south\": {}, \"up\": {}}}]\n}";
  private static final String DIRTY_FLAP =
      "{\"elements\":[{\"from\":[0,0.2,0],\"to\":[16,16,16],\"faces\":{\"down\":{}}}]}";
  private static final String NO_ELEMENTS = "{\n \"ambientocclusion\": false\n}";
  private static final String DIRTY_ITEM =
      "{\"elements\":[{\"from\":[0,0.1,0],\"to\":[16,16,16],\"faces\":{\"down\":{}}}]}";

  @TempDir Path assets;

  private Path model(final String name, final String text) throws IOException {
    final Path file = assets.resolve("models/block").resolve(name);
    Files.createDirectories(file.getParent());
    return Files.writeString(file, text);
  }

  @Test
  void rewritesOnlyCellModelsWhoseEdgesMoved() throws IOException {
    final Path bottom = model("oak_door_bottom_first_left.json", DIRTY_BOTTOM);
    final Path top = model("oak_door_top_only_right_back.json", CLEAN_TOP);
    final Path flap = model("oak_door_flap_below_last_right.json", DIRTY_FLAP);
    final Path bare = model("oak_door_middle_inner_left.json", NO_ELEMENTS);
    final Path item = model("oak_door_item.json", DIRTY_ITEM);
    final Path notes = model("oak_door_bottom_first_left.txt", DIRTY_BOTTOM);

    assertEquals(2, DoorEdges.run(assets));

    assertEquals(
        "{\"textures\":{\"t0\":\"x\"},\"elements\":["
            + "{\"from\":[0,0,0],\"to\":[16,16,2],\"faces\":{\"down\":{},\"north\":{}}},"
            + "{\"from\":[2,0.08,0.08],\"to\":[14,1,1],\"faces\":{\"down\":{},\"north\":{}}}]}\n",
        Files.readString(bottom));
    assertEquals(
        "{\"elements\":[{\"from\":[0,0,0],\"to\":[16,16,16],\"faces\":{\"down\":{}}}]}\n",
        Files.readString(flap));
    assertEquals(CLEAN_TOP, Files.readString(top));
    assertEquals(NO_ELEMENTS, Files.readString(bare));
    assertEquals(DIRTY_ITEM, Files.readString(item));
    assertEquals(DIRTY_BOTTOM, Files.readString(notes));
  }

  @Test
  void changesNothingOnASecondRun() throws IOException {
    model("oak_door_bottom_first_left.json", DIRTY_BOTTOM);
    DoorEdges.run(assets);
    assertEquals(0, DoorEdges.run(assets));
  }

  @Test
  void findsNothingWithoutABlockModelsFolder() {
    assertEquals(0, DoorEdges.run(assets));
  }

  @Test
  void failsOnAMalformedCellModelAndLeavesItAlone() throws IOException {
    final Path file = model("oak_door_bottom_first_left.json", "{not json");
    assertThrows(RuntimeException.class, () -> DoorEdges.run(assets));
    assertEquals("{not json", Files.readString(file));
  }

  @Test
  void failsWhenAMatchingModelCannotBeRewritten() throws IOException {
    final Path file = model("oak_door_bottom_first_left.json", DIRTY_BOTTOM);
    file.toFile().setWritable(false);
    try {
      assertThrows(UncheckedIOException.class, () -> DoorEdges.run(assets));
    } finally {
      file.toFile().setWritable(true);
    }
  }

  @ParameterizedTest
  @CsvSource({
    "oak_door_bottom_first_left.json, true",
    "oak_door_middle_inner_right.json, true",
    "oak_door_top_only_left_forward.json, true",
    "oak_door_flap_none_last_right_back.json, true",
    "oak_door_bottom_above_only_right.json, true",
    "oak_door_bottom_first.json, false",
    "oak_door_side_first_left.json, false",
    "oak_door_bottom_first_left_open.json, false",
    "oak_door_bottom_first_left.json.bak, false",
    "oak_door_item.json, false"
  })
  void recognisesDoorCellModelNames(final String name, final boolean cell) {
    assertEquals(cell, DoorEdges.CELL.matcher(name).find());
  }
}
