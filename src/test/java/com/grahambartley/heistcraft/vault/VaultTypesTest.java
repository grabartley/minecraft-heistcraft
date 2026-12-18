package com.grahambartley.heistcraft.vault;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mojang.serialization.JsonOps;
import net.minecraft.registry.RegistryKey;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VaultTypesTest {

  @ParameterizedTest
  @CsvSource({"waystation,heistcraft:waystation", "heistcraft:bank,heistcraft:bank", "x:y,x:y"})
  @DisplayName("a key read without a namespace is this mod's, so older saves still load")
  void keyOf(final String written, final String id) {
    final RegistryKey<VaultType> key = VaultTypes.keyOf(written).getOrThrow();
    assertEquals(id, key.getValue().toString());
    assertEquals(VaultTypes.REGISTRY, key.getRegistryRef());
  }

  @Test
  @DisplayName("a key is written with its namespace")
  void writesTheNamespace() {
    assertEquals(
        "heistcraft:mint",
        VaultTypes.KEY_CODEC
            .encodeStart(JsonOps.INSTANCE, VaultTypes.MINT)
            .getOrThrow()
            .getAsString());
  }

  @Test
  @DisplayName("an id that is not an identifier is refused")
  void refusesBadIds() {
    assertTrue(VaultTypes.keyOf("Not An Id").isError());
  }

  @Test
  @DisplayName("a vault is named by its path, with the namespace when it is not this mod's")
  void nameKey() {
    assertEquals("heistcraft.deed.structure.mint", VaultTypes.nameKey(VaultTypes.MINT));
    assertEquals(
        "heistcraft.deed.structure.pack.mint",
        VaultTypes.nameKey(
            RegistryKey.of(VaultTypes.REGISTRY, net.minecraft.util.Identifier.of("pack", "mint"))));
  }

  @Test
  @DisplayName("a vault's name is the path of its key")
  void name() {
    assertEquals("deep_reserve", VaultTypes.name(VaultTypes.DEEP_RESERVE));
  }
}
