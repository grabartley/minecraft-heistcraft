package com.grahambartley.heistcraft.vault.roll;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class InteriorPlansTest {

  private record Piece(String pool, BlockPos corner) {}

  @ParameterizedTest
  @CsvSource({
    "vault_rooms/waystation/end/vault_room_a, true",
    "vault_rooms/waystation/side/vault_room_b, true",
    "vault/mint/vault_room_a, true",
    "vault/bank/vault_room_diamond_b, true",
    "vault/mint/vault_room, true",
    "vault_rooms/waystation/end/store_room, false",
    "vault_rooms/waystation/end/vault_roomy_closet, false",
    "vault/mint/vault_roof, false",
    "vault_room_a/hall, false"
  })
  void knowsAVaultRoomByItsOwnName(final String path, final boolean vaultRoom) {
    assertEquals(vaultRoom, InteriorPlans.isVaultRoom(path));
  }

  @ParameterizedTest
  @CsvSource({
    "vault_rooms/waystation/end/store_room, true",
    "vault/waystation/hall, false",
    "village/vault_rooms/house, false"
  })
  void knowsARoomByItsFolder(final String path, final boolean room) {
    assertEquals(room, InteriorPlans.isRoomPath(path));
  }

  @Test
  void aRoomBelongsToThePoolItSitsIn() {
    final Identifier pool =
        InteriorPlans.poolOf(Identifier.of("heistcraft", "vault_rooms/waystation/end/guard_room"));
    assertEquals(Identifier.of("heistcraft", "vault_rooms/waystation/end"), pool);
    assertEquals("heistcraft:vault_rooms/waystation", InteriorPlans.groupOf(pool));
  }

  @Test
  void socketsSortByPoolThenCorner() {
    final Piece sideHigh = new Piece("b:side", new BlockPos(0, 5, 0));
    final Piece sideLow = new Piece("b:side", new BlockPos(0, 1, 9));
    final Piece sideWest = new Piece("b:side", new BlockPos(-3, 9, 9));
    final Piece end = new Piece("a:end", new BlockPos(9, 9, 9));
    final List<Piece> pieces = new ArrayList<>(List.of(sideHigh, end, sideLow, sideWest));

    pieces.sort(InteriorPlans.socketOrder(Piece::pool, Piece::corner));

    assertEquals(List.of(end, sideWest, sideLow, sideHigh), pieces);
  }
}
