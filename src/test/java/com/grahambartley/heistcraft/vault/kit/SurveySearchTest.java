package com.grahambartley.heistcraft.vault.kit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SurveySearchTest {

  private static List<SurveySearch.Region> walk(final SurveySearch search) {
    final List<SurveySearch.Region> regions = new ArrayList<>();
    Optional<SurveySearch.Region> next = search.next();
    while (next.isPresent()) {
      regions.add(next.get());
      next = search.next();
    }
    return regions;
  }

  @ParameterizedTest
  @ValueSource(ints = {0, 1, 2, 5})
  @DisplayName("the walk visits every region of a square of rings once, nearest first")
  void walksTheSquare(final int rings) {
    final List<SurveySearch.Region> regions = walk(new SurveySearch(5, 5, 10, rings));
    final int side = rings * 2 + 1;
    assertEquals(side * side, regions.size());
    final Set<SurveySearch.Region> unique = new HashSet<>(regions);
    assertEquals(regions.size(), unique.size());
    for (int x = -rings; x <= rings; x++) {
      for (int z = -rings; z <= rings; z++) {
        assertTrue(unique.contains(new SurveySearch.Region(x, z)));
      }
    }
    assertEquals(new SurveySearch.Region(0, 0), regions.getFirst());
  }

  @Test
  @DisplayName("negative origins fall in the region they sit inside")
  void negativeOrigin() {
    assertEquals(
        new SurveySearch.Region(-1, -2), new SurveySearch(-3, -11, 10, 0).next().orElseThrow());
  }

  @Test
  @DisplayName("a search with nowhere to walk is over at once")
  void noRoutes() {
    final SurveySearch search = new SurveySearch(0, 0, 1, -1);
    assertTrue(search.isOver());
    assertTrue(search.next().isEmpty());
  }

  @Test
  @DisplayName("the nearest find wins")
  void nearestWins() {
    final SurveySearch search = new SurveySearch(0, 0, 10, 3);
    search.found(new SurveySearch.Chunk(9, 0));
    search.found(new SurveySearch.Chunk(3, 4));
    search.found(new SurveySearch.Chunk(0, 20));
    assertEquals(new SurveySearch.Chunk(3, 4), search.best().orElseThrow());
  }

  @Test
  @DisplayName("a find keeps the walk going only while a nearer one could exist")
  void stopsWhenNothingNearerIsLeft() {
    final SurveySearch search = new SurveySearch(0, 0, 10, 8);
    search.found(new SurveySearch.Chunk(5, 0));
    assertFalse(search.isOver());
    assertEquals(9, walk(search).size());
    assertTrue(search.isOver());
  }
}
