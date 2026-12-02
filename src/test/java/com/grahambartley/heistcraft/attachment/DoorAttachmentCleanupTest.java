package com.grahambartley.heistcraft.attachment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.PersistentStateManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class DoorAttachmentCleanupTest {

  private static final BlockPos POS = new BlockPos(12, 70, -34);
  private static final DoorBlock DOOR =
      new DoorBlock(BlockSetType.OAK, AbstractBlock.Settings.create()) {};
  private static final BlockState CLOSED_DOOR = DOOR.getDefaultState();
  private static final BlockState OPEN_DOOR = CLOSED_DOOR.with(DoorBlock.OPEN, true);
  private static final BlockState AIR =
      new Block(AbstractBlock.Settings.create().air()) {}.getDefaultState();
  private static final BlockState STONE =
      new Block(AbstractBlock.Settings.create()) {}.getDefaultState();

  private final DoorAttachmentType<String> locks = new DoorAttachmentType<>("locks", Codec.STRING);
  private final DoorAttachmentType<String> sliding =
      new DoorAttachmentType<>("sliding", Codec.STRING);
  private final Map<String, DoorAttachmentStore<String>> stores = new HashMap<>();
  private final List<String> removals = new ArrayList<>();
  private final DoorAttachmentRegistry registry = new DoorAttachmentRegistry();
  private final DoorAttachmentCleanup cleanup = new DoorAttachmentCleanup(registry);

  private ServerWorld world;
  private PersistentStateManager manager;

  @BeforeEach
  void wireTheWorldToItsStores() {
    manager = mock(PersistentStateManager.class);
    world = mock(ServerWorld.class);
    when(world.getPersistentStateManager()).thenReturn(manager);
    when(manager.getOrCreate(any(), anyString()))
        .thenAnswer(invocation -> stores.get(invocation.<String>getArgument(1)));
  }

  private DoorAttachmentStore<String> register(final DoorAttachmentType<String> type) {
    final DoorAttachmentStore<String> store = new DoorAttachmentStore<>(type);
    stores.put(type.savedDataId(), store);
    registry.register(
        type,
        (removedWorld, pos, removed, attachment, cause) -> removals.add(attachment + ":" + cause));
    return store;
  }

  @Test
  @DisplayName("a registry with no types never reaches for the world's saved data")
  void anEmptyRegistryDoesNothing() {
    cleanup.doorRemoved(world, POS, CLOSED_DOOR, AIR, false);
    cleanup.blocksMoved(world, List.of(POS), Direction.EAST);

    verify(world, never()).getPersistentStateManager();
  }

  @Test
  @DisplayName("a broken door hands its attachment over as BROKEN")
  void aBrokenDoorRemovesItsAttachment() {
    final DoorAttachmentStore<String> store = register(locks);
    store.attach(POS, "iron lock");

    cleanup.doorRemoved(world, POS, CLOSED_DOOR, AIR, false);

    assertTrue(store.snapshot().isEmpty());
    assertEquals(List.of("iron lock:BROKEN"), removals);
  }

  @Test
  @DisplayName("a door replaced by another block hands its attachment over as REPLACED")
  void aReplacedDoorRemovesItsAttachment() {
    final DoorAttachmentStore<String> store = register(locks);
    store.attach(POS, "iron lock");

    cleanup.doorRemoved(world, POS, CLOSED_DOOR, STONE, false);

    assertTrue(store.snapshot().isEmpty());
    assertEquals(List.of("iron lock:REPLACED"), removals);
  }

  @Test
  @DisplayName("a door taken away by a mover hands its attachment over as MOVED")
  void aMovedDoorRemovesItsAttachment() {
    final DoorAttachmentStore<String> store = register(locks);
    store.attach(POS, "iron lock");

    cleanup.doorRemoved(world, POS, CLOSED_DOOR, AIR, true);

    assertTrue(store.snapshot().isEmpty());
    assertEquals(List.of("iron lock:MOVED"), removals);
  }

  @Test
  @DisplayName("a door swinging open is the same door, so nothing attached to it is disturbed")
  void openingADoorKeepsItsAttachment() {
    final DoorAttachmentStore<String> store = register(locks);
    store.attach(POS, "iron lock");

    cleanup.doorRemoved(world, POS, CLOSED_DOOR, OPEN_DOOR, false);

    assertEquals(Optional.of("iron lock"), store.get(POS));
    assertEquals(List.of(), removals);
  }

  @Test
  @DisplayName("a block that was never a door has nothing of ours to clean up")
  void aNonDoorBlockIsIgnored() {
    final DoorAttachmentStore<String> store = register(locks);
    store.attach(POS, "iron lock");

    cleanup.doorRemoved(world, POS, STONE, AIR, false);

    assertEquals(Optional.of("iron lock"), store.get(POS));
    assertEquals(List.of(), removals);
  }

  @Test
  @DisplayName("every registered type is swept, not just the first")
  void allRegisteredTypesAreSwept() {
    final DoorAttachmentStore<String> lockStore = register(locks);
    final DoorAttachmentStore<String> slidingStore = register(sliding);
    lockStore.attach(POS, "iron lock");
    slidingStore.attach(POS, "closed");

    cleanup.doorRemoved(world, POS, CLOSED_DOOR, AIR, false);

    assertTrue(lockStore.snapshot().isEmpty());
    assertTrue(slidingStore.snapshot().isEmpty());
    assertEquals(List.of("iron lock:BROKEN", "closed:BROKEN"), removals);
  }

  @Test
  @DisplayName("a moved block carries every type's attachment along without reporting a removal")
  void movingCarriesEveryTypeAlong() {
    final DoorAttachmentStore<String> lockStore = register(locks);
    final DoorAttachmentStore<String> slidingStore = register(sliding);
    lockStore.attach(POS, "iron lock");
    slidingStore.attach(POS, "closed");

    cleanup.blocksMoved(world, List.of(POS), Direction.UP);

    assertEquals(Optional.of("iron lock"), lockStore.get(POS.up()));
    assertEquals(Optional.of("closed"), slidingStore.get(POS.up()));
    assertEquals(List.of(), removals);
  }

  @Test
  @DisplayName("a piston that moves nothing leaves every attachment where it was")
  void movingNoPositionsChangesNothing() {
    final DoorAttachmentStore<String> store = register(locks);
    store.attach(POS, "iron lock");

    cleanup.blocksMoved(world, List.of(), Direction.EAST);

    assertEquals(Optional.of("iron lock"), store.get(POS));
  }

  @Test
  @DisplayName("cleanup without a registry would silently do nothing, so it is rejected")
  void registryIsRequired() {
    assertThrows(NullPointerException.class, () -> new DoorAttachmentCleanup(null));
  }
}
