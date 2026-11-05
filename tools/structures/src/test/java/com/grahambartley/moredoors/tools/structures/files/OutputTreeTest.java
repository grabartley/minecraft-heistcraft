package com.grahambartley.moredoors.tools.structures.files;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.moredoors.tools.structures.nbt.Nbt;
import com.grahambartley.moredoors.tools.structures.nbt.NbtWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class OutputTreeTest {

  private static final FileTime OLD = FileTime.fromMillis(1_000_000L);

  @TempDir Path root;

  @Test
  void writesJsonIntoNestedFolders() throws IOException {
    new OutputTree(root).json("a/b/c.json", "{}\n");
    assertEquals("{}\n", Files.readString(root.resolve("a/b/c.json")));
  }

  @Test
  void writesGzippedNbtThatReadsBackAsTheSamePayload() {
    new OutputTree(root).nbt("t.nbt", Nbt.compound("x", 1));
    assertArrayEquals(
        NbtWriter.bytes(Nbt.compound("x", 1)), OutputTree.uncompressed(root.resolve("t.nbt")));
  }

  @Test
  void leavesAnUnchangedJsonFileAlone() throws IOException {
    final Path file = root.resolve("same.json");
    Files.writeString(file, "[]");
    Files.setLastModifiedTime(file, OLD);
    new OutputTree(root).json("same.json", "[]");
    assertEquals(OLD, Files.getLastModifiedTime(file));
  }

  @Test
  void leavesAnNbtFileAloneWhenOnlyItsCompressionDiffers() throws IOException {
    final Path file = root.resolve("same.nbt");
    new OutputTree(root).nbt("same.nbt", Nbt.compound("x", 1));
    final byte[] before = Files.readAllBytes(file);
    Files.setLastModifiedTime(file, OLD);
    new OutputTree(root).nbt("same.nbt", Nbt.compound("x", 1));
    assertEquals(OLD, Files.getLastModifiedTime(file));
    assertArrayEquals(before, Files.readAllBytes(file));
  }

  @Test
  void rewritesAFileWhoseContentChanged() throws IOException {
    new OutputTree(root).nbt("t.nbt", Nbt.compound("x", 1));
    new OutputTree(root).nbt("t.nbt", Nbt.compound("x", 2));
    assertArrayEquals(
        NbtWriter.bytes(Nbt.compound("x", 2)), OutputTree.uncompressed(root.resolve("t.nbt")));
  }

  @Test
  void remembersEveryFileItWasAskedToWrite() {
    final OutputTree tree = new OutputTree(root);
    tree.json("b.json", "{}");
    tree.nbt("a.nbt", Nbt.compound());
    assertEquals(Set.of("a.nbt", "b.json"), tree.written());
  }
}
