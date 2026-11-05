package com.grahambartley.moredoors.tools.structures;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class StructureGeneratorTest {

  private static final Path REPO = Path.of("../..").toAbsolutePath().normalize();
  private static final Path DATA = REPO.resolve("src/main/resources/data/more-doors");
  private static final Path LANG =
      REPO.resolve("src/main/resources/assets/more-doors/lang/en_us.json");

  @TempDir Path scratch;

  @ParameterizedTest
  @ValueSource(strings = {"", "write", "check a b", "generate a b"})
  void printsUsageForUnknownArguments(final String args) {
    assertEquals(
        List.of(StructureGenerator.USAGE),
        StructureGenerator.run(args.isEmpty() ? new String[0] : args.split(" ")));
  }

  @Test
  void everyGeneratedFileMatchesWhatShips() {
    assertEquals(List.of(), StructureGenerator.check(DATA, LANG, scratch.resolve("out")));
  }

  @Test
  void reportsLoreKeysMissingFromTheLangFile() throws IOException {
    final Path lang = scratch.resolve("en_us.json");
    Files.writeString(lang, "{}");
    final List<String> problems = StructureGenerator.check(DATA, lang, scratch.resolve("out"));
    assertTrue(problems.getLast().startsWith("lore keys missing from en_us.json: "));
    assertTrue(problems.getLast().contains("book.more-doors.lore.hideout.informant.title"));
  }

  @Test
  void checkStartsFromAnEmptyScratchFolder() throws IOException {
    final Path out = scratch.resolve("out");
    Files.createDirectories(out.resolve("structure"));
    Files.writeString(out.resolve("structure/leftover.nbt"), "");
    StructureGenerator.check(DATA, LANG, out);
    assertTrue(Files.notExists(out.resolve("structure/leftover.nbt")));
  }
}
