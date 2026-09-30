package com.grahambartley.moredoors.client.render;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.render.model.BakedModel;

public final class ClippedModels {

  private final Map<Cut, ClippedModel> kept;

  public ClippedModels(final int capacity) {
    if (capacity < 1) {
      throw new IllegalArgumentException("A cache of cut models has to keep at least one");
    }
    kept =
        new LinkedHashMap<>(capacity, 0.75f, true) {
          @Override
          protected boolean removeEldestEntry(final Map.Entry<Cut, ClippedModel> eldest) {
            return size() > capacity;
          }
        };
  }

  public BakedModel cut(final BakedModel model, final float low, final float high) {
    if (low == 0.0f && high == 1.0f) {
      return model;
    }
    return kept.computeIfAbsent(
        new Cut(model, low, high), cut -> new ClippedModel(model, low, high));
  }

  public int size() {
    return kept.size();
  }

  private record Cut(BakedModel model, float low, float high) {}
}
