package com.grahambartley.heistcraft.explosive;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GrenadeTest {

  @Test
  @DisplayName("a frag bursts 60 ticks after the pin and a flashbang after 40")
  void fusesMatchTheSpec() {
    assertEquals(60, Grenade.FRAG.fuseTicks());
    assertEquals(40, Grenade.FLASHBANG.fuseTicks());
    assertEquals(40, Grenade.SMOKE.fuseTicks());
    assertEquals(40, Grenade.SLEEP_GAS.fuseTicks());
  }

  @ParameterizedTest
  @CsvSource({
    "FRAG, 0, 60",
    "FRAG, 25, 35",
    "FRAG, 60, 0",
    "FRAG, 90, 0",
    "FRAG, -5, 60",
    "FLASHBANG, 39, 1"
  })
  @DisplayName("cooking spends the fuse and never leaves it below zero")
  void cookingSpendsTheFuse(final Grenade grenade, final int held, final int left) {
    assertEquals(left, grenade.fuseLeft(held));
  }

  @Test
  @DisplayName("only the frag and the flashbang explode")
  void onlyFragAndFlashExplode() {
    assertTrue(Grenade.FRAG.explodes());
    assertTrue(Grenade.FLASHBANG.explodes());
    assertFalse(Grenade.SMOKE.explodes());
    assertFalse(Grenade.SLEEP_GAS.explodes());
  }

  @Test
  @DisplayName("each grenade has its own item id")
  void ids() {
    assertEquals("frag_grenade", Grenade.FRAG.id());
    assertEquals("flashbang", Grenade.FLASHBANG.id());
    assertEquals("smoke_grenade", Grenade.SMOKE.id());
    assertEquals("sleep_gas_grenade", Grenade.SLEEP_GAS.id());
  }
}
