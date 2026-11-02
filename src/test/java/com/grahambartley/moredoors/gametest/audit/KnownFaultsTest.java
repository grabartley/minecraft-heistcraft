package com.grahambartley.moredoors.gametest.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class KnownFaultsTest {

  private static final AuditFault FAULT =
      new AuditFault(AuditRule.REACH, "vault/a", 1, 2, 3, "out of reach");

  @Test
  void aLineIsItsKeyWithoutTheNote() {
    assertEquals(Set.of(FAULT.key()), KnownFaults.keys(List.of(FAULT.line(), "  ")));
  }

  @Test
  @DisplayName("a listed fault passes")
  void listedPasses() {
    assertTrue(KnownFaults.compare(List.of(FAULT), Set.of(FAULT.key())).passes());
  }

  @Test
  @DisplayName("a fault that is not listed fails and is named")
  void freshFails() {
    final KnownFaults.Verdict verdict = KnownFaults.compare(List.of(FAULT), Set.of());
    assertFalse(verdict.passes());
    assertTrue(verdict.report().contains("REACH vault/a 1,2,3"));
  }

  @Test
  @DisplayName("a listed fault that has been fixed fails until its line is deleted")
  void fixedFails() {
    final KnownFaults.Verdict verdict = KnownFaults.compare(List.of(), Set.of(FAULT.key()));
    assertFalse(verdict.passes());
    assertEquals(List.of(FAULT.key()), verdict.fixed());
  }
}
