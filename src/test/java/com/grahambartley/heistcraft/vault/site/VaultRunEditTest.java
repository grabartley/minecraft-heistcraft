package com.grahambartley.heistcraft.vault.site;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.vault.heat.HeatBand;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class VaultRunEditTest {

  private static final UUID SHARE = new UUID(0L, 1L);
  private static final UUID PRIZE = new UUID(0L, 2L);
  private static final UUID BOX = new UUID(0L, 3L);
  private static final UUID HELD = new UUID(0L, 4L);
  private static final UUID QUIET = new UUID(0L, 5L);
  private static final UUID WARDED = new UUID(0L, 6L);
  private static final HeistClock CLOCK = new HeistClock(11L, 12L, false, true, false, true);
  private static final HeistDeeds DEEDS = HeistDeeds.NONE.withEmeralds(13).withDown();
  private static final PickedPocket POCKET = new PickedPocket(Set.of(SHARE), true);
  private static final BlockPos BELL = new BlockPos(1, 2, 3);
  private static final ShiftTurns TURNS = new ShiftTurns(14L, 15);

  private static VaultRun distinctRun() {
    return new VaultRun(
        1,
        2,
        HeatBand.ALARM,
        3L,
        4L,
        5,
        6L,
        7L,
        true,
        true,
        Set.of(SHARE),
        Set.of(PRIZE),
        Map.of(BOX, 8),
        Map.of(HELD, 9L),
        Set.of(BELL),
        Set.of(QUIET),
        Map.of(WARDED, 10),
        Map.of(WARDED, Set.of(HELD)),
        Map.of(PRIZE, CLOCK),
        Set.of(HELD),
        Set.of(BOX),
        Map.of(BOX, DEEDS),
        Map.of(QUIET, POCKET),
        Optional.of(HELD),
        TURNS);
  }

  @Test
  @DisplayName("an untouched edit puts every field back where it came from")
  void untouchedEditKeepsEveryField() {
    final VaultRun run = new VaultRunEdit(distinctRun()).toRun();

    assertEquals(1, run.heat());
    assertEquals(2, run.coolingTenths());
    assertEquals(HeatBand.ALARM, run.band());
    assertEquals(3L, run.lastInsideTick());
    assertEquals(4L, run.failsafeAtTick());
    assertEquals(5, run.failsafeStage());
    assertEquals(6L, run.failsafeProgress());
    assertEquals(7L, run.clockStartedDay());
    assertEquals(true, run.retired());
    assertEquals(true, run.garrisoned());
    assertEquals(Set.of(SHARE), run.sharesTaken());
    assertEquals(Set.of(PRIZE), run.getawaysOwed());
    assertEquals(Map.of(BOX, 8), run.boxesLooted());
    assertEquals(Map.of(HELD, 9L), run.heldUntil());
    assertEquals(Set.of(BELL), run.cutBells());
    assertEquals(Set.of(QUIET), run.quietPrizes());
    assertEquals(Map.of(WARDED, 10), run.wardSeconds());
    assertEquals(Map.of(WARDED, Set.of(HELD)), run.workedWith());
    assertEquals(Map.of(PRIZE, CLOCK), run.clocks());
    assertEquals(Set.of(HELD), run.shownOut());
    assertEquals(Set.of(BOX), run.bonusesPaid());
    assertEquals(Map.of(BOX, DEEDS), run.deeds());
    assertEquals(Map.of(QUIET, POCKET), run.pockets());
    assertEquals(Optional.of(HELD), run.heatRaisedBy());
    assertEquals(TURNS, run.shiftTurns());
  }

  @Test
  @DisplayName("an edit changes only the field it was told to")
  void editChangesOnlyItsField() {
    final VaultRunEdit edit = new VaultRunEdit(distinctRun());

    edit.clockStartedDay = 70L;

    final VaultRun run = edit.toRun();
    assertEquals(70L, run.clockStartedDay());
    assertEquals(3L, run.lastInsideTick());
    assertEquals(4L, run.failsafeAtTick());
    assertEquals(6L, run.failsafeProgress());
  }
}
