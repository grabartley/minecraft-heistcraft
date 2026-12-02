package com.grahambartley.heistcraft.client.render;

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

  public BakedModel cut(final BakedModel model, final CellCut cellCut) {
    if (cellCut.isWhole()) {
      return model;
    }
    return kept.computeIfAbsent(new Cut(model, cellCut), cut -> new ClippedModel(model, cellCut));
  }

  public int size() {
    return kept.size();
  }

  private record Cut(BakedModel model, CellCut cellCut) {}
}
