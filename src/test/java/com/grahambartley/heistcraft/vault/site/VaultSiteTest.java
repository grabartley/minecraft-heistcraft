package com.grahambartley.heistcraft.vault.site;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.mojang.serialization.JsonOps;
import java.util.List;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class VaultSiteTest {

  private static final BlockBox BOUNDS = new BlockBox(0, 0, 0, 20, 10, 20);
  private static final BlockBox WARD = new BlockBox(5, 1, 5, 10, 5, 10);
  private static final VaultSite SITE =
      VaultSite.fresh(
          new ChunkPos(1, 2), VaultTypes.BANK, BOUNDS, List.of(WARD), new BlockPos(0, 1, 0));
  private static final VaultRoom HALL = new VaultRoom("bank.hall", new BlockBox(2, 1, 2, 8, 4, 8));

  @Test
  @DisplayName("a site knows what lies inside it and inside its ward")
  void containment() {
    assertTrue(SITE.contains(new BlockPos(20, 10, 20)));
    assertFalse(SITE.contains(new BlockPos(21, 10, 20)));
    assertTrue(SITE.warded(new BlockPos(5, 1, 5)));
    assertFalse(SITE.warded(new BlockPos(4, 1, 5)));
  }

  @Test
  @DisplayName("retiring a site lifts its ward")
  void retiredLiftsTheWard() {
    assertFalse(SITE.withRun(SITE.run().asRetired()).warded(new BlockPos(5, 1, 5)));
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
    final VaultSite read = VaultSite.CODEC.parse(JsonOps.INSTANCE, saved).getOrThrow();
    assertEquals(0, read.runs());
    assertEquals(List.of(), read.rooms());
  }
}
