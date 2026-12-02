package com.grahambartley.heistcraft.tools.structures.files;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grahambartley.heistcraft.tools.structures.nbt.Nbt;
import com.grahambartley.heistcraft.tools.structures.nbt.NbtFiles;
import com.grahambartley.heistcraft.tools.structures.nbt.NbtWriter;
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
        NbtWriter.bytes(Nbt.compound("x", 1)), NbtFiles.payload(root.resolve("t.nbt")));
  }

  @Test
  void refusesASecondWriteToTheSamePath() {
    final OutputTree tree = new OutputTree(root);
    tree.json("a.json", "{}");
    assertThrows(IllegalStateException.class, () -> tree.json("a.json", "[]"));
  }

  @Test
  void remembersEveryFileItWasAskedToWrite() {
    final OutputTree tree = new OutputTree(root);
    tree.json("b.json", "{}");
    tree.nbt("a.nbt", Nbt.compound());
    assertEquals(Set.of("a.nbt", "b.json"), tree.written());
  }
}
