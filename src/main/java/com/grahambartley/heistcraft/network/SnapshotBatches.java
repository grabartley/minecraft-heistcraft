package com.grahambartley.heistcraft.network;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.ToIntFunction;

public final class SnapshotBatches {

  private SnapshotBatches() {}

  public static <E, P> List<P> of(
      final List<E> entries,
      final int mostWeight,
      final ToIntFunction<E> weight,
      final BiFunction<Boolean, List<E>, P> payload) {
    final List<P> payloads = new ArrayList<>();
    List<E> batch = new ArrayList<>();
    int carried = 0;
    for (final E entry : entries) {
      final int entryWeight = weight.applyAsInt(entry);
      if (!batch.isEmpty() && carried + entryWeight > mostWeight) {
        payloads.add(payload.apply(payloads.isEmpty(), batch));
        batch = new ArrayList<>();
        carried = 0;
      }
      batch.add(entry);
      carried += entryWeight;
    }
    payloads.add(payload.apply(payloads.isEmpty(), batch));
    return payloads;
  }
}
