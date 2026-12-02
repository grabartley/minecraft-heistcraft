package com.grahambartley.heistcraft.client.gui;

import java.util.List;

public final class PickSnap {

  public static final float TICKS_PER_SECOND = 20.0f;

  private static final List<Key> STUB_TURN =
      List.of(
          new Key(0.0f, 0.0f), new Key(0.05f, 7.0f), new Key(0.15f, -3.0f), new Key(0.3f, 0.0f));
  private static final List<Key> TIP_ACROSS =
      List.of(new Key(0.0f, 0.0f), new Key(0.1f, 3.0f), new Key(0.4f, 9.0f), new Key(1.2f, 14.0f));
  private static final List<Key> TIP_DROP =
      List.of(new Key(0.0f, 0.0f), new Key(0.1f, -4.0f), new Key(0.4f, 8.0f), new Key(1.2f, 90.0f));
  private static final List<Key> TIP_TURN =
      List.of(
          new Key(0.0f, 0.0f), new Key(0.1f, 30.0f), new Key(0.4f, 150.0f), new Key(1.2f, 480.0f));

  private PickSnap() {}

  public static float stubTurn(final float ticks) {
    return sample(STUB_TURN, ticks / TICKS_PER_SECOND);
  }

  public static float tipAcross(final float ticks) {
    return sample(TIP_ACROSS, ticks / TICKS_PER_SECOND);
  }

  public static float tipDrop(final float ticks) {
    return sample(TIP_DROP, ticks / TICKS_PER_SECOND);
  }

  public static float tipTurn(final float ticks) {
    return sample(TIP_TURN, ticks / TICKS_PER_SECOND);
  }

  private static float sample(final List<Key> keys, final float time) {
    for (int key = 1; key < keys.size(); key++) {
      final Key from = keys.get(key - 1);
      final Key to = keys.get(key);
      if (time <= to.time()) {
        final float along = Math.max(time - from.time(), 0.0f) / (to.time() - from.time());
        return from.value() + (to.value() - from.value()) * along;
      }
    }
    return keys.getLast().value();
  }

  private record Key(float time, float value) {}
}
