package com.grahambartley.heistcraft.vault.kit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import com.grahambartley.heistcraft.vault.VaultType;
import com.mojang.serialization.JsonOps;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class SurveyTargetTest {

  private static SurveyTarget decode(final JsonElement stored) {
    return SurveyTarget.CODEC.parse(JsonOps.INSTANCE, stored).getOrThrow();
  }

  @ParameterizedTest
  @EnumSource(VaultType.class)
  @DisplayName("a stack saved before hideout maps still loads with its vault")
  void oldStacksLoad(final VaultType type) {
    final JsonElement stored = VaultType.CODEC.encodeStart(JsonOps.INSTANCE, type).getOrThrow();
    assertEquals(SurveyTarget.of(type), decode(stored));
  }

  @ParameterizedTest
  @EnumSource(VaultType.class)
  @DisplayName("a vault target saves exactly as a plain vault type did")
  void vaultTargetsSaveTheOldWay(final VaultType type) {
    assertEquals(
        VaultType.CODEC.encodeStart(JsonOps.INSTANCE, type).getOrThrow(),
        SurveyTarget.CODEC.encodeStart(JsonOps.INSTANCE, SurveyTarget.of(type)).getOrThrow());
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
  @DisplayName("an unknown id does not load")
  void unknownIdFails() {
    assertTrue(
        SurveyTarget.CODEC.parse(JsonOps.INSTANCE, new JsonPrimitive("no_such_place")).isError());
  }

  @ParameterizedTest
  @EnumSource(VaultType.class)
  @DisplayName("a vault target is named after its structure and shares the vault message")
  void vaultKeys(final VaultType type) {
    final SurveyTarget target = SurveyTarget.of(type);
    assertEquals("heistcraft.deed.structure." + type.id(), target.nameKey());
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
