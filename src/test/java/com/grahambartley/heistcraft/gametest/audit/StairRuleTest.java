package com.grahambartley.heistcraft.gametest.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class StairRuleTest {

  private static final String ROCK = "########";

  @Test
  @DisplayName("a flight rising one block per run onto a landing passes")
  void aGoodFlightPasses() {
    final AuditSite site =
        new Sketch()
            .layer(0, ROCK, "#e######", ROCK)
            .layer(1, ROCK, "..e#####", ROCK)
            .layer(2, ROCK, "...e####", ROCK)
            .layer(3, ROCK, "........", ROCK)
            .layer(4, ROCK, "........", ROCK)
            .layer(5, ROCK, "........", ROCK)
            .way(0, 1, 1)
            .site();
    StairRule.check(site);
    assertTrue(site.faults().isEmpty(), () -> site.faults().toString());
  }

  @Test
  @DisplayName("a step that climbs a block and a half at once is the Bank front steps fault")
  void aDoubleRiseFails() {
    final AuditSite site =
        new Sketch()
            .layer(0, ROCK, "#e######", ROCK)
            .layer(1, ROCK, "..######", ROCK)
            .layer(2, ROCK, "..e#####", ROCK)
            .layer(3, ROCK, "...#####", ROCK)
            .layer(4, ROCK, "........", ROCK)
            .way(0, 2, 1)
            .site();
    StairRule.check(site);
    assertEquals(List.of(AuditRule.STAIR_RISE), Sketch.rules(site));
    assertEquals(1, site.faults().getFirst().x());
  }

  @Test
  @DisplayName("a lone stair used as a seat is left alone")
  void aSeatPasses() {
    final AuditSite site =
        new Sketch()
            .layer(0, ROCK, ROCK, ROCK)
            .layer(1, ROCK, "...e....", ROCK)
            .layer(2, ROCK, "........", ROCK)
            .way(0, 1, 1)
            .site();
    StairRule.check(site);
    assertTrue(site.faults().isEmpty());
  }

  @Test
  @DisplayName("a stair buried under another one is not a tread")
  void aBuriedStairIsSkipped() {
    final AuditSite site =
        new Sketch()
            .layer(0, ROCK, ROCK, ROCK)
            .layer(1, ROCK, "...e####", ROCK)
            .layer(2, ROCK, "...e####", ROCK)
            .layer(3, ROCK, "....####", ROCK)
            .way(0, 2, 1)
            .site();
    StairRule.check(site);
    assertTrue(site.faults().stream().noneMatch(fault -> fault.y() == 1));
  }

  @Test
  @DisplayName("a flight with a ceiling on its treads has no headroom")
  void lowCeilingFails() {
    final AuditSite site =
        new Sketch()
            .layer(0, ROCK, "#e######", ROCK)
            .layer(1, ROCK, "..e.....", ROCK)
            .layer(2, ROCK, "...#####", ROCK)
            .layer(3, ROCK, "..######", ROCK)
            .way(0, 1, 1)
            .site();
    StairRule.check(site);
    assertTrue(Sketch.rules(site).contains(AuditRule.STAIR_HEADROOM));
  }
}
