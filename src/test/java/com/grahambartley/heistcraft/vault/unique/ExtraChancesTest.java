package com.grahambartley.heistcraft.vault.unique;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.mojang.serialization.JsonOps;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ExtraChancesTest {

  private static final Identifier MINT = Identifier.of("heistcraft", "mint");
  private static final Identifier BANK = Identifier.of("heistcraft", "bank");

  private static ExtraChances afterMisses(final int prizes) {
    ExtraChances chances = ExtraChances.NONE;
    for (int prize = 0; prize < prizes; prize++) {
      chances = chances.afterPrize(MINT, false);
    }
    return chances;
  }

  @Test
  @DisplayName("four prizes with no unique add 20 points to the fifth")
  void fourMisses() {
    assertEquals(20, afterMisses(4).in(MINT));
  }

  @Test
  @DisplayName("finding a unique takes the extra chance back to 0")
  void findResets() {
    assertEquals(0, afterMisses(4).afterPrize(MINT, true).in(MINT));
  }

  @Test
  @DisplayName("each kind of vault keeps its own extra chance")
  void perVault() {
    final ExtraChances chances = afterMisses(3).afterPrize(BANK, false);
    assertEquals(15, chances.in(MINT));
    assertEquals(5, chances.in(BANK));
    assertEquals(15, chances.afterPrize(BANK, true).in(MINT));
  }

  @Test
  @DisplayName("the extra chance stops at 100 points")
  void stopsAtCertain() {
    assertEquals(100, afterMisses(30).in(MINT));
  }

  @Test
  @DisplayName("the extra chance is the same after it is saved and read")
  void saved() {
    final ExtraChances chances = afterMisses(2).afterPrize(BANK, false);
    assertEquals(
        chances,
        ExtraChances.CODEC
            .parse(
                JsonOps.INSTANCE,
                ExtraChances.CODEC.encodeStart(JsonOps.INSTANCE, chances).getOrThrow())
            .getOrThrow());
  }
}
