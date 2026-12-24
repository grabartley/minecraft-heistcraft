package com.grahambartley.heistcraft.vault.unique;

import com.mojang.serialization.Codec;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.util.Identifier;

public record ExtraChances(Map<Identifier, Integer> points) {

  public static final int POINTS_PER_PRIZE = 5;
  public static final ExtraChances NONE = new ExtraChances(Map.of());

  private static final int MOST_POINTS = 100;

  static final Codec<ExtraChances> CODEC =
      Codec.unboundedMap(Identifier.CODEC, Codec.intRange(0, MOST_POINTS))
          .xmap(ExtraChances::new, ExtraChances::points);

  public ExtraChances {
    points = Map.copyOf(points);
  }

  public int in(final Identifier vault) {
    return points.getOrDefault(vault, 0);
  }

  public ExtraChances afterPrize(final Identifier vault, final boolean foundUnique) {
    final Map<Identifier, Integer> after = new HashMap<>(points);
    if (foundUnique) {
      after.remove(vault);
    } else {
      after.put(vault, Math.min(MOST_POINTS, in(vault) + POINTS_PER_PRIZE));
    }
    return new ExtraChances(after);
  }
}
