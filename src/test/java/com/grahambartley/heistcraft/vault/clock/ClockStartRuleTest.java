package com.grahambartley.heistcraft.vault.clock;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ClockStartRuleTest {

  private static final Path SOURCES = Path.of("src/main/java/com/grahambartley/heistcraft");

  @Test
  @DisplayName("only a turned key, a finished pick, a keyhole switch or a broken lock opens a lock")
  void everyWayALockIsOpened() throws IOException {
    assertEquals(
        Set.of(
            "lock/LockUse.java",
            "lock/LockBreakListener.java",
            "lock/pick/PickTargets.java",
            "keyhole/KeyholeUse.java"),
        filesWith("LockUseEvents.OPENED.invoker()"));
  }

  @Test
  @DisplayName("besides locks, only vault doors, drills, boxes and attacks start the clock")
  void everyOtherActThatStartsTheClock() throws IOException {
    assertEquals(
        Set.of(
            "awareness/Provocations.java",
            "vault/kit/ThermalDrillItem.java",
            "vault/kit/ThermalDrilling.java",
            "vault/loot/DepositBoxOpening.java",
            "vault/relic/SealedDoorKeys.java",
            "vault/seal/SealedDoorExits.java",
            "vault/twin/TwinKeyholeUse.java"),
        filesWith("HeistClocks.start("));
  }

  private static Set<String> filesWith(final String call) throws IOException {
    try (Stream<Path> files = Files.walk(SOURCES)) {
      return files
          .filter(file -> file.toString().endsWith(".java"))
          .filter(file -> read(file).contains(call))
          .map(file -> SOURCES.relativize(file).toString())
          .collect(Collectors.toCollection(TreeSet::new));
    }
  }

  private static String read(final Path file) {
    try {
      return Files.readString(file);
    } catch (final IOException failed) {
      throw new IllegalStateException("Could not read " + file, failed);
    }
  }
}
