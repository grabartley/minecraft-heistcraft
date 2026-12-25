package com.grahambartley.heistcraft;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PackageDependenciesRuleTest {

  private static final Path SOURCES = Path.of("src/main/java/com/grahambartley/heistcraft");
  private static final String IMPORT =
      "import (static )?com\\.grahambartley\\.heistcraft\\.%s\\..*";

  @ParameterizedTest(name = "{0} does not know about {1}")
  @CsvSource({
    "lock, vault",
    "lock, crew",
    "lock, fence",
    "stun, awareness",
    "stun, vault",
    "stun, crew",
    "stun, wanted",
    "stun, stealth",
    "awareness, stealth",
    "gunsmith, stealth",
    "thrown, stealth",
    "thrown, gadget",
    "gunsmith, gadget",
    "stun, gadget",
    "stealth, gadget",
    "jam, vault",
    "jam, gadget",
    "gadget, vault",
    "stealth, vault",
    "stealth, crew",
    "stealth, fence",
    "stealth, wanted",
    "awareness, wanted",
    "awareness, village",
    "wanted, village",
    "time, vault",
    "vault, wanted",
    "fence, wanted",
    "vault, skill",
    "advancement, skill",
    "passive, skill",
    "passive, vault",
    "passive, stealth",
    "passive, stun",
    "passive, awareness",
    "passive, lock"
  })
  @DisplayName("a feature that others build on never imports them back")
  void neverImportsBack(final String feature, final String user) throws IOException {
    final List<Path> files = javaFiles(SOURCES.resolve(feature));
    assertFalse(files.isEmpty(), "No sources found for " + feature);
    final List<String> found =
        files.stream()
            .flatMap(PackageDependenciesRuleTest::lines)
            .filter(line -> line.matches(IMPORT.formatted(user)))
            .toList();
    assertEquals(List.of(), found);
  }

  private static List<Path> javaFiles(final Path folder) throws IOException {
    try (Stream<Path> files = Files.walk(folder)) {
      return files.filter(file -> file.toString().endsWith(".java")).toList();
    }
  }

  private static Stream<String> lines(final Path file) {
    try {
      return Files.readAllLines(file).stream();
    } catch (final IOException failed) {
      throw new IllegalStateException("Could not read " + file, failed);
    }
  }
}
