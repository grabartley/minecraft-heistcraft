package com.grahambartley.heistcraft.gametest.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.vault.site.VaultFixture;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class ReachRuleTest {

  private static Sketch twoRooms() {
    return new Sketch()
        .layer(0, "#########", "#########", "#########", "#########", "#########")
        .layer(1, "#########", "#...#...#", "#...#...#", "#...#...#", "#########")
        .layer(2, "#########", "#...#...#", "#...#...#", "#...#...#", "#########")
        .layer(3, "#########", "#...#...#", "#...#...#", "#...#...#", "#########")
        .layer(4, "#########", "#########", "#########", "#########", "#########")
        .way(1, 1, 1);
  }

  @Test
  @DisplayName("a fixture in the room the walk reaches passes")
  void reachedPasses() {
    final AuditSite site = twoRooms().fixture(VaultFixture.ROUTE, 2, 1, 2).site();
    ReachRule.check(site);
    assertFalse(Sketch.rules(site).contains(AuditRule.REACH));
  }

  @ParameterizedTest
  @EnumSource(
      value = VaultFixture.class,
      names = {"DEPOSIT_BOX", "LOCKER", "RESCUE_BOX"})
  @DisplayName("a box behind a wall is named with its position")
  void walledOffFails(final VaultFixture box) {
    final AuditSite site = twoRooms().fixture(box, 6, 1, 2).site();
    ReachRule.check(site);
    assertEquals(AuditRule.REACH, site.faults().getFirst().rule());
    assertEquals(6, site.faults().getFirst().x());
  }

  @Test
  @DisplayName("an open floor with no way in is a room fault")
  void aSealedRoomFails() {
    final AuditSite site = twoRooms().site();
    ReachRule.check(site);
    assertTrue(Sketch.rules(site).contains(AuditRule.ROOM));
  }

  @Test
  @DisplayName("machinery that nobody walks to is not judged")
  void machineryIsSkipped() {
    final AuditSite site = twoRooms().fixture(VaultFixture.FLUID_SOURCE, 6, 1, 2).site();
    ReachRule.check(site);
    assertFalse(Sketch.rules(site).contains(AuditRule.REACH));
  }

  @Test
  @DisplayName("a door that can only be jumped to fails the steps check")
  void anEntranceNeedsSteps() {
    final Sketch sketch =
        new Sketch()
            .layer(0, "#########", "#########", "#########")
            .layer(1, "#########", "....#####", "#########")
            .layer(2, "#########", ".........", "#########")
            .layer(3, "#########", ".........", "#########")
            .fixture(VaultFixture.ENTRANCE, 6, 2, 1)
            .way(0, 1, 1);
    final AuditSite site = sketch.site();
    ReachRule.check(site);
    assertEquals(List.of(AuditRule.ENTRANCE_STEPS), Sketch.rules(site));
  }

  private static AuditSite builtFrom(final Sketch sketch, final int firstBuiltX) {
    final List<Template.Block> blocks = new ArrayList<>();
    sketch
        .grid()
        .forEachCell(
            (x, y, z, cell) -> {
              if (x >= firstBuiltX && y >= 1 && z == 1) {
                blocks.add(new Template.Block(x, y, z, cell.block(), Map.of(), null));
              }
            });
    final Template template = new Template("placed", 16, 16, 16, blocks, List.of());
    return new AuditSite(
            "placed",
            sketch.grid(),
            List.of(new PlacedPiece(template, 0, 0, 0, 0)),
            List.of(new AuditFixture(VaultFixture.ENTRANCE, 13, 2, 1)),
            List.of(),
            List.of(List.of(new int[] {0, 1, 1})),
            OptionalInt.of(0),
            false,
            Sketch.BOOK)
        .placedInWorld();
  }

  private static Sketch shore(final String floor) {
    return new Sketch()
        .layer(0, "################", "################", "################")
        .layer(1, "################", floor, "################")
        .layer(2, "################", "................", "################")
        .layer(3, "################", "................", "################");
  }

  @Test
  @DisplayName(
      "in the world, a jump across natural ground well clear of the door is not held against it")
  void aJumpInTheTerrainIsNotTheDoors() {
    final AuditSite site = builtFrom(shore("..##############"), 10);
    ReachRule.check(site);
    assertFalse(Sketch.rules(site).contains(AuditRule.ENTRANCE_STEPS));
  }

  @Test
  @DisplayName("in the world, a jump onto the structure itself still fails the steps check")
  void aJumpOntoTheStructureStillFails() {
    final AuditSite site = builtFrom(shore("..........######"), 10);
    ReachRule.check(site);
    assertTrue(Sketch.rules(site).contains(AuditRule.ENTRANCE_STEPS));
  }

  @Test
  @DisplayName("in the world, a jump on natural ground right at the door still fails")
  void aJumpAtTheDoorStillFails() {
    final AuditSite site = builtFrom(shore(".........#######"), 10);
    ReachRule.check(site);
    assertTrue(Sketch.rules(site).contains(AuditRule.ENTRANCE_STEPS));
  }
}
