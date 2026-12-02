package com.grahambartley.heistcraft.attachment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import java.util.Optional;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PositionKeyedAttachmentsTest {

  private static final BlockPos POS = new BlockPos(12, 70, -34);

  private final PositionKeyedAttachments<String> attachments = new PositionKeyedAttachments<>();

  @Test
  @DisplayName("an attached value is found again at the same position")
  void attachThenGet() {
    attachments.attach(POS, "lock");

    assertEquals(Optional.of("lock"), attachments.get(POS));
    assertTrue(attachments.has(POS));
    assertEquals(1, attachments.size());
  }

  @Test
  @DisplayName("a position with nothing attached reports empty rather than throwing")
  void getMissing() {
    assertEquals(Optional.empty(), attachments.get(POS));
    assertFalse(attachments.has(POS));
    assertTrue(attachments.isEmpty());
  }

  @Test
  @DisplayName("attaching over an existing value hands back what it replaced")
  void attachReturnsReplaced() {
    attachments.attach(POS, "iron lock");

    assertEquals(Optional.of("iron lock"), attachments.attach(POS, "gold lock"));
    assertEquals(Optional.of("gold lock"), attachments.get(POS));
    assertEquals(1, attachments.size());
  }

  @Test
  @DisplayName("detaching hands back the removed value and leaves the position empty")
  void detachReturnsRemoved() {
    attachments.attach(POS, "lock");

    assertEquals(Optional.of("lock"), attachments.detach(POS));
    assertEquals(Optional.empty(), attachments.get(POS));
    assertEquals(Optional.empty(), attachments.detach(POS));
    assertTrue(attachments.isEmpty());
  }

  @ParameterizedTest
  @CsvSource({"0,0,0", "1,2,3", "-1,-2,-3", "30000000,319,-30000000", "-30000000,-64,30000000"})
  @DisplayName("positions across the whole world stay distinct once packed into their key")
  void positionsAcrossTheWorldRoundTrip(final int x, final int y, final int z) {
    final BlockPos pos = new BlockPos(x, y, z);

    attachments.attach(pos, "lock");

    assertEquals(Optional.of("lock"), attachments.get(new BlockPos(x, y, z)));
    assertEquals(Optional.empty(), attachments.get(pos.up()));
  }

  @Test
  @DisplayName("an equal but distinct position instance resolves the same attachment")
  void lookupByEqualInstance() {
    attachments.attach(new BlockPos(1, 2, 3), "lock");

    assertEquals(Optional.of("lock"), attachments.get(new BlockPos(1, 2, 3)));
  }

  @Test
  @DisplayName("a mutable position used to attach cannot later move its own entry")
  void mutablePositionDoesNotCorruptItsKey() {
    final BlockPos.Mutable cursor = new BlockPos.Mutable(1, 2, 3);
    attachments.attach(cursor, "lock");

    cursor.set(99, 99, 99);

    assertEquals(Optional.of("lock"), attachments.get(new BlockPos(1, 2, 3)));
    assertEquals(Optional.empty(), attachments.get(new BlockPos(99, 99, 99)));
  }

  @Test
  @DisplayName("attaching nothing is rejected, so an empty lookup always means no attachment")
  void nullAttachmentRejected() {
    assertThrows(NullPointerException.class, () -> attachments.attach(POS, null));
  }

  @Test
  @DisplayName("a snapshot is an unmodifiable copy taken at the moment it was asked for")
  void snapshotIsAnUnmodifiableCopy() {
    attachments.attach(POS, "lock");
    final Map<BlockPos, String> snapshot = attachments.snapshot();

    attachments.attach(POS.up(), "second lock");

    assertEquals(Map.of(POS, "lock"), snapshot);
    assertThrows(UnsupportedOperationException.class, () -> snapshot.put(POS, "third lock"));
  }

  @Test
  @DisplayName("clearing removes every attachment")
  void clearRemovesEverything() {
    attachments.attach(POS, "lock");
    attachments.attach(POS.up(), "another lock");

    attachments.clear();

    assertTrue(attachments.isEmpty());
    assertEquals(0, attachments.size());
  }
}
