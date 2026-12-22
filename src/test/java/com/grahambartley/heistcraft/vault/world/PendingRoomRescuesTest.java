package com.grahambartley.heistcraft.vault.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.Optional;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.ChunkPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class PendingRoomRescuesTest {

  private static final ChunkPos CHUNK = new ChunkPos(106_250, -42);
  private static final ChunkPos OTHER = new ChunkPos(-3, 7);
  private static final long SITE = 7_301_444_404_900_220L;

  private final PendingRoomRescues pending = new PendingRoomRescues();

  @Test
  @DisplayName("a chunk that is waiting names the vault whose room it belongs to")
  void expectThenFind() {
    pending.expect(CHUNK, SITE);

    assertEquals(Optional.of(SITE), pending.siteFor(CHUNK));
    assertEquals(Optional.empty(), pending.siteFor(OTHER));
  }

  @Test
  @DisplayName("waiting marks the store for saving so it survives a restart")
  void expectMarksDirty() {
    assertFalse(pending.isDirty());

    pending.expect(CHUNK, SITE);

    assertTrue(pending.isDirty());
  }

  @Test
  @DisplayName("every waiting chunk comes back after saving and loading")
  void roundTrip() {
    pending.expect(CHUNK, SITE);
    pending.expect(OTHER, 12L);

    final PendingRoomRescues loaded =
        PendingRoomRescues.read(pending.writeNbt(new NbtCompound(), null), null);

    assertEquals(Optional.of(SITE), loaded.siteFor(CHUNK));
    assertEquals(Optional.of(12L), loaded.siteFor(OTHER));
  }

  @Test
  @DisplayName("a vault is waiting while any of its chunks is, and no longer once none are")
  void waitingForASite() {
    assertFalse(pending.isWaitingFor(SITE));

    pending.expect(CHUNK, SITE);
    pending.expect(OTHER, 12L);

    assertTrue(pending.isWaitingFor(SITE));
    assertTrue(pending.isWaitingFor(12L));
    assertFalse(pending.isWaitingFor(99L));
  }
}
