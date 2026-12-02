package com.grahambartley.heistcraft.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DoorLockTest {

  private static final UUID ID = UUID.fromString("11111111-2222-3333-4444-555555555555");

  @ParameterizedTest
  @CsvSource({"GOLD,true", "COPPER,false", "IRON,true", "DIAMOND,false", "NETHERITE,true"})
  @DisplayName("a lock survives a round trip through its codec unchanged")
  void roundTripsThroughItsCodec(final LockMetal metal, final boolean locked) {
    final DoorLock lock = new DoorLock(ID, metal, locked);

    final DoorLock decoded =
        DoorLock.CODEC
            .parse(
                JsonOps.INSTANCE, DoorLock.CODEC.encodeStart(JsonOps.INSTANCE, lock).getOrThrow())
            .getOrThrow();

    assertEquals(lock, decoded);
  }

  @Test
  @DisplayName("toggling a lock flips only whether it is locked")
  void togglingFlipsOnlyTheLatch() {
    final DoorLock unlocked = new DoorLock(ID, LockMetal.IRON, false);
    final DoorLock locked = unlocked.toggled();

    assertTrue(locked.locked());
    assertEquals(ID, locked.id());
    assertEquals(LockMetal.IRON, locked.metal());
    assertEquals(unlocked, locked.toggled());
  }

  @Test
  @DisplayName("a lock needs both an id and a metal to exist at all")
  void refusesToExistWithoutAnIdentity() {
    assertThrows(IllegalArgumentException.class, () -> new DoorLock(null, LockMetal.IRON, false));
    assertThrows(IllegalArgumentException.class, () -> new DoorLock(ID, null, false));
  }

  @Test
  @DisplayName("a lock saved before alarms loads as not alarmed")
  void aSaveFromBeforeAlarmsLoadsWithNone() {
    final JsonObject saved = new JsonObject();
    saved.addProperty("id", ID.toString());
    saved.addProperty("metal", "iron");
    saved.addProperty("locked", true);

    final DoorLock lock = DoorLock.CODEC.parse(JsonOps.INSTANCE, saved).getOrThrow();

    assertEquals(new DoorLock(ID, LockMetal.IRON, true, false), lock);
  }

  @Test
  @DisplayName("an alarm survives being saved and being toggled")
  void anAlarmIsKept() {
    final DoorLock lock = new DoorLock(ID, LockMetal.IRON, true, true);

    assertEquals(
        lock,
        DoorLock.CODEC
            .parse(
                JsonOps.INSTANCE, DoorLock.CODEC.encodeStart(JsonOps.INSTANCE, lock).getOrThrow())
            .getOrThrow());
    assertTrue(lock.toggled().alarmed());
  }
}
