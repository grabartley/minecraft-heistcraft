package com.grahambartley.heistcraft.vault.site;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import java.util.List;
import java.util.Set;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class StaffRoomTest {

  private static final Set<BlockPos> L_SHAPE =
      Set.of(
          new BlockPos(-5, 60, 9),
          new BlockPos(-4, 60, 9),
          new BlockPos(-3, 60, 9),
          new BlockPos(-3, 60, 10),
          new BlockPos(-3, 61, 11));

  @Test
  @DisplayName("a room holds each cell it was made from and nothing else around them")
  void contains() {
    final StaffRoom room = StaffRoom.of(L_SHAPE);
    for (final BlockPos pos : BlockPos.iterate(-7, 58, 7, -1, 63, 13)) {
      assertEquals(L_SHAPE.contains(pos), room.contains(pos), pos.toShortString());
    }
  }

  @Test
  @DisplayName("a room's box is the smallest that holds its cells")
  void box() {
    assertEquals(new BlockBox(-5, 60, 9, -3, 61, 11), StaffRoom.of(L_SHAPE).box());
  }

  @Test
  @DisplayName("a room survives being saved and read back")
  void roundTrips() {
    final StaffRoom room = StaffRoom.of(L_SHAPE);
    final JsonElement saved = StaffRoom.CODEC.encodeStart(JsonOps.INSTANCE, room).getOrThrow();
    assertEquals(room, StaffRoom.CODEC.parse(JsonOps.INSTANCE, saved).getOrThrow());
  }

  @Test
  @DisplayName("nothing outside a room can change its cells")
  void keepsItsCells() {
    final StaffRoom room = StaffRoom.of(L_SHAPE);
    room.cells().clear();
    assertEquals(StaffRoom.of(L_SHAPE), room);
  }

  @Test
  @DisplayName("a room needs some space")
  void needsSpace() {
    assertThrows(IllegalArgumentException.class, () -> StaffRoom.of(List.of()));
  }
}
