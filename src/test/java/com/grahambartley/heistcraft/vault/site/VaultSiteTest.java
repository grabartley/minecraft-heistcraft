package com.grahambartley.heistcraft.vault.site;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.mojang.serialization.JsonOps;
import java.util.List;
import net.minecraft.structure.StructureLiquidSettings;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VaultSiteTest {

  private static final BlockBox BOUNDS = new BlockBox(0, 0, 0, 20, 10, 20);
  private static final BlockBox WARD = new BlockBox(5, 1, 5, 10, 5, 10);
  private static final VaultSite SITE =
      VaultSite.fresh(
          new ChunkPos(1, 2), VaultTypes.BANK, BOUNDS, List.of(WARD), new BlockPos(0, 1, 0));
  private static final VaultSocket SOCKET =
      new VaultSocket(
          Identifier.of("heistcraft", "vault_rooms/waystation/end"),
          Identifier.of("heistcraft", "vault_rooms/waystation/end/store_room"),
          new BlockPos(3, 1, 3),
          BlockRotation.CLOCKWISE_90,
          new BlockBox(3, 1, 3, 9, 6, 9),
          BlockPos.ORIGIN,
          StructureLiquidSettings.IGNORE_WATERLOGGING,
          List.of(new BlockPos(4, 2, 4)));
  private static final BlockPos STAFF_ONLY = new BlockPos(7, 2, 7);
  private static final StaffRoom KITCHEN =
      StaffRoom.of(List.of(STAFF_ONLY, STAFF_ONLY.east(), STAFF_ONLY.up()));
  private static final VaultRoom HALL = new VaultRoom("bank.hall", new BlockBox(2, 1, 2, 8, 4, 8));

  @Test
  @DisplayName("a site knows what lies inside it and inside its ward")
  void containment() {
    assertTrue(SITE.contains(new BlockPos(20, 10, 20)));
    assertFalse(SITE.contains(new BlockPos(21, 10, 20)));
    assertTrue(SITE.warded(new BlockPos(5, 1, 5)));
    assertFalse(SITE.warded(new BlockPos(4, 1, 5)));
  }

  @ParameterizedTest
  @CsvSource({"10, 5, 10, 10, 5, 10", "-9, 5, 10, 0, 5, 10", "10, 90, 99, 10, 10, 20"})
  @DisplayName("the nearest place inside is the spot itself, or the edge of the site facing it")
  void nearestInside(
      final int x, final int y, final int z, final int toX, final int toY, final int toZ) {
    assertEquals(new BlockPos(toX, toY, toZ), SITE.nearestInside(new BlockPos(x, y, z)));
  }

  @Test
  @DisplayName("a player is nearby inside the site or within 32 blocks of it")
  void nearby() {
    assertTrue(SITE.nearby(new BlockPos(10, 5, 10)));
    assertTrue(SITE.nearby(new BlockPos(52, 10, 20)));
    assertTrue(SITE.nearby(new BlockPos(-32, -32, -32)));
    assertFalse(SITE.nearby(new BlockPos(53, 10, 20)));
    assertFalse(SITE.nearby(new BlockPos(10, 43, 10)));
  }

  @Test
  @DisplayName("retiring a site lifts its ward")
  void retiredLiftsTheWard() {
    assertFalse(SITE.withRun(SITE.run().asRetired()).warded(new BlockPos(5, 1, 5)));
  }

  @Test
  @DisplayName("only the space inside a staff room is for staff, even within the ward")
  void staffOnly() {
    final VaultSite site = SITE.withStaffRooms(List.of(KITCHEN));
    assertTrue(site.staffOnly(STAFF_ONLY));
    assertFalse(site.staffOnly(STAFF_ONLY.west()));
    assertTrue(site.warded(STAFF_ONLY.west()));
  }

  @Test
  @DisplayName("a retired site has no staff only space")
  void retiredHasNoStaffRooms() {
    final VaultSite site = SITE.withStaffRooms(List.of(KITCHEN));
    assertFalse(site.withRun(site.run().asRetired()).staffOnly(STAFF_ONLY));
  }

  @Test
  @DisplayName("every change to a site keeps its staff rooms")
  void changesKeepStaffRooms() {
    final VaultSite site = SITE.withStaffRooms(List.of(KITCHEN));
    final List<VaultSite> changed =
        List.of(
            site.withRun(site.run()),
            site.withShift(site.shift()),
            site.withEntrance(BlockPos.ORIGIN),
            site.withRooms(List.of(HALL)),
            site.withSockets(List.of(SOCKET)),
            site.withoutFixturesIn(SOCKET.box()),
            site.withFixture(VaultFixture.BELL, BlockPos.ORIGIN),
            site.rearmed());
    changed.forEach(each -> assertEquals(List.of(KITCHEN), each.staffRooms()));
  }

  @Test
  @DisplayName("fixtures can be read a chunk at a time")
  void fixturesInAChunk() {
    final BlockPos near = new BlockPos(3, 3, 3);
    final BlockPos far = new BlockPos(17, 3, 3);
    final VaultSite found =
        SITE.withFixture(VaultFixture.LAMP, near).withFixture(VaultFixture.LAMP, far);
    assertEquals(List.of(near), found.fixturesIn(VaultFixture.LAMP, new ChunkPos(0, 0)));
    assertEquals(List.of(far), found.fixturesIn(VaultFixture.LAMP, new ChunkPos(1, 0)));
    assertEquals(List.of(), found.fixturesIn(VaultFixture.LAMP, new ChunkPos(2, 0)));
  }

  @Test
  @DisplayName("a fixture is recorded once however often it is found")
  void fixturesAreUnique() {
    final BlockPos bell = new BlockPos(3, 3, 3);
    final VaultSite found =
        SITE.withFixture(VaultFixture.BELL, bell).withFixture(VaultFixture.BELL, bell);
    assertEquals(List.of(bell), found.fixtures(VaultFixture.BELL));
    assertEquals(List.of(), found.fixtures(VaultFixture.LAMP));
  }

  @Test
  @DisplayName("a site survives being saved and read back")
  void roundTrips() {
    final VaultSite site =
        SITE.withRooms(List.of(HALL))
            .withSockets(List.of(SOCKET))
            .withStaffRooms(List.of(KITCHEN))
            .rearmed()
            .withFixture(VaultFixture.WAY_OUT, new BlockPos(1, 1, 1))
            .withEntrance(new BlockPos(2, 2, 2));
    final JsonElement saved = VaultSite.CODEC.encodeStart(JsonOps.INSTANCE, site).getOrThrow();
    final VaultSite read = VaultSite.CODEC.parse(JsonOps.INSTANCE, saved).getOrThrow();
    assertEquals(site.key(), read.key());
    assertEquals(site.entrance(), read.entrance());
    assertEquals(site.fixtures(), read.fixtures());
    assertEquals(site.run(), read.run());
    assertEquals(site.runs(), read.runs());
    assertEquals(site.rooms(), read.rooms());
    assertEquals(site.sockets(), read.sockets());
    assertEquals(site.staffRooms(), read.staffRooms());
  }

  @Test
  @DisplayName("a fresh site has no rooms and has never re-armed")
  void freshSite() {
    assertEquals(0, SITE.runs());
    assertEquals(List.of(), SITE.rooms());
  }

  @Test
  @DisplayName("re-arming counts the run and keeps the rooms")
  void rearmingCountsRuns() {
    final VaultSite site = SITE.withRooms(List.of(HALL)).rearmed().rearmed();
    assertEquals(2, site.runs());
    assertEquals(List.of(HALL), site.rooms());
    assertEquals(List.of(HALL), site.withEntrance(new BlockPos(1, 1, 1)).rooms());
  }

  @Test
  @DisplayName("a site saved before rooms and runs existed reads back with none")
  void oldSaveReadsBack() {
    final JsonElement saved = VaultSite.CODEC.encodeStart(JsonOps.INSTANCE, SITE).getOrThrow();
    saved.getAsJsonObject().remove("runs");
    saved.getAsJsonObject().remove("rooms");
    saved.getAsJsonObject().remove("sockets");
    saved.getAsJsonObject().remove("staff_rooms");
    final VaultSite read = VaultSite.CODEC.parse(JsonOps.INSTANCE, saved).getOrThrow();
    assertEquals(0, read.runs());
    assertEquals(List.of(), read.rooms());
    assertEquals(List.of(), read.sockets());
    assertEquals(List.of(), read.staffRooms());
  }

  @Test
  @DisplayName("a new interior swaps the wards, rooms, sockets and staff rooms and keeps the run")
  void withInterior() {
    final BlockBox ward = new BlockBox(4, 2, 4, 8, 5, 8);
    final VaultSite site =
        SITE.rearmed()
            .withInterior(List.of(ward), List.of(HALL), List.of(SOCKET), List.of(KITCHEN));
    assertEquals(List.of(ward), site.wards());
    assertEquals(List.of(HALL), site.rooms());
    assertEquals(List.of(SOCKET), site.sockets());
    assertEquals(List.of(KITCHEN), site.staffRooms());
    assertEquals(1, site.runs());
  }

  @Test
  @DisplayName("fixtures inside a rebuilt room are forgotten and the rest are kept")
  void withoutFixturesIn() {
    final BlockPos inside = new BlockPos(4, 2, 4);
    final BlockPos outside = new BlockPos(15, 2, 15);
    final VaultSite site =
        SITE.withFixture(VaultFixture.LAMP, inside)
            .withFixture(VaultFixture.LAMP, outside)
            .withFixture(VaultFixture.BELL, inside)
            .withoutFixturesIn(SOCKET.box());
    assertEquals(List.of(outside), site.fixtures(VaultFixture.LAMP));
    assertEquals(List.of(), site.fixtures(VaultFixture.BELL));
  }
}
