package com.grahambartley.heistcraft.attachment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class DoorAttachmentBindingTest {

  private static final DoorAttachmentType<String> LOCKS =
      new DoorAttachmentType<>("locks", Codec.STRING);
  private static final BlockPos POS = new BlockPos(12, 70, -34);

  private final ServerWorld world = mock(ServerWorld.class);
  private final DoorAttachmentStore<String> store = new DoorAttachmentStore<>(LOCKS);
  private final List<String> removals = new ArrayList<>();
  private final List<String> moves = new ArrayList<>();
  private final DoorAttachmentBinding<String> binding =
      new DoorAttachmentBinding<>(
          LOCKS,
          new DoorAttachmentListener<String>() {
            @Override
            public void onRemoved(
                final ServerWorld removedWorld,
                final BlockPos pos,
                final BlockState removed,
                final String attachment,
                final DoorRemovalCause cause) {
              assertSame(world, removedWorld);
              removals.add(attachment + "@" + pos.toShortString() + ":" + cause);
            }

            @Override
            public void onVacated(final ServerWorld movedWorld, final BlockPos from) {
              assertSame(world, movedWorld);
              moves.add("vacated " + from.toShortString());
            }

            @Override
            public void onLanded(
                final ServerWorld movedWorld, final BlockPos to, final String attachment) {
              assertSame(world, movedWorld);
              moves.add("landed " + attachment + " " + to.toShortString());
            }
          });

  @Test
  @DisplayName("removing an attachment detaches it and tells the listener why it went")
  void removeAtDetachesAndNotifies() {
    store.attach(POS, "iron lock");

    binding.removeAt(store, world, POS, null, DoorRemovalCause.BROKEN);

    assertEquals(Optional.empty(), store.get(POS));
    assertEquals(List.of("iron lock@12, 70, -34:BROKEN"), removals);
  }

  @Test
  @DisplayName("an attachment carried to a new position tells the listener where it went")
  void moveAllNotifiesWhereEachAttachmentLanded() {
    store.attach(POS, "iron lock");

    binding.moveAll(store, world, List.of(POS), Direction.EAST);

    assertEquals(List.of("vacated 12, 70, -34", "landed iron lock 13, 70, -34"), moves);
    assertEquals(List.of(), removals);
  }

  @Test
  @DisplayName("a chain of attachments is vacated in full before any of them lands")
  void moveAllVacatesTheWholeChainBeforeAnythingLands() {
    store.attach(POS, "first lock");
    store.attach(POS.east(), "second lock");

    binding.moveAll(store, world, List.of(POS, POS.east()), Direction.EAST);

    assertEquals(
        List.of(
            "vacated 12, 70, -34",
            "landed first lock 13, 70, -34",
            "landed second lock 14, 70, -34"),
        moves);
  }

  @Test
  @DisplayName("a position with nothing to carry tells the listener nothing")
  void moveAllSaysNothingAboutAnEmptyPosition() {
    binding.moveAll(store, world, List.of(POS), Direction.EAST);

    assertEquals(List.of(), moves);
  }

  @Test
  @DisplayName("a position with nothing attached leaves the listener alone")
  void removeAtIgnoresAnEmptyPosition() {
    binding.removeAt(store, world, POS, null, DoorRemovalCause.BROKEN);

    assertEquals(List.of(), removals);
  }

  @Test
  @DisplayName("removing one position leaves every other attachment where it was")
  void removeAtOnlyTouchesItsOwnPosition() {
    store.attach(POS, "iron lock");
    store.attach(POS.up(), "gold lock");

    binding.removeAt(store, world, POS, null, DoorRemovalCause.REPLACED);

    assertEquals(Optional.of("gold lock"), store.get(POS.up()));
    assertEquals(1, store.size());
  }

  @Test
  @DisplayName("a moved attachment lands one block along and leaves nothing behind")
  void moveAllShiftsAttachments() {
    store.attach(POS, "iron lock");

    binding.moveAll(store, world, List.of(POS), Direction.EAST);

    assertEquals(Optional.empty(), store.get(POS));
    assertEquals(Optional.of("iron lock"), store.get(POS.east()));
    assertEquals(List.of(), removals);
  }

  @Test
  @DisplayName("a column moving into its own positions keeps every attachment distinct")
  void moveAllHandlesAColumnWithoutClobbering() {
    store.attach(POS, "first");
    store.attach(POS.east(), "second");
    store.attach(POS.east().east(), "third");

    binding.moveAll(store, world, List.of(POS, POS.east(), POS.east().east()), Direction.EAST);

    assertEquals(
        Map.of(
            POS.east(), "first",
            POS.east().east(), "second",
            POS.east().east().east(), "third"),
        store.snapshot());
  }

  @Test
  @DisplayName("moving positions in the order a piston reports them gives the same result")
  void moveAllIsIndependentOfPositionOrder() {
    store.attach(POS, "first");
    store.attach(POS.east(), "second");

    binding.moveAll(store, world, List.of(POS.east(), POS), Direction.EAST);

    assertEquals(Map.of(POS.east(), "first", POS.east().east(), "second"), store.snapshot());
  }

  @Test
  @DisplayName("moving positions that carry nothing does not invent attachments")
  void moveAllIgnoresEmptyPositions() {
    binding.moveAll(store, world, List.of(POS, POS.east()), Direction.EAST);

    assertTrue(store.snapshot().isEmpty());
  }

  @Test
  @DisplayName("moving leaves attachments outside the moved set untouched")
  void moveAllLeavesUnmovedPositionsAlone() {
    store.attach(POS, "moving");
    store.attach(POS.north().north(), "staying");

    binding.moveAll(store, world, List.of(POS), Direction.EAST);

    assertEquals(Optional.of("staying"), store.get(POS.north().north()));
  }

  @Test
  @DisplayName("a binding without a listener would silently swallow removals, so it is rejected")
  void listenerIsRequired() {
    assertThrows(NullPointerException.class, () -> new DoorAttachmentBinding<>(LOCKS, null));
    assertThrows(
        NullPointerException.class,
        () -> new DoorAttachmentBinding<>(null, DoorAttachmentListener.discarding()));
  }

  @Test
  @DisplayName("the discarding listener drops the attachment without complaint")
  void discardingListenerIsANoOp() {
    final DoorAttachmentBinding<String> discarding =
        new DoorAttachmentBinding<>(LOCKS, DoorAttachmentListener.discarding());
    store.attach(POS, "iron lock");

    discarding.removeAt(store, world, POS, null, DoorRemovalCause.MOVED);

    assertTrue(store.snapshot().isEmpty());
  }
}
