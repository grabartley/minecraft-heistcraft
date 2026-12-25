package com.grahambartley.heistcraft.vault.site;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.mojang.serialization.JsonOps;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VaultRunTest {

  private static final UUID PLAYER = UUID.fromString("11111111-2222-3333-4444-555555555555");
  private static final UUID FRIEND = UUID.randomUUID();
  private static final Set<UUID> CREW = Set.of(PLAYER, FRIEND);
  private static final UUID GUARD = new UUID(0L, 305L);
  private static final BlockPos BELL = new BlockPos(1, 2, 3);

  @Test
  @DisplayName("a fresh run is quiet with no failsafe")
  void quiet() {
    final VaultRun run = VaultRun.quiet();
    assertEquals(0, run.heat());
    assertEquals(HeatBand.QUIET, run.band());
    assertFalse(run.failsafeRunning());
    assertEquals(VaultRun.NEVER_STARTED, run.clockStartedDay());
  }

  @Test
  @DisplayName("heat and band change together")
  void withHeat() {
    final VaultRun run = VaultRun.quiet().withHeat(70, HeatBand.ALARM);
    assertEquals(70, run.heat());
    assertEquals(HeatBand.ALARM, run.band());
  }

  @Test
  @DisplayName("who raised the heat is remembered until it is gone")
  void heatRaisedBy() {
    final VaultRun raised = VaultRun.quiet().withHeat(70, HeatBand.ALARM).withHeatRaisedBy(PLAYER);
    assertEquals(Optional.of(PLAYER), raised.heatRaisedBy());
    assertEquals(Optional.of(PLAYER), raised.withHeat(10, HeatBand.QUIET).heatRaisedBy());
    assertEquals(Optional.of(FRIEND), raised.withHeatRaisedBy(FRIEND).heatRaisedBy());
    assertEquals(Optional.empty(), raised.withHeat(0, HeatBand.QUIET).heatRaisedBy());
    assertEquals(Optional.empty(), raised.rearmed().heatRaisedBy());
  }

  @Test
  @DisplayName("who raised the heat is saved, and a run saved before that was tracked still loads")
  void savesWhoRaisedTheHeat() {
    final VaultRun raised = VaultRun.quiet().withHeat(70, HeatBand.ALARM).withHeatRaisedBy(PLAYER);
    final JsonObject saved =
        VaultRun.CODEC.encodeStart(JsonOps.INSTANCE, raised).getOrThrow().getAsJsonObject();
    assertEquals(raised, VaultRun.CODEC.parse(JsonOps.INSTANCE, saved).getOrThrow());
    saved.remove("heat_raised_by");
    assertEquals(
        VaultRun.quiet().withHeat(70, HeatBand.ALARM),
        VaultRun.CODEC.parse(JsonOps.INSTANCE, saved).getOrThrow());
  }

  @Test
  @DisplayName("a run with a failsafe time reports it as running")
  void failsafe() {
    final VaultRun run = VaultRun.quiet().withFailsafe(40L, 2, 3L);
    assertTrue(run.failsafeRunning());
    assertEquals(2, run.failsafeStage());
    assertEquals(3L, run.failsafeProgress());
    assertFalse(run.withFailsafe(VaultRun.NO_FAILSAFE, 0, 0L).failsafeRunning());
  }

  @Test
  @DisplayName("taking the top prize owes that player a getaway, until it is paid or lost")
  void getaways() {
    final VaultRun owed = VaultRun.quiet().withGetawayOwed(PLAYER);
    assertTrue(owed.owesGetaway(PLAYER));
    assertFalse(owed.owesGetaway(UUID.randomUUID()));
    assertFalse(owed.withoutGetaway(PLAYER).owesGetaway(PLAYER));
    assertFalse(VaultRun.quiet().owesGetaway(PLAYER));
  }

  @Test
  @DisplayName(
      "a getaway is awaited from the prize until the clock stops, even if the payout is lost")
  void awaitedGetaways() {
    final VaultRun started = VaultRun.quiet().withClocksStarted(CREW, CREW, 0L, 0L);
    assertFalse(started.awaitsGetaway(PLAYER));
    final VaultRun unpaid = started.withGetawayOwed(PLAYER).withoutGetaway(PLAYER);
    assertTrue(unpaid.awaitsGetaway(PLAYER));
    assertFalse(unpaid.awaitsGetaway(FRIEND));
    assertFalse(unpaid.withClockStopped(PLAYER, 50L).awaitsGetaway(PLAYER));
    assertTrue(VaultRun.quiet().withGetawayOwed(PLAYER).awaitsGetaway(PLAYER));
  }

  @Test
  @DisplayName("boxes are counted per player")
  void boxes() {
    final VaultRun run = VaultRun.quiet().withBoxLooted(PLAYER).withBoxLooted(PLAYER);
    assertEquals(2, run.boxesLootedBy(PLAYER));
    assertEquals(0, run.boxesLootedBy(UUID.randomUUID()));
  }

  @Test
  @DisplayName("holds can be placed and released")
  void holds() {
    final VaultRun held = VaultRun.quiet().withHeldUntil(PLAYER, 90L);
    assertEquals(90L, held.heldUntil().get(PLAYER));
    assertTrue(held.withoutHold(PLAYER).heldUntil().isEmpty());
  }

  @Test
  @DisplayName("a run counts the shift changes it took part in until it is re-armed")
  void shiftChanges() {
    final VaultRun changed = VaultRun.quiet().withShiftChanged(40L).withShiftChanged(900L);
    assertEquals(new ShiftTurns(900L, 2), changed.shiftTurns());
    assertEquals(ShiftTurns.NONE, changed.rearmed().shiftTurns());
  }

  @Test
  @DisplayName("shift changes are saved, and a run saved without any still loads")
  void shiftChangesAreSaved() {
    final VaultRun changed = VaultRun.quiet().withShiftChanged(40L);
    final JsonObject saved =
        VaultRun.CODEC.encodeStart(JsonOps.INSTANCE, changed).getOrThrow().getAsJsonObject();
    assertEquals(changed, VaultRun.CODEC.parse(JsonOps.INSTANCE, saved).getOrThrow());
    saved.remove("shift_turns");
    assertEquals(VaultRun.quiet(), VaultRun.CODEC.parse(JsonOps.INSTANCE, saved).getOrThrow());
  }

  @Test
  @DisplayName("re-arming keeps heat and clears everything the last run counted")
  void rearmed() {
    final VaultRun rearmed =
        VaultRun.quiet()
            .withHeat(30, HeatBand.STIRRING)
            .withShare(PLAYER)
            .withWardSecond(Set.of(PLAYER))
            .withTeam(Set.of(PLAYER, FRIEND))
            .withBoxLooted(PLAYER)
            .withCutBell(BELL)
            .withQuietPrize(PLAYER)
            .withGetawayOwed(PLAYER)
            .withClocksStarted(CREW, CREW, 5L, 4L)
            .withGarrisoned(true)
            .rearmed();
    assertTrue(rearmed.sharesTaken().isEmpty());
    assertEquals(0, rearmed.wardSecondsOf(PLAYER));
    assertEquals(Set.of(PLAYER), rearmed.teamOf(PLAYER));
    assertEquals(30, rearmed.heat());
    assertEquals(0, rearmed.boxesLootedBy(PLAYER));
    assertTrue(rearmed.cutBells().isEmpty());
    assertTrue(rearmed.quietPrizes().isEmpty());
    assertFalse(rearmed.owesGetaway(PLAYER));
    assertTrue(rearmed.clocks().isEmpty());
    assertFalse(rearmed.garrisoned());
    assertEquals(VaultRun.NEVER_STARTED, rearmed.clockStartedDay());
  }

  @Test
  @DisplayName("a run survives being saved and read back")
  void roundTrips() {
    final VaultRun run =
        VaultRun.quiet()
            .withHeat(95, HeatBand.FAILSAFE)
            .withFailsafe(100L, 4, 5L)
            .withShare(PLAYER)
            .withGetawayOwed(PLAYER)
            .withBoxLooted(PLAYER)
            .withHeldUntil(PLAYER, 77L)
            .withCutBell(BELL)
            .withQuietPrize(PLAYER)
            .withWardSecond(Set.of(PLAYER))
            .withTeam(Set.of(PLAYER, FRIEND))
            .rearmed()
            .withShare(PLAYER)
            .withBoxLooted(PLAYER)
            .withCutBell(BELL)
            .withQuietPrize(PLAYER)
            .withWardSecond(Set.of(PLAYER))
            .withTeam(Set.of(PLAYER, FRIEND))
            .withClocksStarted(CREW, Set.of(PLAYER), 40L, 3L)
            .withHeldUntil(FRIEND, 50L)
            .withHoldsExpired(Set.of(), 50L)
            .asRetired();
    final JsonElement saved = VaultRun.CODEC.encodeStart(JsonOps.INSTANCE, run).getOrThrow();
    assertEquals(run, VaultRun.CODEC.parse(JsonOps.INSTANCE, saved).getOrThrow());
  }

  @Test
  @DisplayName("delaying a failsafe keeps its stage and progress and moves only its clock")
  void delayingAFailsafe() {
    final VaultRun delayed = VaultRun.quiet().withFailsafe(100L, 3, 7L).withFailsafeDelayedBy(20L);
    assertEquals(120L, delayed.failsafeAtTick());
    assertEquals(3, delayed.failsafeStage());
    assertEquals(7L, delayed.failsafeProgress());
  }

  @Test
  @DisplayName("ward time is counted a second at a time for each player inside")
  void wardSeconds() {
    final UUID other = UUID.randomUUID();
    final VaultRun run =
        VaultRun.quiet().withWardSecond(Set.of(PLAYER, other)).withWardSecond(Set.of(PLAYER));
    assertEquals(2, run.wardSecondsOf(PLAYER));
    assertEquals(1, run.wardSecondsOf(other));
    assertEquals(0, run.wardSecondsOf(UUID.randomUUID()));
  }

  @Test
  @DisplayName("everyone a player worked with is remembered, and nobody they did not")
  void teams() {
    final UUID third = UUID.randomUUID();
    final VaultRun run =
        VaultRun.quiet().withTeam(Set.of(PLAYER, FRIEND)).withTeam(Set.of(PLAYER, third));
    assertEquals(Set.of(PLAYER, FRIEND, third), run.teamOf(PLAYER));
    assertEquals(Set.of(FRIEND, PLAYER), run.teamOf(FRIEND));
    assertEquals(Set.of(third, PLAYER), run.teamOf(third));
  }

  @Test
  @DisplayName("a player alone is a team of one, and a known team changes nothing")
  void teamsThatChangeNothing() {
    final VaultRun quiet = VaultRun.quiet();
    assertEquals(Set.of(PLAYER), quiet.teamOf(PLAYER));
    assertSame(quiet, quiet.withTeam(Set.of(PLAYER)));
    final VaultRun paired = quiet.withTeam(Set.of(PLAYER, FRIEND));
    assertSame(paired, paired.withTeam(Set.of(PLAYER, FRIEND)));
  }

  @ParameterizedTest
  @CsvSource({"4,6,3,false", "4,7,3,true", "4,9,3,true", "4,9,0,false"})
  @DisplayName(
      "a vault re-arms once enough days have passed since the clock started, unless re-arming is off")
  void rearmsAfterItsDays(
      final long started, final long today, final int days, final boolean expected) {
    final VaultRun run =
        VaultRun.quiet().withShare(PLAYER).withClocksStarted(Set.of(), Set.of(), 0L, started);
    assertEquals(expected, run.rearmDue(today, days));
  }

  @Test
  @DisplayName("a vault that armed but still holds old shares arms again at once")
  void sharesLeftByAnOlderVersion() {
    final VaultRun stuck = VaultRun.quiet().withShare(PLAYER);
    assertTrue(stuck.rearmDue(0L, 3));
    assertFalse(stuck.rearmDue(0L, 0));
    assertFalse(stuck.rearmed().rearmDue(100L, 3));
    assertFalse(VaultRun.quiet().rearmDue(100L, 3));
  }

  @ParameterizedTest
  @CsvSource({"99,100,-1,false", "100,100,-1,true", "100,0,-1,false", "100,100,2,false"})
  @DisplayName(
      "a vault nobody has touched forgets its crews once it has stood empty for long enough")
  void forgetsCrews(
      final long now, final long ticksEmpty, final long startedDay, final boolean forgotten) {
    final VaultRun run =
        VaultRun.quiet()
            .withWardSecond(Set.of(PLAYER))
            .withClocksStarted(Set.of(), Set.of(), 0L, startedDay);
    assertEquals(forgotten, run.crewsForgotten(now, ticksEmpty));
    assertFalse(run.withoutCrews().crewsForgotten(now, ticksEmpty));
    assertEquals(0, run.withoutCrews().wardSecondsOf(PLAYER));
  }

  @Test
  @DisplayName("a run saved before crews were tracked still loads")
  void loadsWithoutCrewRecords() {
    final JsonElement saved =
        VaultRun.CODEC.encodeStart(JsonOps.INSTANCE, VaultRun.quiet()).getOrThrow();
    saved.getAsJsonObject().remove("ward_seconds");
    saved.getAsJsonObject().remove("worked_with");
    saved.getAsJsonObject().remove("clocks");
    saved.getAsJsonObject().remove("shown_out");
    saved.getAsJsonObject().remove("bonuses_paid");
    assertEquals(VaultRun.quiet(), VaultRun.CODEC.parse(JsonOps.INSTANCE, saved).getOrThrow());
  }

  @Test
  @DisplayName("a run saved under the old names keeps its day, its quiet prizes and its getaways")
  void loadsTheOldNames() {
    final VaultRun run =
        VaultRun.quiet()
            .withClocksStarted(Set.of(), Set.of(), 0L, 4L)
            .withQuietPrize(PLAYER)
            .withGetawayOwed(PLAYER)
            .withBoxLooted(PLAYER);
    final JsonObject saved =
        VaultRun.CODEC.encodeStart(JsonOps.INSTANCE, run).getOrThrow().getAsJsonObject();
    saved.add("last_robbed_day", saved.remove("clock_started_day"));
    saved.add("clean_runs", saved.remove("quiet_runs"));
    saved.add("owed_crews", new JsonObject());
    saved.remove("clocks");
    saved.remove("shown_out");

    final VaultRun loaded = VaultRun.CODEC.parse(JsonOps.INSTANCE, saved).getOrThrow();

    assertEquals(run, loaded);
    assertTrue(loaded.quietRun(PLAYER));
  }

  @ParameterizedTest
  @CsvSource({"9,false", "10,true"})
  @DisplayName("a vault started on day 3 re-arms on day 10, even when a box is taken on day 6")
  void theDayNeverMoves(final long today, final boolean due) {
    final int days = VaultConfig.DEFAULT.rearmDays();
    final VaultRun run =
        VaultRun.quiet()
            .withClocksStarted(Set.of(PLAYER), CREW, 72_000L, 3L)
            .withClocksStarted(Set.of(FRIEND), CREW, 144_000L, 6L)
            .withBoxLooted(FRIEND)
            .withShare(FRIEND);

    assertEquals(7, days);
    assertEquals(3L, run.clockStartedDay());
    assertEquals(due, run.rearmDue(today, days));
  }

  @Test
  @DisplayName("starting the clock again leaves a running clock and a stopped one as they were")
  void startingTwice() {
    final VaultRun run =
        VaultRun.quiet().withClocksStarted(CREW, CREW, 100L, 0L).withClockStopped(FRIEND, 150L);
    final VaultRun again = run.withClocksStarted(CREW, CREW, 300L, 1L);

    assertEquals(run, again);
  }

  @Test
  @DisplayName("a disconnect pauses only that player's clock, and it goes on when they return")
  void pausing() {
    final VaultRun run =
        VaultRun.quiet()
            .withClocksStarted(CREW, CREW, 100L, 0L)
            .withClockPaused(PLAYER, 130L)
            .withClocksCounted(Set.of(FRIEND), 200L)
            .withClockResumed(PLAYER, 500L)
            .withClocksCounted(CREW, 510L);

    assertEquals(40L, run.clockOf(PLAYER).orElseThrow().ticks());
    assertEquals(410L, run.clockOf(FRIEND).orElseThrow().ticks());
  }

  @Test
  @DisplayName("an alarm marks the clocks that are running, and blown cover the crew's")
  void marks() {
    final VaultRun run =
        VaultRun.quiet()
            .withClocksStarted(CREW, CREW, 0L, 0L)
            .withClockStopped(FRIEND, 10L)
            .withHeat(70, HeatBand.ALARM)
            .withCoverBlown(CREW);

    assertTrue(run.clockOf(PLAYER).orElseThrow().alarmed());
    assertTrue(run.clockOf(PLAYER).orElseThrow().coverBlown());
    assertFalse(run.clockOf(FRIEND).orElseThrow().alarmed());
    assertFalse(run.clockOf(FRIEND).orElseThrow().coverBlown());
  }

  @ParameterizedTest
  @CsvSource({
    "true,NONE,true",
    "false,NONE,false",
    "true,BEFORE,true",
    "true,ACROSS,true",
    "true,WHILE_AWAY,true",
    "true,DURING,false",
    "true,AFTER,true"
  })
  @DisplayName(
      "a quiet run needs a quiet prize, and heat must not reach alarm while the clock runs")
  void quietRuns(final boolean quietPrize, final Alarm alarm, final boolean expected) {
    VaultRun run = VaultRun.quiet();
    run = alarm == Alarm.BEFORE ? rung(run) : run;
    run = alarm == Alarm.ACROSS ? run.withHeat(70, HeatBand.ALARM) : run;
    run = run.withClocksStarted(Set.of(PLAYER), CREW, 0L, 0L);
    run = alarm == Alarm.WHILE_AWAY ? run.withClockPaused(PLAYER, 10L) : run;
    run = alarm == Alarm.WHILE_AWAY ? run.withHeat(70, HeatBand.ALARM) : run;
    run = alarm == Alarm.WHILE_AWAY ? run.withClockResumed(PLAYER, 20L) : run;
    run = run.band() == HeatBand.ALARM ? run.withHeat(95, HeatBand.FAILSAFE) : run;
    run = run.withHeat(0, HeatBand.QUIET);
    run = alarm == Alarm.DURING ? rung(run) : run;
    run = run.withGetawayOwed(PLAYER);
    run = quietPrize ? run.withQuietPrize(PLAYER) : run;
    run = run.withClockStopped(PLAYER, 50L);
    run = alarm == Alarm.AFTER ? rung(run) : run;

    assertEquals(expected, run.quietRun(PLAYER));
    assertTrue(run.tookTopPrize(PLAYER));
    assertFalse(run.quietRun(FRIEND));
    assertFalse(run.tookTopPrize(FRIEND));
  }

  private enum Alarm {
    NONE,
    BEFORE,
    ACROSS,
    WHILE_AWAY,
    DURING,
    AFTER
  }

  private static VaultRun rung(final VaultRun run) {
    return run.withHeat(70, HeatBand.ALARM).withHeat(0, HeatBand.QUIET);
  }

  @Test
  @DisplayName("a hold that runs out shows its player out, unless they are back")
  void holdsRunOut() {
    final VaultRun run =
        VaultRun.quiet()
            .withGetawayOwed(PLAYER)
            .withHeldUntil(PLAYER, 90L)
            .withHeldUntil(FRIEND, 90L);

    assertSame(run, run.withHoldsExpired(Set.of(), 89L));
    final VaultRun ended = run.withHoldsExpired(Set.of(FRIEND), 90L);
    assertTrue(ended.heldUntil().isEmpty());
    assertEquals(Set.of(PLAYER), ended.shownOut());
    assertTrue(ended.owesGetaway(PLAYER));
    assertTrue(ended.withoutShownOut(PLAYER).shownOut().isEmpty());
  }

  @Test
  @DisplayName("a re-arm ends every hold and shows its player out")
  void rearmEndsHolds() {
    final VaultRun rearmed = VaultRun.quiet().withHeldUntil(PLAYER, 90L).rearmed();

    assertTrue(rearmed.heldUntil().isEmpty());
    assertEquals(Set.of(PLAYER), rearmed.shownOut());
  }

  @Test
  @DisplayName("a bonus paid is remembered for that player until the re-arm, and is saved")
  void remembersABonus() {
    final VaultRun paid = VaultRun.quiet().withBonusPaid(PLAYER);
    assertTrue(paid.paidBonus(PLAYER));
    assertFalse(paid.paidBonus(FRIEND));
    assertFalse(paid.rearmed().paidBonus(PLAYER));
    assertEquals(
        paid,
        VaultRun.CODEC
            .parse(
                JsonOps.INSTANCE, VaultRun.CODEC.encodeStart(JsonOps.INSTANCE, paid).getOrThrow())
            .getOrThrow());
  }

  @Test
  @DisplayName("what each player did is kept apart, is saved, and is cleared by a re-arm")
  void keepsDeeds() {
    final VaultRun run =
        VaultRun.quiet()
            .withDeeds(PLAYER, deeds -> deeds.withBox(BELL).withEmeralds(4))
            .withDeeds(FRIEND, HeistDeeds::withDeath);

    assertEquals(HeistDeeds.NONE.withBox(BELL).withEmeralds(4), run.deedsOf(PLAYER));
    assertEquals(HeistDeeds.NONE.withDeath(), run.deedsOf(FRIEND));
    assertEquals(
        run,
        VaultRun.CODEC
            .parse(JsonOps.INSTANCE, VaultRun.CODEC.encodeStart(JsonOps.INSTANCE, run).getOrThrow())
            .getOrThrow());
    assertTrue(run.rearmed().deeds().isEmpty());
    assertSame(run, run.withDeeds(FRIEND, deeds -> deeds));
  }

  @Test
  @DisplayName("shots and uniforms from a look around before the clock starts are forgotten")
  void forgetsScouting() {
    final VaultRun scouted =
        VaultRun.quiet().withDeeds(PLAYER, deeds -> deeds.asLoud().asDisguised().withDown());

    assertEquals(HeistDeeds.NONE.withDown(), scouted.withoutScouting(PLAYER).deedsOf(PLAYER));
    assertEquals(
        HeistDeeds.NONE.withDown(),
        scouted.withHeldUntil(PLAYER, 90L).withHoldsExpired(Set.of(), 90L).deedsOf(PLAYER));

    final VaultRun started = scouted.withClocksStarted(CREW, CREW, 5L, 4L);
    assertEquals(scouted.deedsOf(PLAYER), started.withoutScouting(PLAYER).deedsOf(PLAYER));
  }

  @Test
  @DisplayName("who robbed whom is saved, and is cleared by a re-arm")
  void keepsPickedPockets() {
    final VaultRun run =
        VaultRun.quiet()
            .withPocketPicked(GUARD, PLAYER, true)
            .withPocketPicked(GUARD, FRIEND, false);

    assertTrue(run.pocketOf(GUARD).robbedBy(PLAYER));
    assertTrue(run.pocketOf(GUARD).robbedBy(FRIEND));
    assertTrue(run.pocketOf(GUARD).keyGone());
    assertEquals(PickedPocket.UNTOUCHED, run.pocketOf(PLAYER));
    assertEquals(
        run,
        VaultRun.CODEC
            .parse(JsonOps.INSTANCE, VaultRun.CODEC.encodeStart(JsonOps.INSTANCE, run).getOrThrow())
            .getOrThrow());
    assertEquals(PickedPocket.UNTOUCHED, run.rearmed().pocketOf(GUARD));
  }
}
