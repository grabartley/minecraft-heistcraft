package com.grahambartley.moredoors.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ClippedModelTest {

  private static final int STRIDE = 8;

  private static BakedQuad face(final Direction side, final float bottom, final float top) {
    final float[][] corners = {{0, top}, {0, bottom}, {1, bottom}, {1, top}};
    final int[] data = new int[corners.length * STRIDE];
    for (int vertex = 0; vertex < corners.length; vertex++) {
      data[vertex * STRIDE] = Float.floatToRawIntBits(corners[vertex][0]);
      data[vertex * STRIDE + 1] = Float.floatToRawIntBits(corners[vertex][1]);
      data[vertex * STRIDE + 5] = Float.floatToRawIntBits(1.0f - corners[vertex][1]);
    }
    return new BakedQuad(data, 7, side, null, true);
  }

  @Test
  @DisplayName("a clipped model keeps the faces inside its range and cuts the ones crossing it")
  void aClippedModelCutsItsFaces() {
    final BakedModel whole = mock(BakedModel.class);
    when(whole.getQuads(any(), any(), any()))
        .thenReturn(List.of(face(Direction.SOUTH, 0f, 1f), face(Direction.UP, 1f, 1f)));

    final List<BakedQuad> quads = new ClippedModel(whole, 0f, 0.5f).getQuads(null, null, null);

    assertEquals(1, quads.size());
    assertEquals(Direction.SOUTH, quads.get(0).getFace());
    assertEquals(7, quads.get(0).getColorIndex());
    assertEquals(0.5f, Float.intBitsToFloat(quads.get(0).getVertexData()[1]));
  }

  @Test
  @DisplayName("a clipped model looks and lights like the model it cuts")
  void aClippedModelLooksLikeItsModel() {
    final BakedModel whole = mock(BakedModel.class);
    when(whole.useAmbientOcclusion()).thenReturn(false);
    when(whole.isSideLit()).thenReturn(true);
    final ClippedModel clipped = new ClippedModel(whole, 0f, 1f);

    assertEquals(false, clipped.useAmbientOcclusion());
    assertEquals(true, clipped.isSideLit());
    assertSame(whole.getParticleSprite(), clipped.getParticleSprite());
  }
}
