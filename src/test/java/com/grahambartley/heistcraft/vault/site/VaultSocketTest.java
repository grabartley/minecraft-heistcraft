package com.grahambartley.heistcraft.vault.site;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.minecraft.nbt.NbtOps;
import net.minecraft.structure.StructureLiquidSettings;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VaultSocketTest {

  private static final Identifier POOL = Identifier.of("heistcraft", "vault_rooms/waystation/end");

  private static VaultSocket socket(final String variant, final List<BlockPos> cleared) {
    return new VaultSocket(
        POOL,
        Identifier.of("heistcraft", "vault_rooms/waystation/end/" + variant),
        new BlockPos(10, 60, 10),
        BlockRotation.COUNTERCLOCKWISE_90,
        new BlockBox(10, 60, 10, 26, 67, 23),
        new BlockPos(1, 0, 1),
        StructureLiquidSettings.APPLY_WATERLOGGING,
        cleared);
  }

  @Test
  @DisplayName("a socket survives a save")
  void codec() {
    final VaultSocket socket = socket("store_room", List.of(new BlockPos(1, 2, 3)));

    assertEquals(
        socket,
        VaultSocket.CODEC
            .parse(
                NbtOps.INSTANCE,
                VaultSocket.CODEC.encodeStart(NbtOps.INSTANCE, socket).getOrThrow())
            .getOrThrow());
  }

  @Test
  @DisplayName("a new roll changes the room and its cleared spots and keeps its place")
  void rolled() {
    final VaultSocket rolled =
        socket("store_room", List.of())
            .rolled(socket("vault_room_a", List.of()).template(), List.of(BlockPos.ORIGIN));

    assertEquals(socket("vault_room_a", List.of(BlockPos.ORIGIN)), rolled);
  }

  @ParameterizedTest
  @CsvSource({
    "10,60,10,26,67,23,true",
    "12,61,12,20,65,20,true",
    "9,61,12,20,65,20,false",
    "12,61,12,20,68,20,false",
    "30,61,12,34,65,20,false"
  })
  @DisplayName("a socket encloses a box only when all of it is inside")
  void encloses(
      final int minX,
      final int minY,
      final int minZ,
      final int maxX,
      final int maxY,
      final int maxZ,
      final boolean expected) {
    assertEquals(
        expected,
        socket("store_room", List.of()).encloses(new BlockBox(minX, minY, minZ, maxX, maxY, maxZ)));
  }

  @Test
  @DisplayName("a socket knows when it holds the vault room")
  void holdsVaultRoom() {
    assertTrue(socket("vault_room_b", List.of()).holdsVaultRoom());
    assertFalse(socket("guard_room", List.of()).holdsVaultRoom());
  }
}
