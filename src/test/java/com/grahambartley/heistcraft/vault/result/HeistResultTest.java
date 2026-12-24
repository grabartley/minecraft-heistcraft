package com.grahambartley.heistcraft.vault.result;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.crew.Approach;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.site.HeistDeeds;
import com.grahambartley.heistcraft.vault.site.VaultRun;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class HeistResultTest {

  private static final UUID ADA = new UUID(0, 1);
  private static final UUID BEN = new UUID(0, 2);
  private static final Set<UUID> CREW = Set.of(ADA, BEN);
  private static final BlockPos BOX = new BlockPos(1, 2, 3);
  private static final BlockPos PRIZE = new BlockPos(4, 5, 6);
  private static final List<BlockPos> LOOT = List.of(BOX, PRIZE);
  private static final long STARTED = 100L;
  private static final VaultRun RUNNING =
      VaultRun.quiet().withClocksStarted(CREW, CREW, STARTED, 0L);

  private static HeistResult of(final VaultRun run) {
    return HeistResult.of(run, ADA, CREW, LOOT, STARTED);
  }

  private static VaultRun later(final VaultRun run) {
    return run.withoutScouting(ADA);
  }

  private static VaultRun robbed(final VaultRun run) {
    return later(run.withDeeds(ADA, deeds -> deeds.withBox(BOX)))
        .withDeeds(ADA, deeds -> deeds.withBox(PRIZE));
  }

  private static VaultRun rung(final VaultRun run) {
    return run.withHeat(70, HeatBand.ALARM).withHeat(0, HeatBand.QUIET);
  }

  private static Stream<Arguments> results() {
    return Stream.of(
        Arguments.of(RUNNING.withDeeds(BEN, HeistDeeds::withDown), HeistOutcome.GOT_AWAY),
        Arguments.of(
            robbed(RUNNING).withDeeds(BEN, HeistDeeds::withDeath), HeistOutcome.CLEANED_OUT),
        Arguments.of(
            robbed(RUNNING).withDeeds(ADA, HeistDeeds::withDown), HeistOutcome.CLEANED_OUT),
        Arguments.of(
            RUNNING.withDeeds(ADA, deeds -> deeds.withBox(PRIZE)), HeistOutcome.NOT_A_SCRATCH),
        Arguments.of(robbed(RUNNING), HeistOutcome.PERFECT_JOB));
  }

  @ParameterizedTest
  @MethodSource("results")
  @DisplayName("loot from every visit and any crew member hurt decide the result")
  void outcomes(final VaultRun run, final HeistOutcome expected) {
    assertEquals(expected, of(run).outcome());
    assertEquals(expected == HeistOutcome.PERFECT_JOB ? 1 : 0, of(run).extraRolls());
  }

  @Test
  @DisplayName("the alarm and loud shots never lower the result")
  void noiseNeverLowersTheResult() {
    final VaultRun noisy = rung(robbed(RUNNING)).withDeeds(ADA, HeistDeeds::asLoud);

    assertEquals(HeistOutcome.PERFECT_JOB, of(noisy).outcome());
  }

  @Test
  @DisplayName("a structure with no known boxes has no loot to clear out")
  void noBoxes() {
    assertFalse(HeistResult.of(RUNNING, ADA, CREW, List.of(), STARTED).allTheLoot());
  }

  private static Stream<Arguments> approaches() {
    final UnaryOperator<HeistDeeds> uniform = HeistDeeds::asDisguised;
    return Stream.of(
        Arguments.of(RUNNING, Approach.GHOST),
        Arguments.of(RUNNING.withDeeds(BEN, HeistDeeds::asLoud), Approach.GHOST),
        Arguments.of(later(RUNNING.withDeeds(ADA, uniform)), Approach.CON),
        Arguments.of(later(RUNNING.withDeeds(ADA, HeistDeeds::asLoud)), Approach.LOUD),
        Arguments.of(
            later(RUNNING.withDeeds(ADA, uniform)).withDeeds(ADA, HeistDeeds::asLoud),
            Approach.LOUD),
        Arguments.of(rung(RUNNING), Approach.GHOST),
        Arguments.of(rung(RUNNING.withDeeds(ADA, uniform)), Approach.CON),
        Arguments.of(
            VaultRun.quiet().withDeeds(ADA, HeistDeeds::asLoud).withoutScouting(ADA),
            Approach.GHOST));
  }

  @ParameterizedTest
  @MethodSource("approaches")
  @DisplayName(
      "a loud player is Loud, else a uniform is Con, and an alarm they were not there for is neither")
  void approach(final VaultRun run, final Approach expected) {
    assertEquals(expected, of(run).approach());
  }

  @Test
  @DisplayName("two crew members who leave at different times each get their own result")
  void eachTheirOwn() {
    final VaultRun run =
        robbed(RUNNING)
            .withDeeds(ADA, deeds -> deeds.withEmeralds(30))
            .withDeeds(BEN, deeds -> deeds.withEmeralds(8).asDisguised());
    final HeistResult first = HeistResult.of(run, ADA, CREW, LOOT, STARTED + 40);
    final HeistResult second =
        HeistResult.of(run.withDeeds(ADA, HeistDeeds::withDeath), BEN, CREW, LOOT, STARTED + 90);

    assertEquals(new HeistResult(Approach.GHOST, true, true, List.of(), 40L, 30, List.of()), first);
    assertEquals(new HeistResult(Approach.CON, false, false, List.of(), 90L, 8, List.of()), second);
  }

  @Test
  @DisplayName("uniques are listed in a steady order, and a missing clock reads as no time")
  void uniquesAndTime() {
    final Identifier crown = Identifier.of("heistcraft", "vault_crown");
    final Identifier key = Identifier.of("heistcraft", "skeleton_key");
    final HeistResult result =
        of(VaultRun.quiet().withDeeds(ADA, deeds -> deeds.withUniques(Set.of(crown, key))));

    assertEquals(List.of(key, crown), result.uniques());
    assertEquals(0L, result.ticks());
  }

  @Test
  @DisplayName("paying a result fills in the take and its bonuses and changes nothing else")
  void paid() {
    final HeistBonus plan = HeistBonus.on(100, BonusKind.PLAN, 15);
    final HeistResult paid = of(robbed(RUNNING)).taking(100).paid(List.of(plan));

    assertEquals(100, paid.emeralds());
    assertEquals(Optional.of(plan), paid.bonus(BonusKind.PLAN));
    assertTrue(of(RUNNING).bonus(BonusKind.PLAN).isEmpty());
    assertEquals(HeistOutcome.PERFECT_JOB, paid.outcome());
  }
}
