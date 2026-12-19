package com.grahambartley.heistcraft.vault.roll;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class InteriorRollTest {

  private static final Map<Integer, Integer> FILLED_POSTS =
      Map.ofEntries(
          Map.entry(0, 0),
          Map.entry(1, 1),
          Map.entry(2, 2),
          Map.entry(3, 2),
          Map.entry(4, 3),
          Map.entry(5, 3),
          Map.entry(6, 4),
          Map.entry(7, 5),
          Map.entry(8, 5),
          Map.entry(9, 6),
          Map.entry(10, 6),
          Map.entry(11, 7),
          Map.entry(12, 8));

  private static final int SEEDS = 500;

  private static final RoomVariant VAULT =
      new RoomVariant(
          "p/vault_room_a", new RoomSpots(List.of(), 2, List.of(new BlockPos(6, 2, 8)), Map.of()));

  private static RoomVariant room(final String name, final int boxes) {
    return new RoomVariant(
        "p/" + name,
        new RoomSpots(
            IntStream.range(0, boxes).mapToObj(z -> new BlockPos(13, 2, z)).toList(),
            0,
            List.of(new BlockPos(4, 2, 8), new BlockPos(11, 2, 5)),
            Map.of(
                0,
                Map.of(
                    0, List.of(new BlockPos(4, 2, 3), new BlockPos(11, 2, 3)),
                    1, List.of(new BlockPos(4, 2, 9), new BlockPos(11, 2, 9))))));
  }

  private static InteriorSocket socket(final String pool) {
    return new InteriorSocket(pool, "hall", List.of(VAULT, room("store", 3), room("guard", 2)));
  }

  private static InteriorPlan plan(final int boxes) {
    return new InteriorPlan(List.of(socket("end"), socket("side")), boxes);
  }

  private static int keptBoxes(final InteriorPlan plan, final List<RoomPick> picks) {
    int kept = 0;
    for (int index = 0; index < picks.size(); index++) {
      final RoomSpots spots =
          plan.sockets().get(index).variants().get(picks.get(index).variant()).spots();
      final Set<BlockPos> cleared = new HashSet<>(picks.get(index).cleared());
      kept += spots.fixedBoxes();
      kept += (int) spots.boxes().stream().filter(box -> !cleared.contains(box)).count();
    }
    return kept;
  }

  @Test
  @DisplayName("the seed changes with the world, the site and the run")
  void seed() {
    final long seed = InteriorRoll.seed(1L, 2L, 3);

    assertEquals(seed, InteriorRoll.seed(1L, 2L, 3));
    assertNotEquals(seed, InteriorRoll.seed(9L, 2L, 3));
    assertNotEquals(seed, InteriorRoll.seed(1L, 9L, 3));
    assertNotEquals(seed, InteriorRoll.seed(1L, 2L, 4));
  }

  @Test
  @DisplayName("one seed always rolls the same interior")
  void sameSeed() {
    assertEquals(InteriorRoll.roll(plan(4), 77L), InteriorRoll.roll(plan(4), 77L));
  }

  @Test
  @DisplayName("each roll puts exactly one vault room in the group, in either place")
  void oneVaultRoom() {
    final Set<Integer> places = new HashSet<>();
    for (long seed = 0; seed < SEEDS; seed++) {
      final List<RoomPick> picks = InteriorRoll.roll(plan(4), seed);
      final List<Integer> vaults =
          IntStream.range(0, picks.size())
              .filter(i -> picks.get(i).variant() == 0)
              .boxed()
              .toList();
      assertEquals(1, vaults.size());
      places.add(vaults.getFirst());
    }
    assertEquals(Set.of(0, 1), places);
  }

  @Test
  @DisplayName("every room variant turns up in every socket")
  void everyVariant() {
    final List<Set<Integer>> seen = List.of(new HashSet<>(), new HashSet<>());
    for (long seed = 0; seed < SEEDS; seed++) {
      final List<RoomPick> picks = InteriorRoll.roll(plan(4), seed);
      seen.get(0).add(picks.get(0).variant());
      seen.get(1).add(picks.get(1).variant());
    }
    assertEquals(List.of(Set.of(0, 1, 2), Set.of(0, 1, 2)), seen);
  }

  @Test
  @DisplayName("a socket with no room the roll can use fails loudly")
  void noRoom() {
    final InteriorPlan plan =
        new InteriorPlan(
            List.of(new InteriorSocket("end", "hall", List.of(VAULT)), socket("side")), 4);

    assertThrows(
        IllegalStateException.class,
        () -> {
          for (long seed = 0; seed < SEEDS; seed++) {
            InteriorRoll.roll(plan, seed);
          }
        });
  }

  @Test
  @DisplayName("the boxes left are within two of the vault's count and never fewer than two")
  void boxCount() {
    for (final int today : List.of(1, 3, 4, 5)) {
      final Set<Integer> counts = new HashSet<>();
      for (long seed = 0; seed < SEEDS; seed++) {
        final InteriorPlan plan = plan(today);
        counts.add(keptBoxes(plan, InteriorRoll.roll(plan, seed)));
      }
      final int fewest = Math.max(2, today - 2);
      assertTrue(
          counts.stream().allMatch(count -> count >= fewest && count <= today + 2), "" + counts);
      assertEquals(fewest, counts.stream().mapToInt(Integer::intValue).min().orElseThrow());
    }
  }

  @Test
  @DisplayName("six in ten guard posts are filled, rounded up")
  void posts() {
    for (long seed = 0; seed < SEEDS; seed++) {
      final InteriorPlan plan = plan(4);
      final List<RoomPick> picks = InteriorRoll.roll(plan, seed);
      int posts = 0;
      int clearedPosts = 0;
      for (int index = 0; index < picks.size(); index++) {
        final List<BlockPos> roomPosts =
            plan.sockets().get(index).variants().get(picks.get(index).variant()).spots().posts();
        posts += roomPosts.size();
        clearedPosts +=
            (int) roomPosts.stream().filter(picks.get(index).cleared()::contains).count();
      }
      assertTrue(FILLED_POSTS.containsKey(posts), "No expected count for " + posts + " posts");
      assertEquals(FILLED_POSTS.get(posts), posts - clearedPosts);
    }
  }

  @Test
  @DisplayName("each patrol keeps exactly one of its routes, and each route gets kept")
  void routes() {
    final Set<Integer> kept = new HashSet<>();
    for (long seed = 0; seed < SEEDS; seed++) {
      final InteriorPlan plan = plan(4);
      final List<RoomPick> picks = InteriorRoll.roll(plan, seed);
      for (int index = 0; index < picks.size(); index++) {
        final Map<Integer, List<BlockPos>> routes =
            plan.sockets()
                .get(index)
                .variants()
                .get(picks.get(index).variant())
                .spots()
                .patrols()
                .getOrDefault(0, Map.of());
        final List<BlockPos> cleared = picks.get(index).cleared();
        final List<Integer> standing =
            routes.entrySet().stream()
                .filter(route -> route.getValue().stream().noneMatch(cleared::contains))
                .map(Map.Entry::getKey)
                .toList();
        assertEquals(routes.isEmpty() ? 0 : 1, standing.size());
        kept.addAll(standing);
      }
    }
    assertEquals(Set.of(0, 1), kept);
  }

  @ParameterizedTest
  @CsvSource({"0,0", "1,1", "2,2", "3,2", "4,3", "5,3", "10,6"})
  @DisplayName("posts filled is sixty percent rounded up")
  void postsFilled(final int posts, final int filled) {
    assertEquals(filled, InteriorRoll.postsFilled(posts));
  }

  @ParameterizedTest
  @CsvSource({"1,2,3", "2,2,4", "4,2,6", "7,5,9"})
  @DisplayName("boxes wanted covers today plus or minus two, never under two")
  void boxesWanted(final int today, final int fewest, final int most) {
    final SplittableRandom random = new SplittableRandom(5L);
    final Set<Integer> seen = new HashSet<>();
    for (int roll = 0; roll < SEEDS; roll++) {
      seen.add(InteriorRoll.boxesWanted(today, random));
    }
    assertEquals(IntStream.rangeClosed(fewest, most).boxed().collect(Collectors.toSet()), seen);
  }
}
