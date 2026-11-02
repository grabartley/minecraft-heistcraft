package com.grahambartley.moredoors.vault.site;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class VaultRunEditTest {

  @Test
  @DisplayName("an untouched edit gives back an equal run")
  void untouchedEditKeepsEveryField() {
    final VaultRun run = VaultRun.quiet().withCooling(3).withLastRobbedDay(9L).asRetired();

    assertEquals(run, new VaultRunEdit(run).toRun());
  }

  @Test
  @DisplayName("an edit changes only the field it was told to")
  void editChangesOnlyItsField() {
    final VaultRun run = VaultRun.quiet().withCooling(3);
    final VaultRunEdit edit = new VaultRunEdit(run);

    edit.lastRobbedDay = 9L;

    assertEquals(run.withLastRobbedDay(9L), edit.toRun());
  }
}
