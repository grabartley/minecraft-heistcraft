package com.grahambartley.moredoors.client.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.moredoors.config.KnockingConfig;
import com.grahambartley.moredoors.config.LockConfig;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.MultiBlockConfig;
import com.grahambartley.moredoors.config.SlidingDoorConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SyncedServerConfigTest {

  private static final MoreDoorsConfig LOCKS_OFF =
      new MoreDoorsConfig(
          MultiBlockConfig.DEFAULT,
          SlidingDoorConfig.DEFAULT,
          new LockConfig(false, false),
          KnockingConfig.DEFAULT);

  private static final MoreDoorsConfig KNOCKING_OFF =
      new MoreDoorsConfig(
          MultiBlockConfig.DEFAULT,
          SlidingDoorConfig.DEFAULT,
          LockConfig.DEFAULT,
          new KnockingConfig(false, false));

  private final SyncedServerConfig synced = new SyncedServerConfig();

  @Test
  @DisplayName("a client that has not heard from a server reads the defaults")
  void beforeAnySyncTheDefaultsAreRead() {
    assertEquals(MoreDoorsConfig.DEFAULT, synced.get());
  }

  @Test
  @DisplayName("what the server sent is what the client reads")
  void syncedConfigIsWhatIsRead() {
    synced.receive(LOCKS_OFF);

    assertEquals(LOCKS_OFF, synced.get());
  }

  @Test
  @DisplayName("a runtime change replaces the values already synced, without a reconnect")
  void laterSyncReplacesTheEarlierOne() {
    synced.receive(LOCKS_OFF);

    synced.receive(KNOCKING_OFF);

    assertEquals(KNOCKING_OFF, synced.get());
  }

  @Test
  @DisplayName("leaving a server drops its values, so the next one is not read through them")
  void leavingAServerDropsItsValues() {
    synced.receive(LOCKS_OFF);

    synced.clear();

    assertEquals(MoreDoorsConfig.DEFAULT, synced.get());
  }

  @Test
  @DisplayName("a sync carrying nothing falls back to the defaults rather than staying stale")
  void nullSyncFallsBackToDefaults() {
    synced.receive(LOCKS_OFF);

    synced.receive(null);

    assertEquals(MoreDoorsConfig.DEFAULT, synced.get());
  }
}
