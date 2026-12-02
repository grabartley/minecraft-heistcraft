package com.grahambartley.heistcraft.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import net.minecraft.client.render.model.BakedModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ClippedModelsTest {

  private final BakedModel whole = mock(BakedModel.class);

  @Test
  @DisplayName("a cell drawn whole is drawn from its own model, with nothing cut")
  void aWholeCellIsNotCut() {
    assertSame(whole, new ClippedModels(4).cut(whole, CellCut.WHOLE));
  }

  @Test
  @DisplayName("a door at rest reuses the same cut model every frame")
  void aRestingDoorReusesItsCut() {
    final ClippedModels models = new ClippedModels(4);
    final BakedModel first = models.cut(whole, CellCut.rows(0f, 0.75f));

    assertTrue(first instanceof ClippedModel);
    assertSame(first, models.cut(whole, CellCut.rows(0f, 0.75f)));
    assertNotSame(first, models.cut(whole, CellCut.rows(0.75f, 1f)));
  }

  @Test
  @DisplayName("a moving door never grows the cache past what it keeps")
  void theCacheStaysBounded() {
    final ClippedModels models = new ClippedModels(3);
    final BakedModel kept = models.cut(whole, CellCut.rows(0f, 0.5f));
    for (int step = 1; step <= 20; step++) {
      models.cut(whole, CellCut.rows(0f, 0.5f + step / 100f));
      models.cut(whole, CellCut.rows(0f, 0.5f));
    }

    assertEquals(3, models.size());
    assertSame(kept, models.cut(whole, CellCut.rows(0f, 0.5f)));
  }

  @Test
  @DisplayName("a cache that keeps nothing is refused")
  void anEmptyCacheIsRefused() {
    assertThrows(IllegalArgumentException.class, () -> new ClippedModels(0));
  }
}
