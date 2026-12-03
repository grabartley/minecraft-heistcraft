package com.grahambartley.heistcraft.gametest.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TemplateTest {

  @ParameterizedTest
  @CsvSource({
    "ROOM,vault/bank/hall_a,1,2,3,ROOM vault/bank/hall_a 1:2:3",
    "REACH,village/plains/shop,0,0,0,REACH village/plains/shop 0:0:0",
    "OVERHANG,x,-1,5,9,OVERHANG x -1:5:9"
  })
  @DisplayName("an exemption excuses the fault with its rule, template and position")
  void excuses(
      final AuditRule rule,
      final String template,
      final int x,
      final int y,
      final int z,
      final String key) {
    assertEquals(
        key.replace(':', ','), new Template.Exemption(rule, x, y, z, "why").excuses(template));
    assertEquals(
        new AuditFault(rule, template, x, y, z, "any note").key(),
        new Template.Exemption(rule, x, y, z, "why").excuses(template));
  }
}
