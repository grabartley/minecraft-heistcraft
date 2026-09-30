package com.grahambartley.moredoors.network;

import static com.grahambartley.moredoors.config.ConfigFixtures.LOCKS_OFF;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.grahambartley.moredoors.MoreDoorsClient;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.lock.DoorLock;
import com.grahambartley.moredoors.lock.DoorLockEntry;
import com.grahambartley.moredoors.lock.LockMetal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ModNetworkingClientTest {

  private static final UUID LOCK_ID = UUID.fromString("11111111-2222-3333-4444-555555555555");
  private static final BlockPos DOOR = new BlockPos(5, 64, 5);

  private static ClientPlayNetworking.PlayPayloadHandler<SyncServerConfigPayload> receiver;
  private static ClientPlayNetworking.PlayPayloadHandler<DoorLockSyncPayload> lockReceiver;
  private static ClientPlayNetworking.PlayPayloadHandler<RangedSoundPayload> soundReceiver;

  @BeforeAll
  @SuppressWarnings("unchecked")
  static void wireClientNetworking() {
    ModNetworking.registerPayloads();
    ModNetworkingClient.register();
    receiver =
        (ClientPlayNetworking.PlayPayloadHandler<SyncServerConfigPayload>)
            ClientPlayNetworking.unregisterGlobalReceiver(SyncServerConfigPayload.ID.id());
    lockReceiver =
        (ClientPlayNetworking.PlayPayloadHandler<DoorLockSyncPayload>)
            ClientPlayNetworking.unregisterGlobalReceiver(DoorLockSyncPayload.ID.id());
    soundReceiver =
        (ClientPlayNetworking.PlayPayloadHandler<RangedSoundPayload>)
            ClientPlayNetworking.unregisterGlobalReceiver(RangedSoundPayload.ID.id());
  }

  @AfterAll
  static void restoreReceiver() {
    ClientPlayNetworking.registerGlobalReceiver(SyncServerConfigPayload.ID, receiver);
    ClientPlayNetworking.registerGlobalReceiver(DoorLockSyncPayload.ID, lockReceiver);
    ClientPlayNetworking.registerGlobalReceiver(RangedSoundPayload.ID, soundReceiver);
  }

  @BeforeEach
  void resetMirror() {
    MoreDoorsClient.serverConfig().clear();
    MoreDoorsClient.doorLocks().clear();
  }

  @Test
  @DisplayName("the sync channel is wired to a receiver, not left unhandled")
  void syncChannelIsWired() {
    assertNotNull(receiver);
  }

  @Test
  @DisplayName("the ranged sound channel is wired to a receiver, so knocks and chimes play")
  void rangedSoundChannelIsWired() {
    assertNotNull(soundReceiver);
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

  @Test
  @DisplayName("the lock sync channel is wired to a receiver, not left unhandled")
  void lockChannelIsWired() {
    assertNotNull(lockReceiver);
  }

  @Test
  @DisplayName("a lock sent by the server lands in the client's lock cache")
  void syncedLockLandsInTheCache() {
    lockReceiver.receive(
        DoorLockSyncPayload.snapshot(
            List.of(
                DoorLockEntry.fitted(
                    DOOR, new DoorLock(LOCK_ID, LockMetal.IRON, true), List.of(DOOR)))),
        null);

    assertEquals(true, MoreDoorsClient.doorLocks().at(DOOR).orElseThrow().locked());
  }

  @Test
  @DisplayName("leaving a server drops the locks it drew, so a rejoin is not read through them")
  void leavingAServerDropsItsLocks() {
    lockReceiver.receive(
        DoorLockSyncPayload.snapshot(
            List.of(
                DoorLockEntry.fitted(
                    DOOR, new DoorLock(LOCK_ID, LockMetal.IRON, true), List.of(DOOR)))),
        null);

    ClientPlayConnectionEvents.DISCONNECT.invoker().onPlayDisconnect(null, null);

    assertEquals(Optional.empty(), MoreDoorsClient.doorLocks().at(DOOR));
  }
}
