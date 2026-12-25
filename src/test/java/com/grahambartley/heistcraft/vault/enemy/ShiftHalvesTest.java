package com.grahambartley.heistcraft.vault.enemy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ShiftHalvesTest {

  private static final long SEED = 42L;

  private static List<BlockPos> posts(final int count) {
    return IntStream.range(0, count).mapToObj(at -> new BlockPos(at * 5, 64, -at)).toList();
  }

  @ParameterizedTest(name = "{0} posts: {1} leave, then {2}")
  @CsvSource({"0, 0, 0", "1, 0, 1", "2, 1, 1", "3, 1, 2", "4, 2, 2", "5, 2, 3", "9, 4, 5"})
  @DisplayName("with an odd post the smaller half leaves first, and the halves take turns")
  void smallerHalfFirst(final int count, final int first, final int second) {
    final ShiftHalves halves = ShiftHalves.of(posts(count), SEED);
    assertEquals(first, halves.leavingAfter(0).size());
    assertEquals(second, halves.leavingAfter(1).size());
    assertEquals(halves.leavingAfter(0), halves.leavingAfter(2));
    assertEquals(halves.leavingAfter(1), halves.leavingAfter(3));
  }

  @ParameterizedTest
  @CsvSource({"2", "3", "8", "9"})
  @DisplayName("every post is in exactly one half")
  void everyPostOnce(final int count) {
    final ShiftHalves halves = ShiftHalves.of(posts(count), SEED);
    final Set<BlockPos> both = new HashSet<>(halves.smaller());
    both.addAll(halves.larger());
    assertEquals(Set.copyOf(posts(count)), both);
    assertEquals(count, halves.smaller().size() + halves.larger().size());
  }

  @Test
  @DisplayName("the same seed gives the same halves whatever order the posts come in")
  void sameSeedSameHalves() {
    final List<BlockPos> backwards = new ArrayList<>(posts(7));
    Collections.reverse(backwards);
    assertEquals(ShiftHalves.of(posts(7), SEED), ShiftHalves.of(backwards, SEED));
  }

  @Test
  @DisplayName("another run's seed can empty other posts")
  void seedsDiffer() {
    final Set<Set<BlockPos>> firstToLeave =
        LongStream.range(0L, 20L)
            .mapToObj(seed -> Set.copyOf(ShiftHalves.of(posts(6), seed).leavingAfter(0)))
            .collect(Collectors.toSet());
    assertTrue(firstToLeave.size() > 1);
  }

  @Test
  @DisplayName("two fixtures on one spot are one post")
  void sharedSpot() {
    final BlockPos shared = new BlockPos(1, 2, 3);
    assertEquals(List.of(shared), ShiftHalves.of(List.of(shared, shared), SEED).leavingAfter(1));
  }
}
