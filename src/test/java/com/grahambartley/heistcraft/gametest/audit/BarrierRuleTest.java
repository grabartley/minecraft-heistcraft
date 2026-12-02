package com.grahambartley.heistcraft.gametest.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.vault.site.VaultFixture;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class BarrierRuleTest {

  private static final String ROCK = "#########";
  private static final AuditCell SHUTTER =
      Sketch.cell("heistcraft:vault_shutter", "facing", "east");

  private static Sketch closet(final String wall) {
    final Sketch sketch =
        new Sketch()
            .use('s', SHUTTER)
            .layer(0, ROCK, ROCK, ROCK, ROCK, ROCK)
            .layer(4, ROCK, ROCK, ROCK, ROCK, ROCK);
    for (int y = 1; y <= 3; y++) {
      sketch.layer(y, ROCK, wall, "#...s...#", "#...#...#", ROCK);
    }
    for (int y = 1; y <= 3; y++) {
      sketch.fixture(VaultFixture.SHUTTER, 4, y, 2);
    }
    return sketch.way(1, 1, 2);
  }

  @Test
  @DisplayName("a shutter in a closed wall holds")
  void aClosedWallHolds() {
    final AuditSite site = closet("#...#...#").site();
    BarrierRule.check(site);
    assertFalse(Sketch.rules(site).contains(AuditRule.BARRIER_BYPASS));
  }

  @Test
  @DisplayName("a wall with a gap can be walked around, the Bank closet fault")
  void aGapBesideAShutterFails() {
    final AuditSite site = closet("#.......#").site();
    BarrierRule.check(site);
    assertEquals(List.of(AuditRule.BARRIER_BYPASS), Sketch.rules(site));
  }

  @Test
  @DisplayName("a route round a shutter that passes the kept way out is the allowed exception")
  void theWayOutIsTheException() {
    final AuditSite site = closet("#.......#").fixture(VaultFixture.WAY_OUT, 4, 1, 1).site();
    BarrierRule.check(site);
    assertFalse(Sketch.rules(site).contains(AuditRule.BARRIER_BYPASS));
  }

  private static Sketch room() {
    return new Sketch()
        .layer(0, ROCK, ROCK, ROCK, ROCK, ROCK)
        .layer(1, ROCK, "#.......#", "#.......#", "#.......#", ROCK)
        .layer(2, ROCK, "#.......#", "#.......#", "#.......#", ROCK)
        .way(1, 1, 1);
  }

  @Test
  @DisplayName("a lone fence in a room guards nothing")
  void aPointlessFenceFails() {
    final AuditSite site = room().layer(1, ROCK, ROCK.replace('#', ' '), "    f    ").site();
    BarrierRule.check(site);
    assertEquals(List.of(AuditRule.BARRIER_NO_REASON), Sketch.rules(site));
  }

  @Test
  @DisplayName("a fence penning a corner off has a reason")
  void aPenPasses() {
    final AuditSite site =
        room()
            .use('F', Sketch.cell("minecraft:oak_fence", "north", "true", "south", "true"))
            .layer(1, ROCK, "    F    ", "    F    ", "    F    ")
            .site();
    BarrierRule.check(site);
    assertTrue(site.faults().isEmpty(), () -> site.faults().toString());
  }

  @Test
  @DisplayName("a fence over a drop has a reason")
  void aFenceOverADropPasses() {
    final AuditSite site =
        new Sketch()
            .layer(-4, ROCK, ROCK, ROCK)
            .layer(
                0,
                ROCK,
                ".....    ".replace(' ', '.').replace('.', '#').substring(0, 5) + "....",
                ROCK)
            .layer(-1, "         ", "     ....", "         ")
            .layer(1, ROCK, "....f....", ROCK)
            .way(1, 1, 1)
            .site();
    BarrierRule.check(site);
    assertFalse(Sketch.rules(site).contains(AuditRule.BARRIER_NO_REASON));
  }

  @Test
  @DisplayName("a bar with nothing under or over it stands on nothing")
  void aFloatingBarFails() {
    final AuditSite site =
        room()
            .layer(1, ROCK, ROCK.replace('#', ' '), "    .    ")
            .layer(2, "         ", "         ", "    b    ")
            .site();
    BarrierRule.check(site);
    assertTrue(Sketch.rules(site).contains(AuditRule.BARRIER_UNSUPPORTED));
  }
}
