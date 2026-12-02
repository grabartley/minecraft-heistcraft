package com.grahambartley.heistcraft.vault.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.vault.heat.HeatBand;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BoxTakeRulesTest {

  @ParameterizedTest
  @CsvSource({
    "ORDINARY,QUIET,0,false,false,false",
    "ORDINARY,QUIET,1,true,false,false",
    "TOP,QUIET,0,false,true,true",
    "TOP,QUIET,2,true,true,true",
    "TOP,STIRRING,0,false,true,false",
    "BONUS,ALARM,3,true,false,false"
  })
  void judgesHeatAsItStoodBeforeTheBox(
      final DepositBoxKind kind,
      final HeatBand band,
      final int boxes,
      final boolean extra,
      final boolean top,
      final boolean clean) {
    assertEquals(new BoxTakeRules(extra, top, clean), BoxTakeRules.of(kind, band, boxes));
  }
}
