package com.grahambartley.heistcraft.tools.structures.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.structures.files.OutputTree;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class VaultProcessorsTest {

  @TempDir Path root;

  @Test
  void writesSevenProcessorLists() {
    final OutputTree out = new OutputTree(root);
    VaultProcessors.write(new WorldgenData(out));
    assertEquals(7, out.written().size());
  }

  @Test
  void writesProbabilitiesAsShortestFloats() throws IOException {
    VaultProcessors.write(new WorldgenData(new OutputTree(root)));
    final String text =
        Files.readString(root.resolve("worldgen/processor_list/vault/worn_road.json"));
    assertTrue(text.contains("\"probability\": 0.15"));
    assertTrue(text.contains("\"probability\": 0.08"));
  }
}
