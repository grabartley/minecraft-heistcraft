package com.grahambartley.heistcraft.attachment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.mojang.serialization.Codec;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentStateManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;

@ExtendWith(MinecraftBootstrapExtension.class)
class DoorAttachmentsTest {

  private static final DoorAttachmentType<String> LOCKS =
      new DoorAttachmentType<>("locks", Codec.STRING);

  @Test
  @DisplayName("the store comes from the world's own saved data, so each world holds its own")
  void resolvesTheStoreFromTheWorld() {
    final DoorAttachmentStore<String> expected = new DoorAttachmentStore<>(LOCKS);
    final PersistentStateManager manager = mock(PersistentStateManager.class);
    final ServerWorld world = mock(ServerWorld.class);
    when(world.getPersistentStateManager()).thenReturn(manager);
    when(manager.getOrCreate(any(), anyString())).thenReturn(expected);

    assertSame(expected, DoorAttachments.of(world, LOCKS));
  }

  @Test
  @DisplayName("the saved data is filed under the type's namespaced id")
  void filesTheStoreUnderTheTypeId() {
    final PersistentStateManager manager = mock(PersistentStateManager.class);
    final ServerWorld world = mock(ServerWorld.class);
    when(world.getPersistentStateManager()).thenReturn(manager);
    when(manager.getOrCreate(any(), anyString())).thenReturn(new DoorAttachmentStore<>(LOCKS));

    DoorAttachments.of(world, LOCKS);

    final ArgumentCaptor<String> savedDataId = ArgumentCaptor.forClass(String.class);
    verify(manager).getOrCreate(any(), savedDataId.capture());
    assertEquals("heistcraft_locks", savedDataId.getValue());
  }

  @Test
  @DisplayName("two attachment types are filed separately so they never share a save file")
  void differentTypesUseDifferentSavedData() {
    final DoorAttachmentType<String> sliding =
        new DoorAttachmentType<>("sliding_state", Codec.STRING);

    assertEquals("heistcraft_locks", LOCKS.savedDataId());
    assertEquals("heistcraft_sliding_state", sliding.savedDataId());
  }
}
