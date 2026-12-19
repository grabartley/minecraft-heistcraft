package com.grahambartley.heistcraft.gametest.audit;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.vault.roll.InteriorPlan;
import com.grahambartley.heistcraft.vault.roll.InteriorSocket;
import com.grahambartley.heistcraft.vault.roll.RoomPick;
import com.grahambartley.heistcraft.vault.roll.RoomSpots;
import com.grahambartley.heistcraft.vault.roll.RoomVariant;
import java.util.List;
import java.util.Map;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RolledLayoutsTest {

  private static final RoomVariant VAULT = new RoomVariant("p/vault_room_a", RoomSpots.NONE);
  private static final RoomVariant STORE = new RoomVariant("p/store_room", RoomSpots.NONE);
  private static final RoomVariant GUARD = new RoomVariant("p/guard_room", RoomSpots.NONE);
  private static final InteriorPlan PLAN =
      new InteriorPlan(
          List.of(
              new InteriorSocket("end", "hall", List.of(VAULT, STORE, GUARD)),
              new InteriorSocket("side", "hall", List.of(VAULT, STORE, GUARD))),
          4);

  private static Template room(final String path, final List<Template.Block> blocks) {
    return new Template(path, 3, 3, 3, blocks, List.of());
  }

  private static Template.Block block(
      final int x, final String name, final Map<String, String> properties) {
    return new Template.Block(x, 1, 1, name, properties, null);
  }

  @Test
  @DisplayName("room templates live in the rooms folder and name their socket's pool")
  void names() {
    final Template end = room("vault_rooms/waystation/end/store_room", List.of());

    assertTrue(RolledLayouts.isRoom(end));
    assertFalse(RolledLayouts.isRoom(room("vault/waystation/vault_hall_a", List.of())));
    assertEquals("heistcraft:vault_rooms/waystation/end", RolledLayouts.poolOf(end));
    assertEquals(
        "heistcraft:vault_rooms/waystation",
        RolledLayouts.groupOf("heistcraft:vault_rooms/waystation/end"));
  }

  @Test
  @DisplayName("a vault room variant is shown with the other socket holding a plain room")
  void vaultRoomInOneSocket() {
    assertArrayEquals(new int[] {0, 1}, RolledLayouts.filledAround(PLAN, 0, 0));
    assertArrayEquals(new int[] {1, 0}, RolledLayouts.filledAround(PLAN, 1, 0));
  }

  @Test
  @DisplayName("a plain room variant is shown with the vault room in the other socket")
  void plainRoomBesideTheVault() {
    assertArrayEquals(new int[] {2, 0}, RolledLayouts.filledAround(PLAN, 0, 2));
    assertArrayEquals(new int[] {0, 1}, RolledLayouts.filledAround(PLAN, 1, 1));
  }

  @Test
  @DisplayName("a plain room that leaves its group no vault room cannot be shown")
  void noPlaceForTheVault() {
    final InteriorPlan alone =
        new InteriorPlan(List.of(new InteriorSocket("end", "hall", List.of(VAULT, STORE))), 4);

    assertArrayEquals(new int[0], RolledLayouts.filledAround(alone, 0, 1));
    assertArrayEquals(new int[] {0}, RolledLayouts.filledAround(alone, 0, 0));
  }

  @Test
  @DisplayName("spots are read from the template's blocks")
  void spots() {
    final RoomSpots spots =
        RolledLayouts.spots(
            room(
                "vault_rooms/a/end/x",
                List.of(
                    block(0, RoomSpots.DEPOSIT_BOX, Map.of("kind", "ordinary")),
                    block(1, RoomSpots.MARKER, Map.of("kind", "turnkey_post")),
                    block(2, "minecraft:stone", Map.of()))));

    assertEquals(List.of(new BlockPos(0, 1, 1)), spots.boxes());
    assertEquals(List.of(new BlockPos(1, 1, 1)), spots.posts());
  }

  @Test
  @DisplayName("cleared spots become air and every other block stays")
  void cleared() {
    final Template room =
        room(
            "vault_rooms/a/end/x",
            List.of(
                block(0, RoomSpots.DEPOSIT_BOX, Map.of("kind", "ordinary")),
                block(1, "minecraft:stone", Map.of())));

    assertSame(room, RolledLayouts.cleared(room, List.of()));
    final Template cleared = RolledLayouts.cleared(room, List.of(new BlockPos(0, 1, 1)));
    assertEquals(
        List.of(block(0, "minecraft:air", Map.of()), block(1, "minecraft:stone", Map.of())),
        cleared.blocks());
    assertEquals(room.path(), cleared.path());
  }

  @Test
  @DisplayName("a kept room drops none of its spots")
  void kept() {
    assertEquals(
        List.of(new RoomPick(2, List.of()), new RoomPick(0, List.of())),
        RolledLayouts.kept(new int[] {2, 0}));
  }

  @Test
  @DisplayName("the most cleared room drops every box and post, and every route but one per patrol")
  void mostCleared() {
    final RoomSpots spots =
        new RoomSpots(
            List.of(new BlockPos(1, 0, 0)),
            1,
            List.of(new BlockPos(2, 0, 0)),
            Map.of(
                0, Map.of(0, List.of(new BlockPos(3, 0, 0)), 1, List.of(new BlockPos(4, 0, 0)))));
    final InteriorPlan plan =
        new InteriorPlan(
            List.of(
                new InteriorSocket(
                    "end", "hall", List.of(VAULT, new RoomVariant("p/store_room", spots)))),
            4);

    assertEquals(
        List.of(
            new RoomPick(
                1, List.of(new BlockPos(1, 0, 0), new BlockPos(2, 0, 0), new BlockPos(4, 0, 0)))),
        RolledLayouts.mostCleared(plan, new int[] {1}));
  }
}
