package com.grahambartley.heistcraft.vault.site;

import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;
import net.minecraft.util.Uuids;
import net.minecraft.util.math.BlockPos;

public record VaultRun(
    int heat,
    int coolingTenths,
    HeatBand band,
    long lastInsideTick,
    long failsafeAtTick,
    int failsafeStage,
    long failsafeProgress,
    long clockStartedDay,
    boolean retired,
    boolean garrisoned,
    Set<UUID> sharesTaken,
    Set<UUID> getawaysOwed,
    Map<UUID, Integer> boxesLooted,
    Map<UUID, Long> heldUntil,
    Set<BlockPos> cutBells,
    Set<UUID> quietPrizes,
    Map<UUID, Integer> wardSeconds,
    Map<UUID, Set<UUID>> workedWith,
    Map<UUID, HeistClock> clocks,
    Set<UUID> shownOut,
    Set<UUID> bonusesPaid,
    Map<UUID, HeistDeeds> deeds,
    Map<UUID, PickedPocket> pockets,
    Optional<UUID> heatRaisedBy,
    ShiftTurns shiftTurns) {

  public static final long NO_FAILSAFE = -1L;
  public static final long NEVER_STARTED = -1L;
  public static final int EARNING_SECONDS = 60;

  private static final MapCodec<VaultRun> SETTLED_CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      Codec.INT.fieldOf("heat").forGetter(VaultRun::heat),
                      Codec.INT.fieldOf("cooling").forGetter(VaultRun::coolingTenths),
                      Codec.stringResolver(HeatBand::name, HeatBand::valueOf)
                          .fieldOf("band")
                          .forGetter(VaultRun::band),
                      Codec.LONG.fieldOf("last_inside").forGetter(VaultRun::lastInsideTick),
                      Codec.LONG.fieldOf("failsafe_at").forGetter(VaultRun::failsafeAtTick),
                      Codec.INT.fieldOf("failsafe_stage").forGetter(VaultRun::failsafeStage),
                      Codec.LONG.fieldOf("failsafe_progress").forGetter(VaultRun::failsafeProgress),
                      RenamedField.of(Codec.LONG, "clock_started_day", "last_robbed_day")
                          .forGetter(VaultRun::clockStartedDay),
                      Codec.BOOL.fieldOf("retired").forGetter(VaultRun::retired),
                      Codec.BOOL.fieldOf("garrisoned").forGetter(VaultRun::garrisoned),
                      Uuids.CODEC
                          .listOf()
                          .fieldOf("shares")
                          .forGetter((VaultRun run) -> list(run.sharesTaken())),
                      Uuids.CODEC
                          .listOf()
                          .fieldOf("top_prizes")
                          .forGetter((VaultRun run) -> list(run.getawaysOwed())),
                      Codec.unboundedMap(Uuids.CODEC, Codec.INT)
                          .fieldOf("boxes")
                          .forGetter(VaultRun::boxesLooted),
                      Codec.unboundedMap(Uuids.CODEC, Codec.LONG)
                          .fieldOf("held")
                          .forGetter(VaultRun::heldUntil),
                      BlockPos.CODEC
                          .listOf()
                          .fieldOf("cut_bells")
                          .forGetter((VaultRun run) -> list(run.cutBells())),
                      RenamedField.of(Uuids.CODEC.listOf(), "quiet_runs", "clean_runs")
                          .forGetter((VaultRun run) -> list(run.quietPrizes())))
                  .apply(
                      instance,
                      (heat,
                          cooling,
                          band,
                          inside,
                          at,
                          stage,
                          progress,
                          startedDay,
                          retired,
                          garrisoned,
                          shares,
                          top,
                          boxes,
                          held,
                          bells,
                          quiet) ->
                          new VaultRun(
                              heat,
                              cooling,
                              band,
                              inside,
                              at,
                              stage,
                              progress,
                              startedDay,
                              retired,
                              garrisoned,
                              Set.copyOf(shares),
                              Set.copyOf(top),
                              boxes,
                              held,
                              Set.copyOf(bells),
                              Set.copyOf(quiet),
                              Map.of(),
                              Map.of(),
                              Map.of(),
                              Set.of(),
                              Set.of(),
                              Map.of(),
                              Map.of(),
                              Optional.empty(),
                              ShiftTurns.NONE)));

  public static final Codec<VaultRun> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      SETTLED_CODEC.forGetter(run -> run),
                      Codec.unboundedMap(Uuids.CODEC, Codec.INT)
                          .optionalFieldOf("ward_seconds", Map.of())
                          .forGetter(VaultRun::wardSeconds),
                      Codec.unboundedMap(Uuids.CODEC, Uuids.SET_CODEC)
                          .optionalFieldOf("worked_with", Map.of())
                          .forGetter(VaultRun::workedWith),
                      Codec.unboundedMap(Uuids.CODEC, HeistClock.CODEC)
                          .optionalFieldOf("clocks", Map.of())
                          .forGetter(VaultRun::clocks),
                      Uuids.SET_CODEC
                          .optionalFieldOf("shown_out", Set.of())
                          .forGetter(VaultRun::shownOut),
                      Uuids.SET_CODEC
                          .optionalFieldOf("bonuses_paid", Set.of())
                          .forGetter(VaultRun::bonusesPaid),
                      Codec.unboundedMap(Uuids.CODEC, HeistDeeds.CODEC)
                          .optionalFieldOf("deeds", Map.of())
                          .forGetter(VaultRun::deeds),
                      Codec.unboundedMap(Uuids.CODEC, PickedPocket.CODEC)
                          .optionalFieldOf("pockets", Map.of())
                          .forGetter(VaultRun::pockets),
                      Uuids.CODEC
                          .optionalFieldOf("heat_raised_by")
                          .forGetter(VaultRun::heatRaisedBy),
                      ShiftTurns.CODEC
                          .optionalFieldOf("shift_turns", ShiftTurns.NONE)
                          .forGetter(VaultRun::shiftTurns))
                  .apply(instance, VaultRun::withLaterFields));

  public static VaultRun quiet() {
    return new VaultRun(
        0,
        0,
        HeatBand.QUIET,
        0L,
        NO_FAILSAFE,
        0,
        0L,
        NEVER_STARTED,
        false,
        false,
        Set.of(),
        Set.of(),
        Map.of(),
        Map.of(),
        Set.of(),
        Set.of(),
        Map.of(),
        Map.of(),
        Map.of(),
        Set.of(),
        Set.of(),
        Map.of(),
        Map.of(),
        Optional.empty(),
        ShiftTurns.NONE);
  }

  public boolean failsafeRunning() {
    return failsafeAtTick != NO_FAILSAFE;
  }

  public VaultRun withHeat(final int updatedHeat, final HeatBand updatedBand) {
    return edited(
        edit -> {
          edit.heat = updatedHeat;
          edit.band = updatedBand;
          edit.heatRaisedBy = updatedHeat == 0 ? Optional.empty() : heatRaisedBy;
          if (updatedBand.atLeast(HeatBand.ALARM) && !band.atLeast(HeatBand.ALARM)) {
            edit.clocks = each(clocks, HeistClock::withAlarm);
          }
        });
  }

  public VaultRun withHeatRaisedBy(final UUID player) {
    return edited(edit -> edit.heatRaisedBy = Optional.of(player));
  }

  public VaultRun withCooling(final int tenths) {
    return edited(edit -> edit.coolingTenths = tenths);
  }

  public VaultRun withLastInside(final long tick) {
    return edited(edit -> edit.lastInsideTick = tick);
  }

  public VaultRun withFailsafe(final long at, final int stage, final long progress) {
    return edited(
        edit -> {
          edit.failsafeAtTick = at;
          edit.failsafeStage = stage;
          edit.failsafeProgress = progress;
        });
  }

  public VaultRun withFailsafeDelayedBy(final long ticks) {
    return withFailsafe(failsafeAtTick + ticks, failsafeStage, failsafeProgress);
  }

  public VaultRun withClocksStarted(
      final Collection<UUID> crew, final Set<UUID> online, final long now, final long today) {
    final Map<UUID, HeistClock> grown = new HashMap<>(clocks);
    for (final UUID player : crew) {
      grown.computeIfAbsent(player, id -> HeistClock.started(now, online.contains(id)));
    }
    return edited(
        edit -> {
          edit.clocks = Map.copyOf(grown);
          if (clockStartedDay == NEVER_STARTED) {
            edit.clockStartedDay = today;
          }
        });
  }

  public VaultRun withClocksCounted(final Set<UUID> online, final long now) {
    final Map<UUID, HeistClock> counted = new HashMap<>(clocks);
    counted.replaceAll((player, clock) -> clock.countedTo(now, online.contains(player)));
    return counted.equals(clocks) ? this : edited(edit -> edit.clocks = Map.copyOf(counted));
  }

  public VaultRun withClockPaused(final UUID player, final long now) {
    return withClock(player, clock -> clock.pausedAt(now));
  }

  public VaultRun withClockResumed(final UUID player, final long now) {
    return withClock(player, clock -> clock.countedTo(now, true));
  }

  public VaultRun withClockStopped(final UUID player, final long now) {
    return withClock(player, clock -> clock.stoppedAt(now));
  }

  public VaultRun withCoverBlown(final Collection<UUID> crew) {
    VaultRun blown = this;
    for (final UUID player : crew) {
      blown = blown.withClock(player, HeistClock::withCoverBlown);
    }
    return blown;
  }

  private VaultRun withClock(final UUID player, final UnaryOperator<HeistClock> change) {
    final Map<UUID, HeistClock> changed = new HashMap<>(clocks);
    changed.computeIfPresent(player, (id, clock) -> change.apply(clock));
    return changed.equals(clocks) ? this : edited(edit -> edit.clocks = Map.copyOf(changed));
  }

  public Optional<HeistClock> clockOf(final UUID player) {
    return Optional.ofNullable(clocks.get(player));
  }

  public boolean rearmDue(final long today, final int days) {
    if (days == 0) {
      return false;
    }
    return clockStartedDay == NEVER_STARTED
        ? !sharesTaken.isEmpty()
        : today - clockStartedDay >= days;
  }

  public boolean crewsForgotten(final long now, final long ticksEmpty) {
    return ticksEmpty > 0
        && clockStartedDay == NEVER_STARTED
        && !(wardSeconds.isEmpty() && workedWith.isEmpty())
        && now - lastInsideTick >= ticksEmpty;
  }

  public VaultRun withoutCrews() {
    return edited(
        edit -> {
          edit.wardSeconds = Map.of();
          edit.workedWith = Map.of();
        });
  }

  public VaultRun asRetired() {
    return edited(edit -> edit.retired = true);
  }

  public VaultRun withGarrisoned(final boolean updated) {
    return edited(edit -> edit.garrisoned = updated);
  }

  public VaultRun withShiftChanged(final long startedAt) {
    return edited(edit -> edit.shiftTurns = shiftTurns.after(startedAt));
  }

  public VaultRun withShare(final UUID player) {
    return edited(edit -> edit.sharesTaken = added(sharesTaken, player));
  }

  public VaultRun withGetawayOwed(final UUID player) {
    return withClock(player, HeistClock::withPrizeTaken)
        .edited(edit -> edit.getawaysOwed = added(getawaysOwed, player));
  }

  public boolean owesGetaway(final UUID player) {
    return getawaysOwed.contains(player);
  }

  public boolean awaitsGetaway(final UUID player) {
    return owesGetaway(player)
        || clockOf(player).filter(clock -> clock.prizeTaken() && !clock.stopped()).isPresent();
  }

  public VaultRun withoutGetaway(final UUID player) {
    return edited(edit -> edit.getawaysOwed = removed(getawaysOwed, player));
  }

  public VaultRun withBoxLooted(final UUID player) {
    return edited(edit -> edit.boxesLooted = counted(boxesLooted, player));
  }

  public VaultRun withHeldUntil(final UUID player, final long tick) {
    return edited(edit -> edit.heldUntil = with(heldUntil, player, tick));
  }

  public VaultRun withoutHold(final UUID player) {
    return edited(edit -> edit.heldUntil = without(heldUntil, player));
  }

  public VaultRun withHoldsExpired(final Set<UUID> online, final long now) {
    if (heldUntil.values().stream().noneMatch(until -> until <= now)) {
      return this;
    }
    final Map<UUID, Long> kept = new HashMap<>(heldUntil);
    kept.values().removeIf(until -> until <= now);
    final Set<UUID> ended = new HashSet<>(heldUntil.keySet());
    ended.removeAll(kept.keySet());
    ended.removeAll(online);
    return edited(
        edit -> {
          edit.heldUntil = Map.copyOf(kept);
          edit.shownOut = joined(shownOut, ended);
          ended.forEach(player -> edit.deeds = withoutScouting(edit.deeds, player));
        });
  }

  public VaultRun withoutShownOut(final UUID player) {
    return edited(edit -> edit.shownOut = removed(shownOut, player));
  }

  public VaultRun withCutBell(final BlockPos bell) {
    return edited(edit -> edit.cutBells = added(cutBells, bell.toImmutable()));
  }

  public VaultRun withBonusPaid(final UUID owner) {
    return edited(edit -> edit.bonusesPaid = added(bonusesPaid, owner));
  }

  public boolean paidBonus(final UUID owner) {
    return bonusesPaid.contains(owner);
  }

  public HeistDeeds deedsOf(final UUID player) {
    return deeds.getOrDefault(player, HeistDeeds.NONE);
  }

  public VaultRun withDeeds(final UUID player, final UnaryOperator<HeistDeeds> change) {
    final HeistDeeds before = deedsOf(player);
    final HeistDeeds after = change.apply(before);
    return after.equals(before) ? this : edited(edit -> edit.deeds = with(deeds, player, after));
  }

  public VaultRun withoutScouting(final UUID player) {
    return edited(edit -> edit.deeds = withoutScouting(deeds, player));
  }

  private Map<UUID, HeistDeeds> withoutScouting(
      final Map<UUID, HeistDeeds> kept, final UUID player) {
    return clocks.containsKey(player) || !kept.containsKey(player)
        ? kept
        : with(kept, player, kept.get(player).withoutApproach());
  }

  public PickedPocket pocketOf(final UUID guard) {
    return pockets.getOrDefault(guard, PickedPocket.UNTOUCHED);
  }

  public VaultRun withPocketPicked(final UUID guard, final UUID thief, final boolean tookKey) {
    return edited(
        edit -> edit.pockets = with(pockets, guard, pocketOf(guard).withRobber(thief, tookKey)));
  }

  public VaultRun withQuietPrize(final UUID player) {
    return edited(edit -> edit.quietPrizes = added(quietPrizes, player));
  }

  public boolean quietRun(final UUID player) {
    return quietPrizes.contains(player) && clockOf(player).filter(HeistClock::alarmed).isEmpty();
  }

  public boolean tookTopPrize(final UUID player) {
    return owesGetaway(player)
        || quietPrizes.contains(player)
        || clockOf(player).filter(HeistClock::prizeTaken).isPresent();
  }

  public VaultRun withWardSecond(final Collection<UUID> warded) {
    return edited(
        edit -> {
          for (final UUID player : warded) {
            edit.wardSeconds = counted(edit.wardSeconds, player);
          }
        });
  }

  public VaultRun withTeam(final Collection<UUID> team) {
    if (team.size() < 2 || team.stream().allMatch(player -> teamOf(player).containsAll(team))) {
      return this;
    }
    final Map<UUID, Set<UUID>> grown = new HashMap<>(workedWith);
    for (final UUID player : team) {
      final Set<UUID> others = new HashSet<>(teamOf(player));
      others.addAll(team);
      others.remove(player);
      grown.put(player, Set.copyOf(others));
    }
    return edited(edit -> edit.workedWith = Map.copyOf(grown));
  }

  public Set<UUID> teamOf(final UUID player) {
    return added(workedWith.getOrDefault(player, Set.of()), player);
  }

  private VaultRun withLaterFields(
      final Map<UUID, Integer> seconds,
      final Map<UUID, Set<UUID>> teams,
      final Map<UUID, HeistClock> times,
      final Set<UUID> out,
      final Set<UUID> paid,
      final Map<UUID, HeistDeeds> done,
      final Map<UUID, PickedPocket> picked,
      final Optional<UUID> raiser,
      final ShiftTurns turns) {
    return edited(
        edit -> {
          edit.wardSeconds = seconds;
          edit.workedWith = teams;
          edit.clocks = times;
          edit.shownOut = out;
          edit.bonusesPaid = paid;
          edit.deeds = done;
          edit.pockets = picked;
          edit.heatRaisedBy = raiser;
          edit.shiftTurns = turns;
        });
  }

  public int wardSecondsOf(final UUID player) {
    return wardSeconds.getOrDefault(player, 0);
  }

  public int crewSize(final Collection<UUID> team) {
    final long earned =
        team.stream().filter(member -> wardSecondsOf(member) >= EARNING_SECONDS).count();
    return Math.max(1, (int) earned);
  }

  public VaultRun rearmed() {
    return edited(
        edit -> {
          edit.clockStartedDay = NEVER_STARTED;
          edit.garrisoned = false;
          edit.sharesTaken = Set.of();
          edit.getawaysOwed = Set.of();
          edit.heldUntil = Map.of();
          edit.shownOut = joined(shownOut, heldUntil.keySet());
          edit.clocks = Map.of();
          edit.wardSeconds = Map.of();
          edit.workedWith = Map.of();
          edit.boxesLooted = Map.of();
          edit.cutBells = Set.of();
          edit.quietPrizes = Set.of();
          edit.bonusesPaid = Set.of();
          edit.deeds = Map.of();
          edit.pockets = Map.of();
          edit.heatRaisedBy = Optional.empty();
          edit.shiftTurns = ShiftTurns.NONE;
        });
  }

  private VaultRun edited(final Consumer<VaultRunEdit> change) {
    final VaultRunEdit edit = new VaultRunEdit(this);
    change.accept(edit);
    return edit.toRun();
  }

  public int boxesLootedBy(final UUID player) {
    return boxesLooted.getOrDefault(player, 0);
  }

  private static <T> Set<T> added(final Set<T> set, final T value) {
    final Set<T> grown = new HashSet<>(set);
    grown.add(value);
    return Set.copyOf(grown);
  }

  private static <T> Set<T> joined(final Set<T> set, final Set<T> more) {
    final Set<T> grown = new HashSet<>(set);
    grown.addAll(more);
    return Set.copyOf(grown);
  }

  private static <T> Map<UUID, T> each(final Map<UUID, T> kept, final UnaryOperator<T> change) {
    final Map<UUID, T> changed = new HashMap<>(kept);
    changed.replaceAll((player, value) -> change.apply(value));
    return Map.copyOf(changed);
  }

  private static <T> Set<T> removed(final Set<T> set, final T value) {
    final Set<T> shrunk = new HashSet<>(set);
    shrunk.remove(value);
    return Set.copyOf(shrunk);
  }

  private static Map<UUID, Integer> counted(final Map<UUID, Integer> counts, final UUID player) {
    final Map<UUID, Integer> grown = new HashMap<>(counts);
    grown.merge(player, 1, Integer::sum);
    return Map.copyOf(grown);
  }

  private static <T> Map<UUID, T> with(final Map<UUID, T> kept, final UUID player, final T value) {
    final Map<UUID, T> grown = new HashMap<>(kept);
    grown.put(player, value);
    return Map.copyOf(grown);
  }

  private static <T> Map<UUID, T> without(final Map<UUID, T> kept, final UUID player) {
    final Map<UUID, T> shrunk = new HashMap<>(kept);
    shrunk.remove(player);
    return Map.copyOf(shrunk);
  }

  private static <T> List<T> list(final Set<T> set) {
    return List.copyOf(set);
  }
}
