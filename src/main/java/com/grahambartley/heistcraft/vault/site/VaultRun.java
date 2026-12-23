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
    long lastRobbedDay,
    boolean retired,
    boolean garrisoned,
    Set<UUID> sharesTaken,
    Set<UUID> getawaysOwed,
    Map<UUID, Integer> boxesLooted,
    Map<UUID, Long> heldUntil,
    Set<BlockPos> cutBells,
    Set<UUID> cleanRuns,
    Map<UUID, Integer> wardSeconds,
    Map<UUID, Set<UUID>> workedWith,
    Map<UUID, Integer> owedCrews) {

  public static final long NO_FAILSAFE = -1L;
  public static final long NEVER_ROBBED = -1L;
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
                      Codec.LONG.fieldOf("last_robbed_day").forGetter(VaultRun::lastRobbedDay),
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
                      Uuids.CODEC
                          .listOf()
                          .fieldOf("clean_runs")
                          .forGetter((VaultRun run) -> list(run.cleanRuns())))
                  .apply(
                      instance,
                      (heat,
                          cooling,
                          band,
                          inside,
                          at,
                          stage,
                          progress,
                          robbed,
                          retired,
                          garrisoned,
                          shares,
                          top,
                          boxes,
                          held,
                          bells,
                          clean) ->
                          new VaultRun(
                              heat,
                              cooling,
                              band,
                              inside,
                              at,
                              stage,
                              progress,
                              robbed,
                              retired,
                              garrisoned,
                              Set.copyOf(shares),
                              Set.copyOf(top),
                              boxes,
                              held,
                              Set.copyOf(bells),
                              Set.copyOf(clean),
                              Map.of(),
                              Map.of(),
                              Map.of())));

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
                      Codec.unboundedMap(Uuids.CODEC, Codec.INT)
                          .optionalFieldOf("owed_crews", Map.of())
                          .forGetter(VaultRun::owedCrews))
                  .apply(instance, VaultRun::withCrewRecord));

  public static VaultRun quiet() {
    return new VaultRun(
        0,
        0,
        HeatBand.QUIET,
        0L,
        NO_FAILSAFE,
        0,
        0L,
        NEVER_ROBBED,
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
        Map.of());
  }

  public boolean failsafeRunning() {
    return failsafeAtTick != NO_FAILSAFE;
  }

  public VaultRun withHeat(final int updatedHeat, final HeatBand updatedBand) {
    return edited(
        edit -> {
          edit.heat = updatedHeat;
          edit.band = updatedBand;
        });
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

  public VaultRun withLastRobbedDay(final long day) {
    return edited(edit -> edit.lastRobbedDay = day);
  }

  public boolean rearmDue(final long today, final int days) {
    if (days == 0) {
      return false;
    }
    return lastRobbedDay == NEVER_ROBBED ? !sharesTaken.isEmpty() : today - lastRobbedDay >= days;
  }

  public boolean crewsForgotten(final long now, final long ticksEmpty) {
    return ticksEmpty > 0
        && lastRobbedDay == NEVER_ROBBED
        && !(wardSeconds.isEmpty() && workedWith.isEmpty())
        && now - lastInsideTick >= ticksEmpty;
  }

  public VaultRun withoutCrews() {
    return withCrewRecord(Map.of(), Map.of(), owedCrews);
  }

  public VaultRun asRetired() {
    return edited(edit -> edit.retired = true);
  }

  public VaultRun withGarrisoned(final boolean updated) {
    return edited(edit -> edit.garrisoned = updated);
  }

  public VaultRun withShare(final UUID player) {
    return edited(edit -> edit.sharesTaken = added(sharesTaken, player));
  }

  public VaultRun withGetawayOwed(final UUID player) {
    return edited(
        edit -> {
          edit.getawaysOwed = added(getawaysOwed, player);
          edit.owedCrews = without(owedCrews, player);
        });
  }

  public boolean owesGetaway(final UUID player) {
    return getawaysOwed.contains(player);
  }

  public VaultRun withoutGetaway(final UUID player) {
    return edited(
        edit -> {
          edit.getawaysOwed = removed(getawaysOwed, player);
          edit.owedCrews = without(owedCrews, player);
        });
  }

  public VaultRun withBoxLooted(final UUID player) {
    return edited(edit -> edit.boxesLooted = counted(boxesLooted, player));
  }

  public VaultRun withHeldUntil(final UUID player, final long tick) {
    return edited(edit -> edit.heldUntil = held(heldUntil, player, tick));
  }

  public VaultRun withoutHold(final UUID player) {
    return edited(edit -> edit.heldUntil = without(heldUntil, player));
  }

  public VaultRun withCutBell(final BlockPos bell) {
    return edited(edit -> edit.cutBells = added(cutBells, bell.toImmutable()));
  }

  public VaultRun withCleanRun(final UUID player) {
    return edited(edit -> edit.cleanRuns = added(cleanRuns, player));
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

  private VaultRun withCrewRecord(
      final Map<UUID, Integer> seconds,
      final Map<UUID, Set<UUID>> teams,
      final Map<UUID, Integer> owed) {
    return edited(
        edit -> {
          edit.wardSeconds = seconds;
          edit.workedWith = teams;
          edit.owedCrews = owed;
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

  public Optional<Integer> owedCrewOf(final UUID player) {
    return Optional.ofNullable(owedCrews.get(player));
  }

  private Map<UUID, Integer> settledCrews() {
    final Map<UUID, Integer> settled = new HashMap<>(owedCrews);
    getawaysOwed.forEach(player -> settled.putIfAbsent(player, crewSize(teamOf(player))));
    return Map.copyOf(settled);
  }

  public VaultRun rearmed() {
    return edited(
        edit -> {
          edit.lastRobbedDay = NEVER_ROBBED;
          edit.garrisoned = false;
          edit.sharesTaken = Set.of();
          edit.owedCrews = settledCrews();
          edit.wardSeconds = Map.of();
          edit.workedWith = Map.of();
          edit.boxesLooted = Map.of();
          edit.cutBells = Set.of();
          edit.cleanRuns = Set.of();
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

  private static Map<UUID, Long> held(
      final Map<UUID, Long> holds, final UUID player, final long tick) {
    final Map<UUID, Long> grown = new HashMap<>(holds);
    grown.put(player, tick);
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
