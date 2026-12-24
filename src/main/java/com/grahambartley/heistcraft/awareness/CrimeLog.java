package com.grahambartley.heistcraft.awareness;

import com.grahambartley.shared.awareness.api.Watcher;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.util.math.BlockPos;

public final class CrimeLog {

  public static final long NOTICE_TICKS = 60L;

  private static final CrimeLog SHARED = new CrimeLog();

  private final Map<UUID, List<Act>> acts = new HashMap<>();
  private final Map<Alert, AlertMemory> seenThisAlert = new HashMap<>();

  public static CrimeLog shared() {
    return SHARED;
  }

  public void commit(final UUID player, final Act act) {
    final List<Act> list = acts.computeIfAbsent(player, id -> new ArrayList<>());
    if (act.crime().goesOn()) {
      list.removeIf(past -> past.crime() == act.crime() && past.site().equals(act.site()));
    }
    list.add(act);
  }

  public boolean drawsNotice(final UUID player, final Onlookers who, final long now) {
    return acts.getOrDefault(player, List.of()).stream().anyMatch(act -> minds(who, act, now));
  }

  public Set<UUID> players(final Onlookers who, final long now) {
    final Set<UUID> found = new HashSet<>();
    acts.forEach(
        (player, list) -> {
          if (list.stream().anyMatch(act -> minds(who, act, now))) {
            found.add(player);
          }
        });
    return found;
  }

  public List<Witnessed> witness(
      final Watcher watcher, final Onlookers who, final UUID player, final long now) {
    final List<Act> list = acts.get(player);
    if (list == null) {
      return List.of();
    }
    final AlertMemory memory =
        seenThisAlert.computeIfAbsent(new Alert(watcher, player), alert -> new AlertMemory());
    final List<Witnessed> witnessed = new ArrayList<>();
    for (int i = 0; i < list.size(); i++) {
      final Act act = list.get(i);
      if (!minds(who, act, now) || act.seen() && !act.crime().goesOn()) {
        continue;
      }
      if (act.crime().goesOn()) {
        memory.witness(act).ifPresent(witnessed::add);
      } else {
        list.set(i, act.asSeen());
        witnessed.add(new Witnessed(act, true));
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

  private static boolean minds(final Onlookers who, final Act act, final long now) {
    return act.crime().mindedBy() == who && fresh(act, now);
  }

  private static boolean fresh(final Act act, final long now) {
    return now - act.tick() <= NOTICE_TICKS;
  }

  public record Act(
      Crime crime,
      Optional<Long> site,
      Optional<BlockPos> chest,
      long tick,
      boolean masked,
      boolean seen) {

    public Act(
        final Crime crime, final Optional<Long> site, final long tick, final boolean masked) {
      this(crime, site, Optional.empty(), tick, masked, false);
    }

    static Act theftFrom(final BlockPos chest, final long tick, final boolean masked) {
      return new Act(
          Crime.VILLAGE_THEFT, Optional.empty(), Optional.of(chest), tick, masked, false);
    }

    Act asSeen() {
      return new Act(crime, site, chest, tick, masked, true);
    }
  }

  public record Witnessed(Act act, boolean news) {}

  private record Alert(Watcher watcher, UUID player) {}

  private static final class AlertMemory {

    private final Set<Crime> seen = EnumSet.noneOf(Crime.class);
    private final Set<Crime> seenUnmasked = EnumSet.noneOf(Crime.class);

    private Optional<Witnessed> witness(final Act act) {
      final boolean news = seen.add(act.crime());
      final boolean face = !act.masked() && seenUnmasked.add(act.crime());
      return news || face ? Optional.of(new Witnessed(act, news)) : Optional.empty();
    }
  }
}
