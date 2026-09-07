package com.grahambartley.moredoors.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.grahambartley.moredoors.MoreDoorsClient;
import com.grahambartley.moredoors.config.KnockingConfig;
import com.grahambartley.moredoors.config.LockConfig;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.MultiBlockConfig;
import com.grahambartley.moredoors.config.SlidingDoorConfig;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ModNetworkingClientTest {

  private static final MoreDoorsConfig LOCKS_OFF =
      new MoreDoorsConfig(
          MultiBlockConfig.DEFAULT,
          SlidingDoorConfig.DEFAULT,
          new LockConfig(false, false),
          KnockingConfig.DEFAULT);

  private static ClientPlayNetworking.PlayPayloadHandler<SyncServerConfigPayload> receiver;

  @BeforeAll
  @SuppressWarnings("unchecked")
  static void wireClientNetworking() {
    ModNetworking.registerPayloads();
    ModNetworkingClient.register();
    receiver =
        (ClientPlayNetworking.PlayPayloadHandler<SyncServerConfigPayload>)
            ClientPlayNetworking.unregisterGlobalReceiver(SyncServerConfigPayload.ID.id());
  }

  @BeforeEach
  void resetMirror() {
    MoreDoorsClient.serverConfig().clear();
  }

  @Test
  @DisplayName("the sync channel is wired to a receiver, not left unhandled")
  void syncChannelIsWired() {
    assertNotNull(receiver);
  }

  @Test
  @DisplayName("a config sent by the server lands in the client's mirror")
  void syncedConfigLandsInTheMirror() {
    receiver.receive(new SyncServerConfigPayload(LOCKS_OFF), null);

    assertEquals(LOCKS_OFF, MoreDoorsClient.serverConfig().get());
  }

  @Test
  @DisplayName("a later sync replaces the values already mirrored, without a reconnect")
  void laterSyncReplacesTheMirroredValues() {
    receiver.receive(new SyncServerConfigPayload(LOCKS_OFF), null);

    receiver.receive(new SyncServerConfigPayload(MoreDoorsConfig.DEFAULT), null);

    assertEquals(MoreDoorsConfig.DEFAULT, MoreDoorsClient.serverConfig().get());
  }

  @Test
  @DisplayName("leaving a server drops its values, so a rejoin is not read through them")
  void leavingAServerDropsItsValues() {
    receiver.receive(new SyncServerConfigPayload(LOCKS_OFF), null);

    ClientPlayConnectionEvents.DISCONNECT.invoker().onPlayDisconnect(null, null);

    assertEquals(MoreDoorsConfig.DEFAULT, MoreDoorsClient.serverConfig().get());
  }
}
