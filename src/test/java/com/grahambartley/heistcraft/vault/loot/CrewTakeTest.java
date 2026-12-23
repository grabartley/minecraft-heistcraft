package com.grahambartley.heistcraft.vault.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.config.CrewShares;
import com.grahambartley.heistcraft.vault.site.VaultRun;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CrewTakeTest {

  private static final UUID ADA = new UUID(0, 1);
  private static final UUID BEN = new UUID(0, 2);
  private static final List<UUID> PAIR = List.of(ADA, BEN);

  private static VaultRun warded(final VaultRun run, final UUID player, final int seconds) {
    return Stream.iterate(run, spent -> spent.withWardSecond(List.of(player)))
        .skip(seconds)
        .findFirst()
        .orElseThrow();
  }

  private static CrewTake take(final VaultRun run, final UUID player, final List<UUID> members) {
    return CrewTake.of(run, player, members, CrewShares.DEFAULT);
  }

  @ParameterizedTest
  @CsvSource({"1,100", "2,75", "3,60", "4,50", "5,45", "6,45"})
  @DisplayName("each member's share shrinks as more of the crew spend a minute in the ward")
  void shareFollowsTheCrewInside(final int size, final int percent) {
    final List<UUID> members = IntStream.range(0, size).mapToObj(id -> new UUID(1, id)).toList();
    VaultRun run = VaultRun.quiet();
    for (final UUID member : members) {
      run = warded(run, member, VaultRun.EARNING_SECONDS);
    }

    assertEquals(new CrewTake(percent, 0), take(run, members.getFirst(), members));
  }

  @Test
  @DisplayName("a crewmate counts from their sixtieth second and not before")
  void theMinuteIsExact() {
    final VaultRun almost = warded(warded(VaultRun.quiet(), ADA, 60), BEN, 59);

    assertEquals(100, take(almost, ADA, PAIR).percent());
    assertEquals(75, take(warded(almost, BEN, 1), ADA, PAIR).percent());
  }

  @Test
  @DisplayName("a crew member with less than a minute has no share yet")
  void aLatecomerWaits() {
    final VaultRun run = warded(warded(VaultRun.quiet(), ADA, 60), BEN, 45);

    assertFalse(take(run, BEN, PAIR).earned());
    assertEquals(15, take(run, BEN, PAIR).secondsLeft());
    assertTrue(take(run, ADA, PAIR).earned());
  }

  @Test
  @DisplayName("leaving the crew part way through a run changes neither the share nor the wait")
  void leavingTheCrewChangesNothing() {
    final VaultRun run = warded(warded(VaultRun.quiet(), ADA, 60), BEN, 60).withTeam(PAIR);

    assertEquals(75, take(run, ADA, List.of(ADA)).percent());
    assertFalse(take(VaultRun.quiet().withTeam(PAIR), ADA, List.of(ADA)).earned());
  }

  @Test
  @DisplayName("a getaway owed from before a re-arm keeps the size of the crew that earned it")
  void aGetawayKeepsItsCrew() {
    final VaultRun robbed =
        warded(warded(VaultRun.quiet(), ADA, 60), BEN, 60).withTeam(PAIR).withGetawayOwed(ADA);

    assertEquals(75, CrewTake.getawayPercent(robbed, ADA, List.of(ADA), CrewShares.DEFAULT));
    assertEquals(
        75, CrewTake.getawayPercent(robbed.rearmed(), ADA, List.of(ADA), CrewShares.DEFAULT));
  }

  @Test
  @DisplayName("a player on their own takes the full share at once")
  void aloneThereIsNoWait() {
    assertEquals(CrewTake.FULL, take(VaultRun.quiet(), ADA, List.of(ADA)));
  }
}
