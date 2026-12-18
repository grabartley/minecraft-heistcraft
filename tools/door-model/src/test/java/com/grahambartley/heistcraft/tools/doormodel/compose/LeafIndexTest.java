package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LeafIndexTest {

  private static void index(final Path assets) throws IOException {
    Files.createDirectories(assets.resolve("door_leaves"));
    Files.writeString(
        assets.resolve("door_leaves/test_door.json"),
        "{\"sizes\":{\"2x2\":{\"left\":[\"a\",\"b\",\"c\",\"d\"],"
            + "\"right\":[\"e\",\"f\",\"g\",\"h\"]}}}");
  }

  @Test
  void aStyleWithNoIndexHasNoLeaves(@TempDir final Path assets) {
    assertEquals(Optional.empty(), LeafIndex.of("test_door", assets));
  }

  @ParameterizedTest
  @CsvSource({"0, 0, left, a", "1, 0, left, b", "0, 1, left, c", "1, 1, right, h"})
  void findsThePieceForACell(
      final int column,
      final int row,
      final String hinge,
      final String piece,
      @TempDir final Path assets)
      throws IOException {
    index(assets);
    assertEquals(
        Optional.of("heistcraft:block/leaf/test_door/" + piece),
        LeafIndex.of("test_door", assets).orElseThrow().model(2, 2, column, row, hinge));
  }

  @Test
  void aSizeTheIndexLacksHasNoPiece(@TempDir final Path assets) throws IOException {
    index(assets);
    assertEquals(
        Optional.empty(),
        LeafIndex.of("test_door", assets).orElseThrow().model(3, 2, 0, 0, "left"));
  }

  @ParameterizedTest
  @CsvSource({"0, left, p", "1, left, q", "1, right, s"})
  void findsTheFlapCutForAColumn(
      final int column, final String hinge, final String piece, @TempDir final Path assets)
      throws IOException {
    Files.createDirectories(assets.resolve("door_leaves"));
    Files.writeString(
        assets.resolve("door_leaves/test_door.json"),
        "{\"sizes\":{\"2x2\":{\"left\":[\"a\",\"b\",\"c\",\"d\"],"
            + "\"right\":[\"e\",\"f\",\"g\",\"h\"],"
            + "\"flap\":{\"left\":[\"p\",\"q\"],\"right\":[\"r\",\"s\"]}}}}");
    assertEquals(
        Optional.of("heistcraft:block/leaf/test_door/" + piece),
        LeafIndex.of("test_door", assets).orElseThrow().flapModel(2, 2, column, hinge));
  }

  @Test
  void aLeafWithNoFlapHasNoFlapCut(@TempDir final Path assets) throws IOException {
    index(assets);
    assertEquals(
        Optional.empty(),
        LeafIndex.of("test_door", assets).orElseThrow().flapModel(2, 2, 0, "left"));
    assertEquals(
        Optional.empty(),
        LeafIndex.of("test_door", assets).orElseThrow().flapModel(3, 2, 0, "left"));
  }
}
