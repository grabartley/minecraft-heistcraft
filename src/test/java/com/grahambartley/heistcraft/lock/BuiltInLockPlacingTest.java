package com.grahambartley.heistcraft.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.config.BuiltInLockConfig;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.LockConfig;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BuiltInLockPlacingTest {

  private static final UUID FRESH = UUID.fromString("11111111-2222-3333-4444-555555555555");
  private static final UUID KEPT = UUID.fromString("66666666-7777-8888-9999-aaaaaaaaaaaa");

  private static Optional<BuiltInLockPlacing> plan(
      final Optional<UUID> id, final Optional<LockMetal> metal, final HeistCraftConfig config) {
    return BuiltInLockPlacing.plan(
        id, metal, false, BuiltInLockSlot.VAULT_DOOR, config, () -> FRESH);
  }

  @Test
  @DisplayName("an item with no id gets a fresh id, the configured metal, and a key")
  void aNewItemGetsAFreshLockAndAKey() {
    final BuiltInLockPlacing placing =
        plan(Optional.empty(), Optional.empty(), HeistCraftConfig.DEFAULT).orElseThrow();

    assertEquals(new DoorLock(FRESH, LockMetal.IRON, false), placing.lock());
    assertTrue(placing.givesKey());
  }

  @Test
  @DisplayName("an item with an id keeps its id and metal, and gives no key")
  void anItemWithAnIdKeepsItsLock() {
    final BuiltInLockPlacing placing =
        plan(Optional.of(KEPT), Optional.of(LockMetal.DIAMOND), HeistCraftConfig.DEFAULT)
            .orElseThrow();

    assertEquals(new DoorLock(KEPT, LockMetal.DIAMOND, false), placing.lock());
    assertFalse(placing.givesKey());
  }

  @Test
  @DisplayName("an item that kept its tumbler places an alarmed lock")
  void anItemKeepsItsTumbler() {
    final BuiltInLockPlacing placing =
        BuiltInLockPlacing.plan(
                Optional.of(KEPT),
                Optional.of(LockMetal.DIAMOND),
                true,
                BuiltInLockSlot.VAULT_DOOR,
                HeistCraftConfig.DEFAULT,
                () -> FRESH)
            .orElseThrow();

    assertTrue(placing.lock().alarmed());
  }

  @Test
  @DisplayName("an item with an id but no metal takes the configured one")
  void anIdWithNoMetalTakesTheConfiguredOne() {
    assertEquals(
        LockMetal.IRON,
        plan(Optional.of(KEPT), Optional.empty(), HeistCraftConfig.DEFAULT)
            .orElseThrow()
            .lock()
            .metal());
  }

  @ParameterizedTest(name = "starts locked {0}")
  @CsvSource({"true", "false"})
  @DisplayName("the door starts in the configured state")
  void startsAsConfigured(final boolean startsLocked) {
    final HeistCraftConfig config =
        HeistCraftConfig.DEFAULT.withBuiltInLocks(
            BuiltInLockConfig.DEFAULT.withBuiltInStartsLocked(startsLocked));

    assertEquals(
        startsLocked,
        plan(Optional.empty(), Optional.empty(), config).orElseThrow().lock().locked());
  }

  @ParameterizedTest(name = "locks {0}, built-in locks {1}")
  @CsvSource({"false,true", "true,false", "false,false"})
  @DisplayName("with either setting off a new item places with no lock")
  void aNewItemPlacesBareWithTheFeatureOff(final boolean locks, final boolean builtIn) {
    final HeistCraftConfig config =
        HeistCraftConfig.DEFAULT
            .withLocks(LockConfig.DEFAULT.withLocksEnabled(locks))
            .withBuiltInLocks(BuiltInLockConfig.DEFAULT.withBuiltInLocksEnabled(builtIn));

    assertTrue(plan(Optional.empty(), Optional.empty(), config).isEmpty());
  }

  @Test
  @DisplayName("with the feature off an item with an id still keeps its lock")
  void anIdIsNeverLostToASetting() {
    final HeistCraftConfig config =
        HeistCraftConfig.DEFAULT.withBuiltInLocks(
            BuiltInLockConfig.DEFAULT.withBuiltInLocksEnabled(false));

    assertEquals(
        KEPT,
        plan(Optional.of(KEPT), Optional.of(LockMetal.IRON), config).orElseThrow().lock().id());
  }
}
