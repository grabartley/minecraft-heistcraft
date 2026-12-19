package com.grahambartley.heistcraft.vault.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.vault.ShippedVaultTypes;
import com.grahambartley.heistcraft.vault.VaultType;
import com.grahambartley.heistcraft.vault.VaultTypes;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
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

  @Test
  @DisplayName("a prize roll is the same for the same run and box")
  void prizeSeedRepeats() {
    assertEquals(
        VaultLootRoll.prizeSeed(7L, 3L, 2, new BlockPos(1, 64, 9)),
        VaultLootRoll.prizeSeed(7L, 3L, 2, new BlockPos(1, 64, 9)));
  }

  @Test
  @DisplayName("each top box and each run rolls its own prize")
  void prizeSeedDiffers() {
    final long base = VaultLootRoll.prizeSeed(7L, 3L, 2, new BlockPos(1, 64, 9));
    assertNotEquals(base, VaultLootRoll.prizeSeed(7L, 3L, 2, new BlockPos(1, 56, 9)));
    assertNotEquals(base, VaultLootRoll.prizeSeed(7L, 3L, 3, new BlockPos(1, 64, 9)));
    assertNotEquals(base, VaultLootRoll.prizeSeed(7L, 4L, 2, new BlockPos(1, 64, 9)));
  }

  @Test
  @DisplayName("no two vaults share a prize table")
  void prizesDiffer() throws IOException {
    final Map<String, RegistryKey<VaultType>> seen = new HashMap<>();
    for (final RegistryKey<VaultType> type : ShippedVaultTypes.all().keySet()) {
      final Identifier table = VaultLootRoll.prizeFor(type).getValue();
      try (InputStream in =
          VaultLootRollTest.class.getResourceAsStream(
              "/data/" + table.getNamespace() + "/loot_table/" + table.getPath() + ".json")) {
        final String body = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        final RegistryKey<VaultType> twin = seen.put(body, type);
        assertNull(twin, type.getValue() + " has the same prize as " + twin);
      }
    }
  }
}
