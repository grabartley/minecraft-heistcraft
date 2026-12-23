package com.grahambartley.heistcraft.gametest.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.vault.site.VaultFixture;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class WayInRuleTest {

  private static final String WALL = "###############";
  private static final String HALL = "...............";

  private static Sketch hall() {
    return new Sketch()
        .layer(0, WALL, WALL, WALL)
        .layer(1, WALL, HALL, WALL)
        .layer(2, WALL, HALL, WALL)
        .layer(3, WALL, WALL, WALL)
        .way(0, 1, 1);
  }

  private static List<AuditRule> faultsIn(final Sketch sketch) {
    final AuditSite site = sketch.site();
    WayInRule.check(site);
    return Sketch.rules(site);
  }

  @Test
  @DisplayName("a box past the entrance marker is fine")
  void aBoxPastTheEntrancePasses() {
    assertTrue(
        faultsIn(
                hall()
                    .fixture(VaultFixture.ENTRANCE, 5, 1, 1)
                    .fixture(VaultFixture.DEPOSIT_BOX, 13, 1, 0))
            .isEmpty());
  }

  @ParameterizedTest
  @EnumSource(
      value = VaultFixture.class,
      names = {"DEPOSIT_BOX", "LOCKER"})
  @DisplayName("a box reached before any marker is a fault")
  void aBoxBeforeTheMarkerFails(final VaultFixture box) {
    assertEquals(
        List.of(AuditRule.WAY_IN),
        faultsIn(hall().fixture(VaultFixture.ENTRANCE, 12, 1, 1).fixture(box, 3, 1, 0)));
  }

  @ParameterizedTest
  @EnumSource(
      value = VaultFixture.class,
      names = {"MAIN_WAY", "ROOF_HATCH_WAY", "COAL_CELLAR_WAY", "SEA_DOOR_WAY", "VENT_WAY"})
  @DisplayName("a side way in needs its own marker")
  void aSideWayInNeedsAMarker(final VaultFixture marker) {
    final AuditSite unmarked = twoHalls().site();
    WayInRule.check(unmarked);
    assertEquals(List.of(AuditRule.WAY_IN), Sketch.rules(unmarked));

    assertTrue(faultsIn(twoHalls().fixture(marker, 5, 1, 3)).isEmpty());
  }

  @Test
  @DisplayName("a marker behind a wall does not count")
  void aMarkerBehindAWallFails() {
    assertEquals(
        List.of(AuditRule.WAY_IN), faultsIn(twoHalls().fixture(VaultFixture.VENT_WAY, 5, 1, 1)));
  }

  @Test
  @DisplayName(
      "a drop down a shaft past the marker counts as seen, and one past no marker does not")
  void aShaftOverAMarker() {
    assertTrue(faultsIn(shaft().fixture(VaultFixture.ENTRANCE, 2, 1, 2)).isEmpty());
    assertEquals(
        List.of(AuditRule.WAY_IN), faultsIn(shaft().fixture(VaultFixture.ENTRANCE, 2, -6, 2)));
  }

  @Test
  @DisplayName("a site with no entrance is not a vault and is left alone")
  void aSiteWithNoEntranceIsSkipped() {
    assertTrue(faultsIn(hall().fixture(VaultFixture.DEPOSIT_BOX, 3, 1, 0)).isEmpty());
  }

  private static Sketch twoHalls() {
    return new Sketch()
        .layer(0, WALL, WALL, WALL, WALL, WALL)
        .layer(1, WALL, HALL, WALL, HALL, WALL)
        .layer(2, WALL, HALL, WALL, HALL, WALL)
        .layer(3, WALL, WALL, WALL, WALL, WALL)
        .way(0, 1, 1)
        .way(0, 1, 3)
        .fixture(VaultFixture.ENTRANCE, 5, 1, 1)
        .fixture(VaultFixture.DEPOSIT_BOX, 13, 1, 4);
  }

  private static Sketch shaft() {
    final String room = "#.............#";
    final String hole = "#...###########";
    final Sketch sketch = new Sketch().layer(0, WALL, WALL, WALL, WALL, WALL);
    for (int y = 1; y <= 7; y++) {
      final String row = y <= 5 ? room : hole;
      sketch.layer(y, WALL, row, row, row, WALL).layer(y, "", "  H");
    }
    return sketch.fixture(VaultFixture.DEPOSIT_BOX, 12, 1, 4).way(2, 6, 1);
  }
}
