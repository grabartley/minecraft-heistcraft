package com.grahambartley.heistcraft.vault.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.vault.ShippedVaultTypes;
import com.grahambartley.heistcraft.vault.VaultType;
import com.grahambartley.heistcraft.vault.VaultTypes;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class VaultLootRollTest {

  @Test
  @DisplayName("a vault's prize table is named after the vault")
  void prizeFor() {
    assertEquals(
        Identifier.of("heistcraft", "gameplay/vault_prize/customs_house"),
        VaultLootRoll.prizeFor(VaultTypes.CUSTOMS_HOUSE).getValue());
  }

  @Test
  @DisplayName("every shipped vault has a prize table")
  void everyVaultHasAPrize() {
    for (final RegistryKey<VaultType> type : ShippedVaultTypes.all().keySet()) {
      final Identifier table = VaultLootRoll.prizeFor(type).getValue();
      assertNotNull(
          VaultLootRollTest.class.getResource(
              "/data/" + table.getNamespace() + "/loot_table/" + table.getPath() + ".json"),
          table.toString());
    }
  }
}
