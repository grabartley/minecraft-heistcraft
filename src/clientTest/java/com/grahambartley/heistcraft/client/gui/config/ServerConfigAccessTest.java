package com.grahambartley.heistcraft.client.gui.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.EnglishText;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class ServerConfigAccessTest {

  @ParameterizedTest
  @CsvSource({
    "true,true,EDITABLE",
    "true,false,NOT_OPERATOR",
    "false,true,NOT_IN_WORLD",
    "false,false,NOT_IN_WORLD"
  })
  @DisplayName("editing follows operator permission in a world running the mod, and nothing else")
  void resolvesFromWorldAndPermission(
      final boolean inWorld, final boolean operator, final ServerConfigAccess expected) {
    assertEquals(expected, ServerConfigAccess.of(inWorld, operator));
  }

  @Test
  @DisplayName("an operator edits and sees no notice")
  void anOperatorEdits() {
    assertTrue(ServerConfigAccess.EDITABLE.editable());
    assertTrue(ServerConfigAccess.EDITABLE.showsServer());
    assertEquals(Optional.empty(), ServerConfigAccess.EDITABLE.messageKey());
  }

  @Test
  @DisplayName("a non-operator sees the server's values but cannot change them")
  void aNonOperatorOnlyReads() {
    assertEquals(false, ServerConfigAccess.NOT_OPERATOR.editable());
    assertTrue(ServerConfigAccess.NOT_OPERATOR.showsServer());
  }

  @Test
  @DisplayName("outside a world there are no server values to show")
  void outsideAWorldThereIsNothingToShow() {
    assertEquals(false, ServerConfigAccess.NOT_IN_WORLD.editable());
    assertEquals(false, ServerConfigAccess.NOT_IN_WORLD.showsServer());
  }

  @Test
  @DisplayName("a client with no game running cannot edit anything")
  void noClientCannotEdit() {
    assertEquals(ServerConfigAccess.NOT_IN_WORLD, ServerConfigAccess.of(null));
  }

  @ParameterizedTest
  @EnumSource(
      value = ServerConfigAccess.class,
      names = {"NOT_OPERATOR", "NOT_IN_WORLD"})
  @DisplayName("every access that cannot edit says why, in English")
  void everyRefusalSaysWhy(final ServerConfigAccess access) {
    assertTrue(EnglishText.hasTextFor(access.messageKey().orElseThrow()));
  }
}
