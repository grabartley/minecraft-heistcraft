package com.grahambartley.heistcraft.tools.doormodel.materials;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class MaterialsExportTest {

  @TempDir Path dir;

  private Map<String, Object> written() {
    final Path file = dir.resolve("deep/folder/door_materials.json");
    MaterialsExport.write(file);
    return JsonReader.object(file);
  }

  @Test
  void writesTheFourTablesInOrderIntoANewFolder() {
    assertEquals(
        List.of("panels", "bordered", "dyes", "glint"), new ArrayList<>(written().keySet()));
  }

  @Test
  @SuppressWarnings("unchecked")
  void panelsAreSortedByStyleWithTheVanillaNamespace() {
    final Map<String, Object> panels = (Map<String, Object>) written().get("panels");
    assertEquals(List.of("saloon_door", "vault_door"), new ArrayList<>(panels.keySet()));
    assertEquals("minecraft:block/iron_block", panels.get("vault_door"));
  }

  @Test
  @SuppressWarnings("unchecked")
  void listsHoldTheTables() {
    final Map<String, Object> values = written();
    assertEquals(DoorMaterials.DYES, values.get("dyes"));
    final List<Object> bordered = (List<Object>) values.get("bordered");
    assertEquals(31, bordered.size());
    assertEquals(DoorMaterials.BORDERED, new HashSet<>(bordered));
    assertEquals(bordered.stream().map(String.class::cast).sorted().toList(), bordered);
    assertEquals(
        Map.of("long", "@v:block/glass[2,2,5,5]^", "short", "@v:block/glass[12,12,14,14]^"),
        values.get("glint"));
  }

  @Test
  void writesIndentedJsonEndingInANewline() throws IOException {
    final Path file = dir.resolve("door_materials.json");
    MaterialsExport.write(file);
    final String text = Files.readString(file);
    assertTrue(text.startsWith("{\n  \"panels\": {\n    \"saloon_door\": "));
    assertTrue(text.endsWith("}\n"));
  }

  @Test
  void failsWhenTheFolderCannotBeMade() throws IOException {
    final Path blocker = Files.writeString(dir.resolve("blocker"), "x");
    assertThrows(
        UncheckedIOException.class, () -> MaterialsExport.write(blocker.resolve("out.json")));
  }
}
