package com.grahambartley.heistcraft.awareness;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.awareness.CrimeLog.Act;
import com.grahambartley.heistcraft.awareness.CrimeLog.Witnessed;
import com.grahambartley.shared.awareness.api.Watcher;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CrimeLogTest {

  private static final long SITE = 42L;
  private static final BlockPos CHEST = new BlockPos(3, 64, 5);
  private static final UUID ANNA = UUID.fromString("00000000-0000-0000-0000-00000000000a");
  private static final UUID BEN = UUID.fromString("00000000-0000-0000-0000-00000000000b");
  private static final Watcher GUARD =
      new Watcher.EntityWatcher(UUID.fromString("00000000-0000-0000-0000-0000000000c1"));
  private static final Watcher OTHER_GUARD =
      new Watcher.EntityWatcher(UUID.fromString("00000000-0000-0000-0000-0000000000c2"));

  private static Act act(final Crime crime, final long tick) {
    return new Act(crime, Optional.of(SITE), tick, false);
  }

  private static Act maskedAct(final Crime crime, final long tick) {
    return new Act(crime, Optional.of(SITE), tick, true);
  }

  private static List<Crime> crimes(final List<Witnessed> seen) {
    return seen.stream().map(witnessed -> witnessed.act().crime()).toList();
  }

  @Test
  @DisplayName("an act draws notice for three seconds and then stops")
  void drawsNoticeForThreeSeconds() {
    final CrimeLog log = new CrimeLog();
    log.commit(ANNA, act(Crime.FIGHTING, 100));
    assertTrue(log.drawsNotice(ANNA, Onlookers.ORDER, 100));
    assertTrue(log.drawsNotice(ANNA, Onlookers.ORDER, 100 + CrimeLog.NOTICE_TICKS));
    assertFalse(log.drawsNotice(ANNA, Onlookers.ORDER, 101 + CrimeLog.NOTICE_TICKS));
    assertFalse(log.drawsNotice(BEN, Onlookers.ORDER, 100));
  }

  @Test
  @DisplayName("each separate act is seen once, whoever sees it")
  void actsAreSeenOnce() {
    final CrimeLog log = new CrimeLog();
    log.commit(ANNA, act(Crime.EXTRA_BOX, 100));
    log.commit(ANNA, act(Crime.EXTRA_BOX, 110));
    assertEquals(
        List.of(Crime.EXTRA_BOX, Crime.EXTRA_BOX),
        crimes(log.witness(GUARD, Onlookers.ORDER, ANNA, 120)));
    assertEquals(List.of(), log.witness(GUARD, Onlookers.ORDER, ANNA, 121));
    assertEquals(List.of(), log.witness(OTHER_GUARD, Onlookers.ORDER, ANNA, 121));
  }

  @Test
  @DisplayName("a crime that goes on is seen once by each watcher each time it is alerted")
  void ongoingCrimeIsSeenOncePerAlert() {
    final CrimeLog log = new CrimeLog();
    log.commit(ANNA, act(Crime.TRESPASS, 100));
    assertEquals(List.of(Crime.TRESPASS), crimes(log.witness(GUARD, Onlookers.ORDER, ANNA, 100)));
    log.commit(ANNA, act(Crime.TRESPASS, 102));
    assertEquals(List.of(), log.witness(GUARD, Onlookers.ORDER, ANNA, 102));
    assertEquals(
        List.of(Crime.TRESPASS), crimes(log.witness(OTHER_GUARD, Onlookers.ORDER, ANNA, 102)));
    log.newAlert(GUARD, ANNA);
    assertEquals(List.of(Crime.TRESPASS), crimes(log.witness(GUARD, Onlookers.ORDER, ANNA, 104)));
  }

  @Test
  @DisplayName("a crime that goes on keeps one act, refreshed while it goes on")
  void ongoingCrimeKeepsOneAct() {
    final CrimeLog log = new CrimeLog();
    log.commit(ANNA, act(Crime.PICKING, 100));
    log.commit(ANNA, act(Crime.PICKING, 150));
    assertEquals(1, log.witness(GUARD, Onlookers.ORDER, ANNA, 200).size());
    assertTrue(log.drawsNotice(ANNA, Onlookers.ORDER, 150 + CrimeLog.NOTICE_TICKS));
  }

  @Test
  @DisplayName("a stale act is never seen")
  void staleActsAreNotSeen() {
    final CrimeLog log = new CrimeLog();
    log.commit(ANNA, act(Crime.SNAPPED_PICK, 100));
    assertEquals(List.of(), log.witness(GUARD, Onlookers.ORDER, ANNA, 161));
  }

  @Test
  @DisplayName("the players drawing notice are those with a fresh act")
  void playersWithFreshActs() {
    final CrimeLog log = new CrimeLog();
    log.commit(ANNA, act(Crime.FIGHTING, 100));
    log.commit(BEN, act(Crime.FIGHTING, 10));
    assertEquals(Set.of(ANNA), log.players(Onlookers.ORDER, 100));
  }

  @Test
  @DisplayName("pruning drops stale acts and clearing drops everything")
  void pruneAndClear() {
    final CrimeLog log = new CrimeLog();
    log.commit(ANNA, act(Crime.FIGHTING, 0));
    log.commit(BEN, act(Crime.FIGHTING, 100));
    log.prune(100);
    assertEquals(Set.of(BEN), log.players(Onlookers.ORDER, 0));
    log.clear();
    assertEquals(Set.of(), log.players(Onlookers.ORDER, 100));
  }

  @Test
  @DisplayName("a forgotten watcher sees an ongoing crime afresh")
  void forgettingAWatcherResetsItsAlert() {
    final CrimeLog log = new CrimeLog();
    log.commit(ANNA, act(Crime.TRESPASS, 100));
    log.witness(GUARD, Onlookers.ORDER, ANNA, 100);
    log.forget(GUARD);
    assertEquals(List.of(Crime.TRESPASS), crimes(log.witness(GUARD, Onlookers.ORDER, ANNA, 100)));
  }

  @Test
  @DisplayName("a player who leaves takes their acts and alerts with them")
  void forgettingAPlayerDropsTheirActsAndAlerts() {
    final CrimeLog log = new CrimeLog();
    log.commit(ANNA, act(Crime.TRESPASS, 100));
    log.witness(GUARD, Onlookers.ORDER, ANNA, 100);
    log.forgetPlayer(ANNA);
    assertEquals(Set.of(), log.players(Onlookers.ORDER, 100));
    log.commit(ANNA, act(Crime.TRESPASS, 101));
    assertEquals(List.of(Crime.TRESPASS), crimes(log.witness(GUARD, Onlookers.ORDER, ANNA, 101)));
  }

  @Test
  @DisplayName("a crime seen behind a mask is seen again, but is no news, once the mask comes off")
  void takingTheMaskOffShowsTheFace() {
    final CrimeLog log = new CrimeLog();
    log.commit(ANNA, maskedAct(Crime.TRESPASS, 100));
    assertEquals(
        List.of(new Witnessed(maskedAct(Crime.TRESPASS, 100), true)),
        log.witness(GUARD, Onlookers.ORDER, ANNA, 100));
    log.commit(ANNA, act(Crime.TRESPASS, 102));
    assertEquals(
        List.of(new Witnessed(act(Crime.TRESPASS, 102), false)),
        log.witness(GUARD, Onlookers.ORDER, ANNA, 102));
    log.commit(ANNA, maskedAct(Crime.TRESPASS, 104));
    assertEquals(List.of(), log.witness(GUARD, Onlookers.ORDER, ANNA, 104));
  }

  @Test
  @DisplayName("a crime outside every ward is kept apart from one inside")
  void crimesOutsideAWardAreKeptApart() {
    final CrimeLog log = new CrimeLog();
    log.commit(ANNA, act(Crime.PICKING, 100));
    log.commit(ANNA, new Act(Crime.PICKING, Optional.empty(), 100, false));
    log.commit(ANNA, new Act(Crime.FIGHTING, Optional.empty(), 100, false));
    assertTrue(log.drawsNotice(ANNA, Onlookers.ORDER, 100));
    assertEquals(
        List.of(Crime.PICKING, Crime.FIGHTING),
        crimes(log.witness(GUARD, Onlookers.ORDER, ANNA, 100)));
  }

  @Test
  @DisplayName("each group notices, and is shown, only the crimes it minds")
  void onlyTheCrimesAGroupMinds() {
    final CrimeLog log = new CrimeLog();
    log.commit(ANNA, act(Crime.EXTRA_BOX, 100));
    log.commit(BEN, Act.theftFrom(CHEST, 100, false));

    assertEquals(Set.of(ANNA), log.players(Onlookers.ORDER, 100));
    assertEquals(Set.of(BEN), log.players(Onlookers.VILLAGE, 100));
    assertFalse(log.drawsNotice(BEN, Onlookers.ORDER, 100));
    assertTrue(log.drawsNotice(BEN, Onlookers.VILLAGE, 100));
    assertEquals(List.of(), log.witness(GUARD, Onlookers.ORDER, BEN, 100));
    final List<Witnessed> seen = log.witness(GUARD, Onlookers.VILLAGE, BEN, 100);
    assertEquals(List.of(Crime.VILLAGE_THEFT), crimes(seen));
    assertEquals(Optional.of(CHEST), seen.getFirst().act().chest());
  }
}
