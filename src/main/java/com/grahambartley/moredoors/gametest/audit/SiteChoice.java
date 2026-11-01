package com.grahambartley.moredoors.gametest.audit;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class SiteChoice {

  private SiteChoice() {}

  public static <T> List<T> everyShapeAndGround(final Map<SiteCase, T> found) {
    final Set<SiteCase> chosen = new LinkedHashSet<>();
    final Set<String> shapes = new HashSet<>();
    final Set<String> grounds = new HashSet<>();
    for (final SiteCase site : found.keySet()) {
      final boolean newShape = shapes.add(site.shape());
      final boolean newGround = grounds.add(groundOf(site));
      if (newShape || newGround) {
        chosen.add(site);
      }
    }
    final List<T> sites = new ArrayList<>();
    chosen.forEach(site -> sites.add(found.get(site)));
    return sites;
  }

  private static String groundOf(final SiteCase site) {
    return site.structure() + " " + site.ground();
  }

  public static List<String> missingShapes(
      final List<String> templatesByStructure, final Set<SiteCase> found) {
    final List<String> missing = new ArrayList<>();
    for (final String entry : templatesByStructure) {
      final String[] parts = entry.split(" ");
      for (int turns = 0; turns < 4; turns++) {
        final String shape = parts[0] + " " + parts[1] + " turned " + turns;
        if (found.stream().noneMatch(site -> site.shape().equals(shape))) {
          missing.add(shape);
        }
      }
    }
    return missing;
  }
}
