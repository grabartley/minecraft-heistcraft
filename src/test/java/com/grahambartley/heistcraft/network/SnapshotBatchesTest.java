package com.grahambartley.heistcraft.network;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SnapshotBatchesTest {

  private record Batch(boolean first, List<Integer> weights) {}

  private static List<Batch> split(final List<Integer> weights, final int most) {
    return SnapshotBatches.of(weights, most, weight -> weight, Batch::new);
  }

  @Test
  @DisplayName("no entries still make one first batch, so a client forgets what it knew")
  void nothingStillSendsOneBatch() {
    assertEquals(List.of(new Batch(true, List.of())), split(List.of(), 10));
  }

  @Test
  @DisplayName("entries share a batch until the next would pass the limit")
  void splitsAtTheLimit() {
    assertEquals(
        List.of(new Batch(true, List.of(4, 6)), new Batch(false, List.of(5))),
        split(List.of(4, 6, 5), 10));
  }

  @Test
  @DisplayName("one entry over the limit still travels, alone")
  void anOversizedEntryGoesAlone() {
    assertEquals(
        List.of(new Batch(true, List.of(1)), new Batch(false, List.of(20))),
        split(List.of(1, 20), 10));
  }
}
