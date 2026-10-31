package com.grahambartley.moredoors.client.config;

import static com.grahambartley.moredoors.config.ConfigFixtures.LOCKS_OFF;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.moredoors.config.AdvancementConfig;
import com.grahambartley.moredoors.config.DoorbellConfig;
import com.grahambartley.moredoors.config.KnockConfig;
import com.grahambartley.moredoors.config.KnockingConfig;
import com.grahambartley.moredoors.config.LockConfig;
import com.grahambartley.moredoors.config.LootConfig;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.MultiBlockConfig;
import com.grahambartley.moredoors.config.SlidingDoorConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SyncedServerConfigTest {

  private static final MoreDoorsConfig KNOCKING_OFF =
      new MoreDoorsConfig(
          MultiBlockConfig.DEFAULT,
          SlidingDoorConfig.DEFAULT,
          LockConfig.DEFAULT,
          new KnockingConfig(
              KnockConfig.DEFAULT.withEnabled(false), DoorbellConfig.DEFAULT.withEnabled(false)),
          AdvancementConfig.DEFAULT,
          LootConfig.DEFAULT);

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
}
