package com.grahambartley.heistcraft.registry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class VanillaTagFileTest {

  @TempDir Path workspace;

  @Test
  @DisplayName("a tag resolves to the path the game loads it from")
  void aTagResolvesToItsLoadedPath() {
    assertEquals(
        workspace.resolve("block").resolve("doors.json"),
        new VanillaTagFile(workspace, "block", "doors").path());
  }

  @Test
  @DisplayName("plain string entries are read")
  void plainEntriesAreRead() throws IOException {
    final VanillaTagFile tag = write("[\"heistcraft:barn_door\", \"heistcraft:screen_door\"]");

    assertEquals(List.of("heistcraft:barn_door", "heistcraft:screen_door"), tag.values());
  }

  @Test
  @DisplayName("an optional entry is read by its id rather than throwing")
  void optionalEntriesAreReadByTheirId() throws IOException {
    final VanillaTagFile tag =
        write(
            "[{\"id\": \"heistcraft:barn_door\", \"required\": false}, \"heistcraft:screen_door\"]");

    assertEquals(List.of("heistcraft:barn_door", "heistcraft:screen_door"), tag.values());
  }

  @Test
  @DisplayName("a tag this mod does not ship reads as empty rather than failing")
  void anAbsentTagIsEmpty() throws IOException {
    assertEquals(List.of(), new VanillaTagFile(workspace, "block", "never_written").values());
  }

  @Test
  @DisplayName("membership is answered against the entries")
  void membershipIsAnsweredAgainstTheEntries() throws IOException {
    final VanillaTagFile tag = write("[\"heistcraft:barn_door\"]");

    assertTrue(tag.contains("heistcraft:barn_door"));
    assertFalse(tag.contains("heistcraft:glass_door"));
  }

  private VanillaTagFile write(final String values) throws IOException {
    final VanillaTagFile tag = new VanillaTagFile(workspace, "block", "doors");
    Files.createDirectories(tag.path().getParent());
    Files.writeString(tag.path(), "{\"values\": " + values + "}", StandardCharsets.UTF_8);
    return tag;
  }
}
