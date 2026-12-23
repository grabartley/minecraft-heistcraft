package com.grahambartley.heistcraft.vault.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.vault.site.VaultRun;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GetawayRulesTest {

  private static final UUID PLAYER = UUID.fromString("11111111-2222-3333-4444-555555555555");

  @ParameterizedTest(name = "top prize {0}, got away {1}, pays {2}")
  @CsvSource({"true,true,true", "true,false,false", "false,true,false", "false,false,false"})
  @DisplayName("only a player who took the top prize and got out alive is paid")
  void paysOnlyAGetawayWithThePrize(
      final boolean tookPrize, final boolean gotAway, final boolean pays) {
    final VaultRun run = tookPrize ? VaultRun.quiet().withGetawayOwed(PLAYER) : VaultRun.quiet();

    assertEquals(pays, GetawayRules.pays(run, PLAYER, gotAway));
  }

  @ParameterizedTest(name = "luck {0}, quiet run {1}, rolled with {2}")
  @CsvSource({"0.0,false,0.0", "0.0,true,1.0", "2.0,true,3.0", "-1.0,false,-1.0"})
  @DisplayName("a quiet run rolls the getaway with extra luck")
  void aQuietRunAddsLuck(final float luck, final boolean quietRun, final float rolled) {
    assertEquals(rolled, GetawayRules.luck(luck, quietRun));
  }
}
