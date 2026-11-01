package com.grahambartley.moredoors.vault.site;

import com.grahambartley.moredoors.vault.heat.HeatBand;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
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
    Set<UUID> topPrizeTaken,
    Map<UUID, Integer> boxesLooted,
    Map<UUID, Long> heldUntil,
    Set<BlockPos> cutBells,
    Set<UUID> cleanRuns) {

  public static final long NO_FAILSAFE = -1L;
  public static final long NEVER_ROBBED = -1L;

  public static final Codec<VaultRun> CODEC =
      RecordCodecBuilder.create(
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
                          .forGetter((VaultRun run) -> list(run.topPrizeTaken())),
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
                              Set.copyOf(clean))));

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
        Set.of());
  }

  public boolean failsafeRunning() {
    return failsafeAtTick != NO_FAILSAFE;
  }

  public VaultRun withHeat(final int updatedHeat, final HeatBand updatedBand) {
    return new VaultRun(
        updatedHeat,
        coolingTenths,
        updatedBand,
        lastInsideTick,
        failsafeAtTick,
        failsafeStage,
        failsafeProgress,
        lastRobbedDay,
        retired,
        garrisoned,
        sharesTaken,
        topPrizeTaken,
        boxesLooted,
        heldUntil,
        cutBells,
        cleanRuns);
  }

  public VaultRun withCooling(final int tenths) {
    return new VaultRun(
        heat,
        tenths,
        band,
        lastInsideTick,
        failsafeAtTick,
        failsafeStage,
        failsafeProgress,
        lastRobbedDay,
        retired,
        garrisoned,
        sharesTaken,
        topPrizeTaken,
        boxesLooted,
        heldUntil,
        cutBells,
        cleanRuns);
  }

  public VaultRun withLastInside(final long tick) {
    return new VaultRun(
        heat,
        coolingTenths,
        band,
        tick,
        failsafeAtTick,
        failsafeStage,
        failsafeProgress,
        lastRobbedDay,
        retired,
        garrisoned,
        sharesTaken,
        topPrizeTaken,
        boxesLooted,
        heldUntil,
        cutBells,
        cleanRuns);
  }

  public VaultRun withFailsafe(final long at, final int stage, final long progress) {
    return new VaultRun(
        heat,
        coolingTenths,
        band,
        lastInsideTick,
        at,
        stage,
        progress,
        lastRobbedDay,
        retired,
        garrisoned,
        sharesTaken,
        topPrizeTaken,
        boxesLooted,
        heldUntil,
        cutBells,
        cleanRuns);
  }

  public VaultRun withFailsafeDelayedBy(final long ticks) {
    return withFailsafe(failsafeAtTick + ticks, failsafeStage, failsafeProgress);
  }

  public VaultRun withLastRobbedDay(final long day) {
    return new VaultRun(
        heat,
        coolingTenths,
        band,
        lastInsideTick,
        failsafeAtTick,
        failsafeStage,
        failsafeProgress,
        day,
        retired,
        garrisoned,
        sharesTaken,
        topPrizeTaken,
        boxesLooted,
        heldUntil,
        cutBells,
        cleanRuns);
  }

  public VaultRun asRetired() {
    return new VaultRun(
        heat,
        coolingTenths,
        band,
        lastInsideTick,
        failsafeAtTick,
        failsafeStage,
        failsafeProgress,
        lastRobbedDay,
        true,
        garrisoned,
        sharesTaken,
        topPrizeTaken,
        boxesLooted,
        heldUntil,
        cutBells,
        cleanRuns);
  }

  public VaultRun withGarrisoned(final boolean updated) {
    return new VaultRun(
        heat,
        coolingTenths,
        band,
        lastInsideTick,
        failsafeAtTick,
        failsafeStage,
        failsafeProgress,
        lastRobbedDay,
        retired,
        updated,
        sharesTaken,
        topPrizeTaken,
        boxesLooted,
        heldUntil,
        cutBells,
        cleanRuns);
  }

  public VaultRun withShare(final UUID player) {
    return new VaultRun(
        heat,
        coolingTenths,
        band,
        lastInsideTick,
        failsafeAtTick,
        failsafeStage,
        failsafeProgress,
        lastRobbedDay,
        retired,
        garrisoned,
        added(sharesTaken, player),
        topPrizeTaken,
        boxesLooted,
        heldUntil,
        cutBells,
        cleanRuns);
  }

  public VaultRun withTopPrize(final UUID player) {
    return new VaultRun(
        heat,
        coolingTenths,
        band,
        lastInsideTick,
        failsafeAtTick,
        failsafeStage,
        failsafeProgress,
        lastRobbedDay,
        retired,
        garrisoned,
        sharesTaken,
        added(topPrizeTaken, player),
        boxesLooted,
        heldUntil,
        cutBells,
        cleanRuns);
  }

  public VaultRun withBoxLooted(final UUID player) {
    return new VaultRun(
        heat,
        coolingTenths,
        band,
        lastInsideTick,
        failsafeAtTick,
        failsafeStage,
        failsafeProgress,
        lastRobbedDay,
        retired,
        garrisoned,
        sharesTaken,
        topPrizeTaken,
        counted(boxesLooted, player),
        heldUntil,
        cutBells,
        cleanRuns);
  }

  public VaultRun withHeldUntil(final UUID player, final long tick) {
    return new VaultRun(
        heat,
        coolingTenths,
        band,
        lastInsideTick,
        failsafeAtTick,
        failsafeStage,
        failsafeProgress,
        lastRobbedDay,
        retired,
        garrisoned,
        sharesTaken,
        topPrizeTaken,
        boxesLooted,
        held(heldUntil, player, tick),
        cutBells,
        cleanRuns);
  }

  public VaultRun withoutHold(final UUID player) {
    return new VaultRun(
        heat,
        coolingTenths,
        band,
        lastInsideTick,
        failsafeAtTick,
        failsafeStage,
        failsafeProgress,
        lastRobbedDay,
        retired,
        garrisoned,
        sharesTaken,
        topPrizeTaken,
        boxesLooted,
        released(heldUntil, player),
        cutBells,
        cleanRuns);
  }

  public VaultRun withCutBell(final BlockPos bell) {
    return new VaultRun(
        heat,
        coolingTenths,
        band,
        lastInsideTick,
        failsafeAtTick,
        failsafeStage,
        failsafeProgress,
        lastRobbedDay,
        retired,
        garrisoned,
        sharesTaken,
        topPrizeTaken,
        boxesLooted,
        heldUntil,
        added(cutBells, bell.toImmutable()),
        cleanRuns);
  }

  public VaultRun withCleanRun(final UUID player) {
    return new VaultRun(
        heat,
        coolingTenths,
        band,
        lastInsideTick,
        failsafeAtTick,
        failsafeStage,
        failsafeProgress,
        lastRobbedDay,
        retired,
        garrisoned,
        sharesTaken,
        topPrizeTaken,
        boxesLooted,
        heldUntil,
        cutBells,
        added(cleanRuns, player));
  }

  public VaultRun rearmed() {
    return new VaultRun(
        heat,
        coolingTenths,
        band,
        lastInsideTick,
        failsafeAtTick,
        failsafeStage,
        failsafeProgress,
        NEVER_ROBBED,
        retired,
        false,
        sharesTaken,
        topPrizeTaken,
        Map.of(),
        heldUntil,
        Set.of(),
        Set.of());
  }

  public int boxesLootedBy(final UUID player) {
    return boxesLooted.getOrDefault(player, 0);
  }

  private static <T> Set<T> added(final Set<T> set, final T value) {
    final Set<T> grown = new HashSet<>(set);
    grown.add(value);
    return Set.copyOf(grown);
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

  private static Map<UUID, Long> released(final Map<UUID, Long> holds, final UUID player) {
    final Map<UUID, Long> shrunk = new HashMap<>(holds);
    shrunk.remove(player);
    return Map.copyOf(shrunk);
  }

  private static <T> List<T> list(final Set<T> set) {
    return List.copyOf(set);
  }
}
