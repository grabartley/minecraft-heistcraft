package com.grahambartley.heistcraft.gore;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonParser;
import com.grahambartley.shared.gore.api.BodyRule;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class BodyRuleAssetsTest {

  private static final Path DATA = Path.of("src/main/resources/data");
  private static final Path VANILLA = DATA.resolve("minecraft/gb_gore/body_rule");
  private static final Path OURS = DATA.resolve("heistcraft/gb_gore/body_rule");

  private static final Set<String> BITERS =
      Set.of("zombie", "husk", "drowned", "zombie_villager", "zombified_piglin");
  private static final Set<String> OTHER_HUMANOIDS =
      Set.of(
          "piglin",
          "piglin_brute",
          "skeleton",
          "stray",
          "bogged",
          "wither_skeleton",
          "villager",
          "wandering_trader",
          "witch",
          "vindicator",
          "evoker",
          "pillager",
          "illusioner");

  private static Set<String> mobsWith(final Path folder, final BodyRule rule) throws IOException {
    try (Stream<Path> files = Files.list(folder)) {
      return files
          .filter(file -> read(file).equals(rule))
          .map(file -> file.getFileName().toString().replace(".json", ""))
          .collect(Collectors.toCollection(TreeSet::new));
    }
  }

  private static BodyRule read(final Path file) {
    try {
      return BodyRule.CODEC
          .parse(JsonOps.INSTANCE, JsonParser.parseString(Files.readString(file)))
          .getOrThrow();
    } catch (final IOException ex) {
      throw new IllegalStateException("Could not read " + file, ex);
    }
  }

  private static BodyRule maimable(final boolean maimable, final boolean bites) {
    return new BodyRule(maimable, false, 1.0F, BodyRule.DEFAULT.cutting(), bites, false);
  }

  @Test
  @DisplayName("humanoid vanilla mobs lose parts, and the zombie family still bites with no arms")
  void humanoidsLoseParts() throws IOException {
    assertEquals(new TreeSet<>(BITERS), mobsWith(VANILLA, maimable(true, true)));
    assertEquals(new TreeSet<>(OTHER_HUMANOIDS), mobsWith(VANILLA, maimable(true, false)));
  }

  @Test
  @DisplayName("the Warden, the Wither, the Ender Dragon and the Auditor never lose parts")
  void bossesNeverLoseParts() throws IOException {
    assertEquals(
        new TreeSet<>(Set.of("warden", "wither", "ender_dragon")),
        mobsWith(VANILLA, maimable(false, false)));
    assertEquals(Set.of("auditor"), mobsWith(OURS, maimable(false, false)));
  }
}
