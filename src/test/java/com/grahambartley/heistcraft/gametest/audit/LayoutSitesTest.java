package com.grahambartley.heistcraft.gametest.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.vault.site.VaultFixture;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class LayoutSitesTest {

  private static Template.Block block(
      final int x, final int y, final int z, final String name, final Map<String, String> state) {
    return new Template.Block(x, y, z, name, state, null);
  }

  private static AuditSite site(final OptionalInt ground, final Template.Block... blocks) {
    final Template template = new Template("t", 3, 3, 3, List.of(blocks), List.of());
    final StructureDef structure = new StructureDef("s", "p", 0, ground, false);
    return new LayoutSites(new ShapeBook())
        .site(
            new Layout("l", structure, List.of(new PlacedPiece(template, 0, 0, 0, 0)), List.of()));
  }

  @Test
  @DisplayName("a marker leaves a fixture and an empty cell")
  void markersBecomeFixtures() {
    final AuditSite site =
        site(
            OptionalInt.empty(),
            block(1, 1, 1, "heistcraft:vault_marker", Map.of("kind", "route")));
    assertEquals(VaultFixture.ROUTE, site.fixtures().getFirst().kind());
    assertFalse(site.grid().at(1, 1, 1).hasBody());
  }

  @Test
  @DisplayName("a door seed becomes a sealed door with its span")
  void seedsBecomeSealedDoors() {
    final AuditSite site =
        site(
            OptionalInt.empty(),
            block(
                1,
                1,
                1,
                "heistcraft:sealed_door_seed",
                Map.of("facing", "south", "width", "2", "height", "3")));
    assertEquals(6, site.sealed().getFirst().closedCells().size());
    assertEquals(VaultFixture.SEALED_DOOR, site.fixtures().getFirst().kind());
  }

  @Test
  @DisplayName("a rescue box, a footlocker and a plain box are different fixtures")
  void boxes() {
    final AuditSite site =
        site(
            OptionalInt.empty(),
            block(0, 0, 0, "heistcraft:deposit_box", Map.of("kind", "rescue")),
            block(1, 0, 0, "heistcraft:deposit_box", Map.of("kind", "ordinary")),
            block(2, 0, 0, "heistcraft:deposit_box", Map.of("kind", "locker")));
    assertEquals(VaultFixture.RESCUE_BOX, site.fixtures().get(0).kind());
    assertEquals(VaultFixture.DEPOSIT_BOX, site.fixtures().get(1).kind());
    assertEquals(VaultFixture.LOCKER, site.fixtures().get(2).kind());
  }

  @Test
  @DisplayName("a box with no kind is a plain box")
  void aBoxWithNoKindIsPlain() {
    final AuditSite site =
        site(OptionalInt.empty(), block(0, 0, 0, "heistcraft:deposit_box", Map.of()));
    assertEquals(VaultFixture.DEPOSIT_BOX, site.fixtures().getFirst().kind());
  }

  @Test
  @DisplayName("a box of a kind the game does not know is refused")
  void anUnknownBoxKindIsRefused() {
    final Template.Block box = block(0, 0, 0, "heistcraft:deposit_box", Map.of("kind", "lockr"));
    assertThrows(IllegalArgumentException.class, () -> site(OptionalInt.empty(), box));
  }

  @Test
  @DisplayName("ground fills what the template leaves unset, and a way in walks around it")
  void groundFillsAroundThePiece() {
    final AuditSite site = site(OptionalInt.of(0), block(1, 0, 1, "minecraft:air", Map.of()));
    assertTrue(site.grid().at(5, 0, 5).hasBody());
    assertFalse(site.grid().at(1, 0, 1).hasBody());
    assertEquals(1, site.waysIn().size());
  }
}
