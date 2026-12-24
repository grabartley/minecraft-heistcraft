package com.grahambartley.heistcraft.vault.result;

import com.grahambartley.heistcraft.crew.Approach;
import com.grahambartley.heistcraft.vault.site.HeistClock;
import com.grahambartley.heistcraft.vault.site.HeistDeeds;
import com.grahambartley.heistcraft.vault.site.VaultRun;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public record HeistResult(
    Approach approach,
    boolean allTheLoot,
    boolean cleanRun,
    List<Identifier> uniques,
    long ticks,
    int emeralds,
    List<HeistBonus> bonuses) {

  public static final Codec<HeistResult> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Approach.CODEC.fieldOf("approach").forGetter(HeistResult::approach),
                      Codec.BOOL.fieldOf("all_the_loot").forGetter(HeistResult::allTheLoot),
                      Codec.BOOL.fieldOf("clean_run").forGetter(HeistResult::cleanRun),
                      Identifier.CODEC.listOf().fieldOf("uniques").forGetter(HeistResult::uniques),
                      Codec.LONG.fieldOf("ticks").forGetter(HeistResult::ticks),
                      Codec.INT.fieldOf("emeralds").forGetter(HeistResult::emeralds),
                      HeistBonus.CODEC.listOf().fieldOf("bonuses").forGetter(HeistResult::bonuses))
                  .apply(instance, HeistResult::new));

  public HeistResult {
    uniques = List.copyOf(uniques);
    bonuses = List.copyOf(bonuses);
  }

  public static HeistResult of(
      final VaultRun run,
      final UUID player,
      final Collection<UUID> team,
      final Collection<BlockPos> lootBoxes,
      final long now) {
    final HeistDeeds deeds = run.deedsOf(player);
    final Optional<HeistClock> clock = run.clockOf(player);
    return new HeistResult(
        approachOf(deeds),
        !lootBoxes.isEmpty() && deeds.boxes().containsAll(lootBoxes),
        team.stream().map(run::deedsOf).allMatch(HeistDeeds::unhurt),
        deeds.uniques().stream().sorted().toList(),
        clock.map(running -> running.stoppedAt(now).ticks()).orElse(0L),
        deeds.emeralds(),
        List.of());
  }

  private static Approach approachOf(final HeistDeeds deeds) {
    if (deeds.loud()) {
      return Approach.LOUD;
    }
    return deeds.disguised() ? Approach.CON : Approach.GHOST;
  }

  public HeistOutcome outcome() {
    return HeistOutcome.of(allTheLoot, cleanRun);
  }

  public int extraRolls() {
    return outcome() == HeistOutcome.PERFECT_JOB ? 1 : 0;
  }

  public HeistResult taking(final int taken) {
    return new HeistResult(approach, allTheLoot, cleanRun, uniques, ticks, taken, bonuses);
  }

  public HeistResult paid(final List<HeistBonus> added) {
    return new HeistResult(approach, allTheLoot, cleanRun, uniques, ticks, emeralds, added);
  }

  public Optional<HeistBonus> bonus(final BonusKind kind) {
    return bonuses.stream().filter(bonus -> bonus.kind() == kind).findFirst();
  }
}
