package com.grahambartley.heistcraft.tools.structures.decor;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LoreKeysTest {

  @TempDir Path folder;

  @Test
  void listsKeysTheLangFileLacksSortedAndOnce() throws IOException {
    final Path lang = folder.resolve("en_us.json");
    Files.writeString(lang, "{\"a\": \"A\", \"c\": \"C\"}");
    assertEquals(List.of("b", "d"), LoreKeys.missing(List.of("d", "a", "b", "d", "c"), lang));
  }

  @Test
  void findsNothingMissingWhenEveryKeyIsTranslated() throws IOException {
    final Path lang = folder.resolve("en_us.json");
    Files.writeString(lang, "{\"a\": \"A\"}");
    assertEquals(List.of(), LoreKeys.missing(List.of("a"), lang));
  }
}
