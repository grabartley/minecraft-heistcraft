package com.grahambartley.heistcraft.vault.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.site.VaultRun;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BonusPoolTest {

  private static final UUID PLAYER = new UUID(0L, 1L);
  private static final UUID FRIEND = new UUID(0L, 2L);

  @ParameterizedTest
  @CsvSource({
    "BONUS,QUIET,true",
    "BONUS,ALARM,true",
    "LOCKER,QUIET,false",
    "LOCKER,ALARM,true",
    "ORDINARY,ALARM,false",
    "TOP,QUIET,false",
    "CREW,ALARM,false",
    "RESCUE,ALARM,false"
  })
  @DisplayName("the bonus box pays the bonus pool, and so does a locker at alarm")
  void whichBoxesPay(final DepositBoxKind kind, final HeatBand band, final boolean due) {
    assertEquals(due, BonusPool.due(VaultRun.quiet().withHeat(0, band), kind, PLAYER));
  }

  @Test
  @DisplayName("a player gets the bonus pool once a run, whichever box they reach first")
  void paysOnceARun() {
    final VaultRun paid = VaultRun.quiet().withHeat(100, HeatBand.ALARM).withBonusPaid(PLAYER);
    assertFalse(BonusPool.due(paid, DepositBoxKind.BONUS, PLAYER));
    assertFalse(BonusPool.due(paid, DepositBoxKind.LOCKER, PLAYER));
    assertTrue(BonusPool.due(paid, DepositBoxKind.LOCKER, FRIEND));
    assertTrue(BonusPool.due(paid.rearmed(), DepositBoxKind.BONUS, PLAYER));
  }
}
