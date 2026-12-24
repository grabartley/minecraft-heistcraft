package com.grahambartley.heistcraft.vault.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import java.util.Set;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class BoxCountTest {

  private static final Identifier CROWN = Identifier.of("heistcraft", "vault_crown");
  private static final Identifier KEY = Identifier.of("heistcraft", "skeleton_key");

  private static BoxCount holding(final Map<Identifier, Integer> uniques) {
    return new BoxCount(0, 0, uniques);
  }

  @Test
  @DisplayName("a unique was taken when fewer of it are left in the box")
  void taken() {
    final BoxCount full = holding(Map.of(CROWN, 1, KEY, 2));

    assertEquals(Set.of(), full.uniquesMissingFrom(full));
    assertEquals(Set.of(CROWN), full.uniquesMissingFrom(holding(Map.of(KEY, 2))));
    assertEquals(Set.of(KEY), full.uniquesMissingFrom(holding(Map.of(CROWN, 1, KEY, 1))));
    assertEquals(Set.of(CROWN, KEY), full.uniquesMissingFrom(holding(Map.of())));
  }

  @Test
  @DisplayName("a unique put into the box is not one taken")
  void putIn() {
    assertEquals(Set.of(), holding(Map.of()).uniquesMissingFrom(holding(Map.of(CROWN, 1))));
  }
}
