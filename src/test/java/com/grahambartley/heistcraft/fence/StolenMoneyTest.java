package com.grahambartley.heistcraft.fence;

import static com.grahambartley.heistcraft.config.ConfigFixtures.with;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.config.FenceConfig;
import com.grahambartley.heistcraft.config.VaultConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class StolenMoneyTest {

  @ParameterizedTest
  @CsvSource({
    "true,false,true,true,true,true",
    "false,false,true,true,true,false",
    "true,true,true,true,true,false",
    "true,false,true,false,true,false",
    "true,false,false,true,true,false",
    "true,false,true,true,false,false"
  })
  @DisplayName(
      "only a stolen stack on an honest trade is refused, and only under all three settings")
  void refuses(
      final boolean stamped,
      final boolean asks,
      final boolean fenceOn,
      final boolean stolenOnly,
      final boolean vaultsOn,
      final boolean refused) {
    final FenceConfig config =
        with(FenceConfig.FENCE_ENABLED, fenceOn, FenceConfig.STOLEN_ONLY, stolenOnly).fence();
    final VaultConfig vaults = with(VaultConfig.VAULTS_ENABLED, vaultsOn).vaults();
    assertEquals(refused, StolenMoney.isRefused(stamped, asks, vaults, config));
  }
}
