package com.grahambartley.moredoors.gametest.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SiteChoiceTest {

  private static SiteCase site(final String template, final int turns, final GroundKind ground) {
    return new SiteCase("bank", template, turns, ground);
  }

  @Test
  @DisplayName("a site that adds no new shape or ground is left out")
  void keepsNewShapesAndGrounds() {
    final Map<SiteCase, String> found = new LinkedHashMap<>();
    found.put(site("hall_a", 0, GroundKind.FLAT), "first");
    found.put(site("hall_a", 2, GroundKind.FLAT), "same ground, new shape");
    found.put(site("hall_a", 0, GroundKind.SLOPED), "same shape, new ground");
    found.put(site("hall_a", 2, GroundKind.SLOPED), "nothing new");
    assertEquals(
        List.of("first", "same ground, new shape", "same shape, new ground"),
        SiteChoice.everyShapeAndGround(found));
  }

  @Test
  @DisplayName("a rotation no real site has is named")
  void namesMissingShapes() {
    final List<String> missing =
        SiteChoice.missingShapes(
            List.of("bank hall_a"),
            Set.of(
                site("hall_a", 0, GroundKind.FLAT),
                site("hall_a", 1, GroundKind.FLAT),
                site("hall_a", 2, GroundKind.SHORE)));
    assertEquals(List.of("bank hall_a turned 3"), missing);
    assertTrue(SiteChoice.missingShapes(List.of(), Set.of()).isEmpty());
  }
}
