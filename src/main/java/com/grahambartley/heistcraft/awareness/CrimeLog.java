package com.grahambartley.heistcraft.awareness;

import com.grahambartley.shared.awareness.api.Watcher;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class CrimeLog {

  public static final long NOTICE_TICKS = 60L;

  private static final CrimeLog SHARED = new CrimeLog();

  private final Map<UUID, List<Act>> acts = new HashMap<>();
  private final Map<Alert, Set<Crime>> seenThisAlert = new HashMap<>();

  public static CrimeLog shared() {
    return SHARED;
  }

  public void commit(final UUID player, final Crime crime, final long site, final long now) {
    final List<Act> list = acts.computeIfAbsent(player, id -> new ArrayList<>());
    if (crime.goesOn()) {
      list.removeIf(act -> act.crime() == crime && act.site() == site);
    }
    list.add(new Act(crime, site, now));
  }

  public boolean drawsNotice(final UUID player, final long now) {
    return acts.getOrDefault(player, List.of()).stream().anyMatch(act -> fresh(act, now));
  }

  public Set<UUID> players(final long now) {
    final Set<UUID> found = new HashSet<>();
    acts.forEach(
        (player, list) -> {
          if (list.stream().anyMatch(act -> fresh(act, now))) {
            found.add(player);
          }
        });
    return found;
  }

  public List<Act> witness(final Watcher watcher, final UUID player, final long now) {
    final List<Act> list = acts.get(player);
    if (list == null) {
      return List.of();
    }
    final Set<Crime> seen =
        seenThisAlert.computeIfAbsent(
            new Alert(watcher, player), alert -> EnumSet.noneOf(Crime.class));
    final List<Act> witnessed = new ArrayList<>();
    for (int i = 0; i < list.size(); i++) {
      final Act act = list.get(i);
      if (!fresh(act, now) || act.seen() && !act.crime().goesOn()) {
        continue;
      }
      if (act.crime().goesOn()) {
        if (seen.add(act.crime())) {
          witnessed.add(act);
        }
      } else {
        list.set(i, act.asSeen());
        witnessed.add(act);
      }
    }
    return witnessed;
  }

  public void newAlert(final Watcher watcher, final UUID player) {
    seenThisAlert.remove(new Alert(watcher, player));
  }

  public void forget(final Watcher watcher) {
    seenThisAlert.keySet().removeIf(alert -> alert.watcher().equals(watcher));
  }

  public void forgetPlayer(final UUID player) {
    acts.remove(player);
    seenThisAlert.keySet().removeIf(alert -> alert.player().equals(player));
  }

  public void prune(final long now) {
    acts.values().forEach(list -> list.removeIf(act -> !fresh(act, now)));
    acts.values().removeIf(List::isEmpty);
  }

  public void clear() {
    acts.clear();
    seenThisAlert.clear();
  }

  private static boolean fresh(final Act act, final long now) {
    return now - act.tick() <= NOTICE_TICKS;
  }

  public record Act(Crime crime, long site, long tick, boolean seen) {

    public Act(final Crime crime, final long site, final long tick) {
      this(crime, site, tick, false);
    }

    Act asSeen() {
      return new Act(crime, site, tick, true);
    }
  }

  private record Alert(Watcher watcher, UUID player) {}
}
