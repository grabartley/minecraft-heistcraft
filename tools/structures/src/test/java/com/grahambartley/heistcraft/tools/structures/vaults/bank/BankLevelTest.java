package com.grahambartley.heistcraft.tools.structures.vaults.bank;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BankLevelTest {

  @ParameterizedTest
  @CsvSource({"gold, minecraft:smooth_quartz", "diamond, minecraft:polished_deepslate"})
  void deeperLevelsAreDarker(final String metal, final String wall) {
    final BankLevel.Spec spec =
        Bank.LEVELS.stream().filter(s -> s.metal().equals(metal)).findFirst().orElseThrow();
    assertEquals(wall, BankLevel.build(spec, "a").get(0, 5, 0));
  }

  @Test
  void onlyTheGoldLevelOpensTheCoalRoute() {
    assertTrue(
        BankLevel.build(Bank.LEVELS.get(0), "a").jigsaws().stream()
            .anyMatch(j -> j.name().equals("bank_coal_door")));
    assertFalse(
        BankLevel.build(Bank.LEVELS.get(1), "a").jigsaws().stream()
            .anyMatch(j -> j.name().equals("bank_coal_door")));
  }

  @Test
  void theDiamondLevelIsTheBottom() {
    assertEquals(
        List.of("bank_diamond_door", "bank_level_top"),
        BankLevel.build(Bank.LEVELS.get(2), "b").jigsaws().stream().map(j -> j.name()).toList());
  }

  @ParameterizedTest
  @CsvSource({"0, 10, 11", "1, 8, 11", "2, 7, 12"})
  void cutsADoorwayAsWideAsTheVaultDoor(final int level, final int from, final int to) {
    final Template t = BankLevel.build(Bank.LEVELS.get(level), "a");
    assertEquals("minecraft:air", t.get(from, 3, BankLevel.D - 1));
    assertEquals("minecraft:air", t.get(to, 3, BankLevel.D - 1));
    assertFalse("minecraft:air".equals(t.get(to + 1, 3, BankLevel.D - 1)));
  }
}
