package com.grahambartley.heistcraft.client.config;

import static com.grahambartley.heistcraft.config.ConfigFixtures.LOCKS_OFF;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.config.DoorbellConfig;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.KnockConfig;
import com.grahambartley.heistcraft.config.KnockingConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SyncedServerConfigTest {

  private static final HeistCraftConfig KNOCKING_OFF =
      HeistCraftConfig.DEFAULT.withKnocking(
          new KnockingConfig(
              KnockConfig.DEFAULT.withEnabled(false), DoorbellConfig.DEFAULT.withEnabled(false)));

  private final SyncedServerConfig synced = new SyncedServerConfig();

  @Test
  @DisplayName("a client that has not heard from a server reads the defaults")
  void beforeAnySyncTheDefaultsAreRead() {
    assertEquals(HeistCraftConfig.DEFAULT, synced.get());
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

    assertEquals(HeistCraftConfig.DEFAULT, synced.get());
  }
}
