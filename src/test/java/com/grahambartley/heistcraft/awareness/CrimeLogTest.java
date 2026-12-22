package com.grahambartley.heistcraft.awareness;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.awareness.CrimeLog.Act;
import com.grahambartley.shared.awareness.api.Watcher;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CrimeLogTest {

  private static final long SITE = 42L;
  private static final UUID ANNA = UUID.fromString("00000000-0000-0000-0000-00000000000a");
  private static final UUID BEN = UUID.fromString("00000000-0000-0000-0000-00000000000b");
  private static final Watcher GUARD =
      new Watcher.EntityWatcher(UUID.fromString("00000000-0000-0000-0000-0000000000c1"));
  private static final Watcher OTHER_GUARD =
      new Watcher.EntityWatcher(UUID.fromString("00000000-0000-0000-0000-0000000000c2"));

  private static List<Crime> crimes(final List<Act> acts) {
    return acts.stream().map(Act::crime).toList();
  }

  @Test
  @DisplayName("an act draws notice for three seconds and then stops")
  void drawsNoticeForThreeSeconds() {
    final CrimeLog log = new CrimeLog();
    log.commit(ANNA, Crime.FIGHTING, SITE, 100);
    assertTrue(log.drawsNotice(ANNA, 100));
    assertTrue(log.drawsNotice(ANNA, 100 + CrimeLog.NOTICE_TICKS));
    assertFalse(log.drawsNotice(ANNA, 101 + CrimeLog.NOTICE_TICKS));
    assertFalse(log.drawsNotice(BEN, 100));
  }

  @Test
  @DisplayName("each separate act is seen once, whoever sees it")
  void actsAreSeenOnce() {
    final CrimeLog log = new CrimeLog();
    log.commit(ANNA, Crime.EXTRA_BOX, SITE, 100);
    log.commit(ANNA, Crime.EXTRA_BOX, SITE, 110);
    assertEquals(List.of(Crime.EXTRA_BOX, Crime.EXTRA_BOX), crimes(log.witness(GUARD, ANNA, 120)));
    assertEquals(List.of(), log.witness(GUARD, ANNA, 121));
    assertEquals(List.of(), log.witness(OTHER_GUARD, ANNA, 121));
  }

  @Test
  @DisplayName("a crime that goes on is seen once by each watcher each time it is alerted")
  void ongoingCrimeIsSeenOncePerAlert() {
    final CrimeLog log = new CrimeLog();
    log.commit(ANNA, Crime.TRESPASS, SITE, 100);
    assertEquals(List.of(Crime.TRESPASS), crimes(log.witness(GUARD, ANNA, 100)));
    log.commit(ANNA, Crime.TRESPASS, SITE, 102);
    assertEquals(List.of(), log.witness(GUARD, ANNA, 102));
    assertEquals(List.of(Crime.TRESPASS), crimes(log.witness(OTHER_GUARD, ANNA, 102)));
    log.newAlert(GUARD, ANNA);
    assertEquals(List.of(Crime.TRESPASS), crimes(log.witness(GUARD, ANNA, 104)));
  }

  @Test
  @DisplayName("a crime that goes on keeps one act, refreshed while it goes on")
  void ongoingCrimeKeepsOneAct() {
    final CrimeLog log = new CrimeLog();
    log.commit(ANNA, Crime.PICKING, SITE, 100);
    log.commit(ANNA, Crime.PICKING, SITE, 150);
    assertEquals(1, log.witness(GUARD, ANNA, 200).size());
    assertTrue(log.drawsNotice(ANNA, 150 + CrimeLog.NOTICE_TICKS));
  }

  @Test
  @DisplayName("a stale act is never seen")
  void staleActsAreNotSeen() {
    final CrimeLog log = new CrimeLog();
    log.commit(ANNA, Crime.SNAPPED_PICK, SITE, 100);
    assertEquals(List.of(), log.witness(GUARD, ANNA, 161));
  }

  @Test
  @DisplayName("the players drawing notice are those with a fresh act")
  void playersWithFreshActs() {
    final CrimeLog log = new CrimeLog();
    log.commit(ANNA, Crime.FIGHTING, SITE, 100);
    log.commit(BEN, Crime.FIGHTING, SITE, 10);
    assertEquals(Set.of(ANNA), log.players(100));
  }

  @Test
  @DisplayName("pruning drops stale acts and clearing drops everything")
  void pruneAndClear() {
    final CrimeLog log = new CrimeLog();
    log.commit(ANNA, Crime.FIGHTING, SITE, 0);
    log.commit(BEN, Crime.FIGHTING, SITE, 100);
    log.prune(100);
    assertEquals(Set.of(BEN), log.players(0));
    log.clear();
    assertEquals(Set.of(), log.players(100));
  }

  @Test
  @DisplayName("a forgotten watcher sees an ongoing crime afresh")
  void forgettingAWatcherResetsItsAlert() {
    final CrimeLog log = new CrimeLog();
    log.commit(ANNA, Crime.TRESPASS, SITE, 100);
    log.witness(GUARD, ANNA, 100);
    log.forget(GUARD);
    assertEquals(List.of(Crime.TRESPASS), crimes(log.witness(GUARD, ANNA, 100)));
  }

  @Test
  @DisplayName("a player who leaves takes their acts and alerts with them")
  void forgettingAPlayerDropsTheirActsAndAlerts() {
    final CrimeLog log = new CrimeLog();
    log.commit(ANNA, Crime.TRESPASS, SITE, 100);
    log.witness(GUARD, ANNA, 100);
    log.forgetPlayer(ANNA);
    assertEquals(Set.of(), log.players(100));
    log.commit(ANNA, Crime.TRESPASS, SITE, 101);
    assertEquals(List.of(Crime.TRESPASS), crimes(log.witness(GUARD, ANNA, 101)));
  }
}
