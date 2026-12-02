package com.grahambartley.heistcraft.tools.structures.vaults.bank;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BankShaftsTest {

  @Test
  void aShaftWellHasALadderAndTwoChains() {
    final Template t = new Template("x", 6, 4, 6);
    BankShafts.shaftWell(t, 0, 0, 0, 3);
    assertEquals("minecraft:ladder[facing=east]", t.get(1, 2, 2));
    assertEquals("minecraft:chain[axis=y]", t.get(3, 2, 2));
    assertEquals("minecraft:smooth_stone", t.get(0, 2, 0));
  }

  @Test
  void aCageRowIsThreeMarkersHigh() {
    final Template t = new Template("x", 2, 4, 3);
    BankShafts.cageRow(t, 0, 0, 0, 1);
    assertEquals(6, t.fixtures().stream().filter(f -> f.kind().equals("cage")).count());
  }

  @ParameterizedTest
  @CsvSource({"8, 6, true", "12, 10, true", "13, 6, false", "8, 5, false"})
  void knowsTheShaftFootprint(final int x, final int z, final boolean inside) {
    assertEquals(inside, BankShafts.inShaft(x, z));
  }
}
