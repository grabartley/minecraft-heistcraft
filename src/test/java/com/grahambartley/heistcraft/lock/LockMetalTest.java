package com.grahambartley.heistcraft.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.EnglishText;
import java.util.List;
import java.util.Optional;
import net.minecraft.text.TranslatableTextContent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LockMetalTest {

  @ParameterizedTest
  @CsvSource({
    "GOLD,gold_lock,gold_key",
    "COPPER,copper_lock,copper_key",
    "IRON,iron_lock,iron_key",
    "DIAMOND,diamond_lock,diamond_key",
    "NETHERITE,netherite_lock,netherite_key"
  })
  @DisplayName("a metal names its own lock and key")
  void namesItsItems(final LockMetal metal, final String lock, final String key) {
    assertEquals(lock, metal.lockName());
    assertEquals(key, metal.keyName());
  }

  @ParameterizedTest
  @CsvSource({"gold,GOLD", "copper,COPPER", "iron,IRON", "diamond,DIAMOND", "netherite,NETHERITE"})
  @DisplayName("a metal is found again by the name it serialises under")
  void isFoundByItsName(final String name, final LockMetal expected) {
    assertEquals(Optional.of(expected), LockMetal.byMetal(name));
  }

  @ParameterizedTest
  @CsvSource({"bronze", "GOLD", "''", "gold_lock"})
  @DisplayName("a name no metal answers to finds nothing")
  void findsNothingForAnUnknownName(final String name) {
    assertTrue(LockMetal.byMetal(name).isEmpty());
  }

  @ParameterizedTest
  @CsvSource({"GOLD,Gold", "COPPER,Copper", "IRON,Iron", "DIAMOND,Diamond", "NETHERITE,Netherite"})
  @DisplayName("a metal is labelled with its English name")
  void isLabelled(final LockMetal metal, final String label) {
    final String key = ((TranslatableTextContent) metal.label().getContent()).getKey();

    assertEquals(label, EnglishText.shipped().get(key).getAsString());
  }

  @Test
  @DisplayName("the metals run from softest to hardest")
  void runsFromSoftestToHardest() {
    assertEquals(
        List.of(
            LockMetal.GOLD,
            LockMetal.COPPER,
            LockMetal.IRON,
            LockMetal.DIAMOND,
            LockMetal.NETHERITE),
        LockMetal.softestFirst());
  }
}
