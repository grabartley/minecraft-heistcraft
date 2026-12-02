package com.grahambartley.heistcraft.compat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.hatch.HatchDefinition;
import com.grahambartley.heistcraft.hatch.ModHatches;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class HatchInfoTest {

  private static HatchDefinition named(final String name) {
    return ModHatches.DEFINITIONS.stream()
        .filter(hatch -> hatch.name().equals(name))
        .findFirst()
        .orElseThrow();
  }

  static Stream<HatchDefinition> hatches() {
    return ModHatches.DEFINITIONS.stream();
  }

  @ParameterizedTest
  @MethodSource("hatches")
  @DisplayName("every line of every hatch has shipped text")
  void everyLineShips(final HatchDefinition hatch) throws IOException {
    final JsonObject lang =
        JsonParser.parseString(
                Files.readString(Path.of("src/main/resources/assets/heistcraft/lang/en_us.json")))
            .getAsJsonObject();
    for (final String key : HatchInfo.keysFor(hatch)) {
      assertTrue(lang.has(key), key);
    }
  }

  @Test
  @DisplayName("the iron hatch says it opens to redstone only")
  void ironIsRedstoneOnly() {
    final List<String> keys = HatchInfo.keysFor(named("iron_hatch"));

    assertTrue(keys.contains(HatchInfo.REDSTONE_ONLY_KEY));
    assertFalse(keys.contains(HatchInfo.OPENS_BY_HAND_KEY));
  }

  @Test
  @DisplayName("the vault hatch says it is slow and has its own lock")
  void vaultHasItsOwnLock() {
    final List<String> keys = HatchInfo.keysFor(named("vault_hatch"));

    assertTrue(keys.contains(HatchInfo.HEAVY_KEY));
    assertTrue(keys.contains(HatchInfo.BUILT_IN_LOCK_KEY));
    assertFalse(keys.contains(HatchInfo.TAKES_A_LOCK_KEY));
  }

  @Test
  @DisplayName("a plain hatch takes a lock")
  void oakTakesALock() {
    assertEquals(
        1,
        HatchInfo.keysFor(named("oak_hatch")).stream()
            .filter(HatchInfo.TAKES_A_LOCK_KEY::equals)
            .count());
  }
}
