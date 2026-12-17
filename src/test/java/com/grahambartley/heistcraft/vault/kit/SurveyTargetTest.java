package com.grahambartley.heistcraft.vault.kit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.mojang.serialization.JsonOps;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SurveyTargetTest {

  private static SurveyTarget decode(final JsonElement stored) {
    return SurveyTarget.CODEC.parse(JsonOps.INSTANCE, stored).getOrThrow();
  }

  @ParameterizedTest
  @ValueSource(
      strings = {"waystation", "customs_house", "mint", "bank", "deep_reserve", "black_treasury"})
  @DisplayName("a stack saved with a bare vault name still loads with its vault")
  void oldStacksLoad(final String name) {
    assertEquals(SurveyTarget.of(VaultTypes.key(name)), decode(new JsonPrimitive(name)));
  }

  @Test
  @DisplayName("a vault target survives a save and a load, with its namespace")
  void vaultRoundTrips() {
    final JsonElement saved =
        SurveyTarget.CODEC
            .encodeStart(JsonOps.INSTANCE, SurveyTarget.of(VaultTypes.MINT))
            .getOrThrow();
    assertEquals(new JsonPrimitive("heistcraft:mint"), saved);
    assertEquals(SurveyTarget.of(VaultTypes.MINT), decode(saved));
  }

  @Test
  @DisplayName("a hideout target survives a save and a load")
  void hideoutRoundTrips() {
    assertEquals(
        SurveyTarget.HIDEOUT,
        decode(
            SurveyTarget.CODEC.encodeStart(JsonOps.INSTANCE, SurveyTarget.HIDEOUT).getOrThrow()));
  }

  @Test
  @DisplayName("a vault a data pack names loads, so its maps survive a reload")
  void dataPackVaultLoads() {
    assertEquals(
        SurveyTarget.of(VaultTypes.key("lighthouse")), decode(new JsonPrimitive("lighthouse")));
  }

  @Test
  @DisplayName("an id that is not an identifier does not load")
  void badIdFails() {
    assertTrue(
        SurveyTarget.CODEC.parse(JsonOps.INSTANCE, new JsonPrimitive("No Such Place")).isError());
  }

  @Test
  @DisplayName("a vault target is named after its structure and shares the vault message")
  void vaultKeys() {
    final SurveyTarget target = SurveyTarget.of(VaultTypes.DEEP_RESERVE);
    assertEquals("heistcraft.deed.structure.deep_reserve", target.nameKey());
    assertEquals("heistcraft.survey_map.none", target.noneKey());
  }

  @Test
  @DisplayName("a hideout target has its own name and message")
  void hideoutKeys() {
    assertTrue(SurveyTarget.HIDEOUT.isHideout());
    assertEquals("heistcraft.survey_map.hideout", SurveyTarget.HIDEOUT.nameKey());
    assertEquals("heistcraft.survey_map.none_hideout", SurveyTarget.HIDEOUT.noneKey());
  }
}
