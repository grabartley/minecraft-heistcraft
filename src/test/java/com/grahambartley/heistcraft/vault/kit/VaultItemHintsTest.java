package com.grahambartley.heistcraft.vault.kit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.EnglishText;
import com.grahambartley.heistcraft.gunsmith.GunMod;
import java.util.Optional;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

class VaultItemHintsTest {

  @ParameterizedTest
  @ValueSource(
      strings = {
        "survey_map",
        "stethoscope",
        "rope_cutters",
        "thermal_drill",
        "skeleton_key",
        "sovereign_key",
        "whisper_pick",
        "seal",
        "noisemaker",
        "heist_mask",
        "reserve_mask",
        "gilding_kit",
        "crowbar",
        "glass_cutter",
        "grappling_hook",
        "breaching_charge",
        "caltrops",
        "cosh",
        "throwing_knife",
        "fibre_wire",
        "tranquilliser_pistol",
        "loot_bag"
      })
  @DisplayName("every heist item carries a hint with English text")
  void everyHeistItemHasAHint(final String path) {
    final String key = VaultItemHints.keyFor(Identifier.of("heistcraft", path)).orElseThrow();
    assertTrue(EnglishText.hasTextFor(key), "No shipped text for " + key);
  }

  @ParameterizedTest
  @EnumSource(GunMod.class)
  @DisplayName("every weapon mod carries a hint with English text")
  void everyWeaponModHasAHint(final GunMod mod) {
    final String key = VaultItemHints.keyFor(Identifier.of("heistcraft", mod.id())).orElseThrow();
    assertTrue(EnglishText.hasTextFor(key), "No shipped text for " + key);
  }

  @Test
  @DisplayName("an item with the same name from another mod gets no hint")
  void anotherModsItemGetsNoHint() {
    assertEquals(Optional.empty(), VaultItemHints.keyFor(Identifier.of("other", "seal")));
  }

  @Test
  @DisplayName("an unrelated item of this mod gets no hint")
  void anUnrelatedItemGetsNoHint() {
    assertEquals(Optional.empty(), VaultItemHints.keyFor(Identifier.of("heistcraft", "deed")));
  }
}
