package com.grahambartley.heistcraft.gametest.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.vault.site.VaultFixture;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class MobReachRuleTest {

  private static Sketch hall() {
    return new Sketch()
        .layer(0, "#########", "#########", "#########")
        .layer(1, "#########", ".........", "#########")
        .layer(2, "#########", ".........", "#########")
        .layer(3, "#########", "#########", "#########");
  }

  @Test
  @DisplayName("a Bellringer that can get within arm's length of a pull passes")
  void aBellringerReachesThePull() {
    final AuditSite site =
        hall()
            .fixture(VaultFixture.BELLRINGER_POST, 1, 1, 1)
            .fixture(VaultFixture.BELL_PULL, 7, 2, 1)
            .site();
    MobReachRule.check(site);
    assertTrue(site.faults().isEmpty());
  }

  @Test
  @DisplayName("a ladder stops a mob that a player would climb")
  void aLadderStopsAMob() {
    final Sketch sketch =
        hall()
            .use('w', Sketch.cell("minecraft:ladder", "facing", "east"))
            .layer(1, "#########", "....#....", "#########")
            .layer(2, "#########", "....#....", "#########")
            .fixture(VaultFixture.BELLRINGER_POST, 1, 1, 1)
            .fixture(VaultFixture.BELL_PULL, 7, 2, 1);
    final AuditSite site = sketch.site();
    MobReachRule.check(site);
    assertEquals(List.of(AuditRule.MOB_REACH), Sketch.rules(site));
  }

  @Test
  @DisplayName("a post too narrow for the mob posted there is a fault")
  void aPostMustFitItsMob() {
    final AuditCell ladder = Sketch.cell("minecraft:ladder", "facing", "north");
    final AuditSite site =
        hall()
            .use('l', ladder)
            .layer(1, "#########", ".l.......", "#########")
            .fixture(VaultFixture.BAILIFF_POST, 1, 1, 1)
            .site();
    MobReachRule.check(site);
    assertEquals(List.of(AuditRule.MOB_REACH), Sketch.rules(site));
  }

  @Test
  @DisplayName("a second post past where the first walk stopped is walked too")
  void aSecondPostIsWalkedFromWhereItStands() {
    final AuditSite site =
        hall()
            .fixture(VaultFixture.BELLRINGER_POST, 1, 1, 1)
            .fixture(VaultFixture.BELLRINGER_POST, 8, 1, 1)
            .fixture(VaultFixture.BELL_PULL, 3, 2, 1)
            .site();
    MobReachRule.check(site);
    assertTrue(site.faults().isEmpty());
  }

  @Test
  @DisplayName("a second post walled off from the pull is a fault though the first reaches it")
  void aWalledOffSecondPostIsAFault() {
    final AuditSite site =
        hall()
            .layer(1, "#########", "......#..", "#########")
            .layer(2, "#########", "......#..", "#########")
            .fixture(VaultFixture.BELLRINGER_POST, 1, 1, 1)
            .fixture(VaultFixture.BELLRINGER_POST, 8, 1, 1)
            .fixture(VaultFixture.BELL_PULL, 3, 2, 1)
            .site();
    MobReachRule.check(site);
    assertEquals(List.of(AuditRule.MOB_REACH), Sketch.rules(site));
  }
}
