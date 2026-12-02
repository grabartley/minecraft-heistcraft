package com.grahambartley.heistcraft.client.render;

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

  private static BakedModel cuboid() {
    final BakedModel whole = mock(BakedModel.class);
    when(whole.getQuads(any(), any(), any()))
        .thenReturn(
            List.of(
                face(Direction.SOUTH, 0f, 1f),
                face(Direction.UP, 1f, 1f),
                face(Direction.DOWN, 0f, 0f)));
    return whole;
  }

  private static float heightOf(final BakedQuad quad) {
    return Float.intBitsToFloat(quad.getVertexData()[1]);
  }

  @Test
  @DisplayName("a model cut from above keeps its side cut short and caps it with its top face")
  void aModelCutFromAboveIsCapped() {
    final List<BakedQuad> quads =
        new ClippedModel(cuboid(), CellCut.rows(0f, 0.5f)).getQuads(null, null, null);

    assertEquals(3, quads.size());
    assertEquals(Direction.SOUTH, quads.get(0).getFace());
    assertEquals(7, quads.get(0).getColorIndex());
    assertEquals(0.5f, heightOf(quads.get(0)));
    assertEquals(Direction.UP, quads.get(1).getFace());
    assertEquals(0.5f, heightOf(quads.get(1)));
    assertEquals(Direction.DOWN, quads.get(2).getFace());
    assertEquals(0f, heightOf(quads.get(2)));
  }

  @Test
  @DisplayName("a model cut from below, like a shutter's housing, is closed off underneath")
  void aModelCutFromBelowIsCapped() {
    final List<BakedQuad> quads =
        new ClippedModel(cuboid(), CellCut.rows(0.75f, 1f)).getQuads(null, null, null);

    assertEquals(3, quads.size());
    assertEquals(Direction.DOWN, quads.get(2).getFace());
    assertEquals(0.75f, heightOf(quads.get(2)));
    assertEquals(1f, heightOf(quads.get(1)));
  }

  @Test
  @DisplayName("a model is cut once, and every later frame draws the same quads")
  void aModelIsCutOnce() {
    final ClippedModel clipped = new ClippedModel(cuboid(), CellCut.rows(0f, 0.5f));

    assertSame(clipped.getQuads(null, null, null), clipped.getQuads(null, null, null));
  }

  @Test
  @DisplayName("a clipped model looks and lights like the model it cuts")
  void aClippedModelLooksLikeItsModel() {
    final BakedModel whole = mock(BakedModel.class);
    when(whole.useAmbientOcclusion()).thenReturn(false);
    when(whole.isSideLit()).thenReturn(true);
    final ClippedModel clipped = new ClippedModel(whole, CellCut.rows(0f, 1f));

    assertEquals(false, clipped.useAmbientOcclusion());
    assertEquals(true, clipped.isSideLit());
    assertSame(whole.getParticleSprite(), clipped.getParticleSprite());
  }

  @Test
  @DisplayName("a model cut across its width keeps its full height but loses the far side")
  void aModelCutAcrossItsWidthKeepsItsHeight() {
    final List<BakedQuad> quads =
        new ClippedModel(cuboid(), CellCut.WHOLE.along(Direction.Axis.X, 0.0, 0.5))
            .getQuads(null, null, null);

    assertEquals(3, quads.size());
    assertEquals(1f, heightOf(quads.get(0)));
    assertEquals(0.5f, Float.intBitsToFloat(quads.get(0).getVertexData()[2 * STRIDE]));
  }

  @Test
  @DisplayName("a model cut both across and from above is trimmed on both")
  void aModelCutTwoWaysIsTrimmedOnBoth() {
    final List<BakedQuad> quads =
        new ClippedModel(cuboid(), CellCut.rows(0.0, 0.5).along(Direction.Axis.X, 0.25, 1.0))
            .getQuads(null, null, null);

    assertEquals(0.5f, heightOf(quads.get(0)));
    assertEquals(0.25f, Float.intBitsToFloat(quads.get(0).getVertexData()[0]));
    assertEquals(0.5f, heightOf(quads.get(1)));
  }
}
