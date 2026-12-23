package com.grahambartley.heistcraft.vault.site;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.mojang.serialization.JsonOps;
import java.util.Set;
import java.util.UUID;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class VaultRunTest {

  private static final UUID PLAYER = UUID.fromString("11111111-2222-3333-4444-555555555555");
  private static final BlockPos BELL = new BlockPos(1, 2, 3);

  @Test
  @DisplayName("a fresh run is quiet with no failsafe")
  void quiet() {
    final VaultRun run = VaultRun.quiet();
    assertEquals(0, run.heat());
    assertEquals(HeatBand.QUIET, run.band());
    assertFalse(run.failsafeRunning());
    assertEquals(VaultRun.NEVER_ROBBED, run.lastRobbedDay());
  }

  @Test
  @DisplayName("heat and band change together")
  void withHeat() {
    final VaultRun run = VaultRun.quiet().withHeat(70, HeatBand.ALARM);
    assertEquals(70, run.heat());
    assertEquals(HeatBand.ALARM, run.band());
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
  @DisplayName("re-arming keeps heat and clears everything the last run counted, shares included")
  void rearmed() {
    final VaultRun rearmed =
        VaultRun.quiet()
            .withHeat(30, HeatBand.STIRRING)
            .withShare(PLAYER)
            .withWardSecond(Set.of(PLAYER))
            .withBoxLooted(PLAYER)
            .withCutBell(BELL)
            .withCleanRun(PLAYER)
            .withGarrisoned(true)
            .withLastRobbedDay(4L)
            .rearmed();
    assertTrue(rearmed.sharesTaken().isEmpty());
    assertEquals(0, rearmed.wardSecondsOf(PLAYER));
    assertEquals(30, rearmed.heat());
    assertEquals(0, rearmed.boxesLootedBy(PLAYER));
    assertTrue(rearmed.cutBells().isEmpty());
    assertTrue(rearmed.cleanRuns().isEmpty());
    assertFalse(rearmed.garrisoned());
    assertEquals(VaultRun.NEVER_ROBBED, rearmed.lastRobbedDay());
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
            .withCleanRun(PLAYER)
            .withWardSecond(Set.of(PLAYER))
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
  @DisplayName("a run saved before ward time was counted still loads")
  void loadsWithoutWardTime() {
    final JsonElement saved =
        VaultRun.CODEC.encodeStart(JsonOps.INSTANCE, VaultRun.quiet()).getOrThrow();
    saved.getAsJsonObject().remove("ward_seconds");
    assertEquals(VaultRun.quiet(), VaultRun.CODEC.parse(JsonOps.INSTANCE, saved).getOrThrow());
  }
}
